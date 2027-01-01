package fr.cours.info.tp.ferroviaire.trajet;

import fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.CheminFerDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.SegmentTrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.VoieRepository;
import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gère les trajets : succession de voies parcourues par un train, de gare en gare.
 */
@Service
public class TrajetService {

    private final TrajetRepository trajets;
    private final GareRepository gares;
    private final VoieRepository voies;
    private final TrainRepository trains;

    @Autowired
    public TrajetService(TrajetRepository trajets, GareRepository gares, VoieRepository voies,
            TrainRepository trains) {
        this.trajets = trajets;
        this.gares = gares;
        this.voies = voies;
        this.trains = trains;
    }

    /**
     * Crée un trajet partant d'une gare et suivant les voies des étapes, dans l'ordre.
     */
    @Transactional
    public Trajet creer(LocalDateTime heureDepart, Long gareDepartId, Integer quaiDepart, String matricule,
            List<Etape> etapes) {
        if (etapes.isEmpty()) {
            throw new IllegalArgumentException("Un trajet comporte au moins une voie");
        }
        GareDAO gareDepart = gares.findById(gareDepartId)
                .orElseThrow(() -> new IntrouvableException("Gare " + gareDepartId + " introuvable"));
        TrajetDAO trajet = new TrajetDAO();
        trajet.setHeureDepart(heureDepart);
        ajouterArret(trajet, gareDepart, quaiDepart);
        for (Etape etape : etapes) {
            VoieDAO voie = voies.findById(etape.voieId())
                    .orElseThrow(() -> new IntrouvableException("Voie " + etape.voieId() + " introuvable"));
            associerVoie(trajet, voie, etape.quaiArrivee());
        }
        associerTrain(trajet, trouverTrain(matricule));
        calculerDuree(trajet);
        return TrajetMapper.versTrajet(trajets.save(trajet));
    }

    /**
     * Modifie l'heure de départ et le train, puis recalcule la durée et les horaires.
     */
    @Transactional
    public Trajet modifier(Long id, LocalDateTime heureDepart, String matricule) {
        TrajetDAO trajet = trouver(id);
        trajet.setHeureDepart(heureDepart);
        associerTrain(trajet, trouverTrain(matricule));
        calculerDuree(trajet);
        return TrajetMapper.versTrajet(trajet);
    }

    @Transactional
    public void supprimer(Long id) {
        trajets.delete(trouver(id));
    }

    /**
     * Recherche les trajets passant par la gare de départ puis par la gare d'arrivée.
     */
    @Transactional(readOnly = true)
    public List<Trajet> rechercher(String gareDepart, String gareArrivee) {
        return trajets.rechercher(gareDepart, gareArrivee).stream().map(TrajetMapper::versTrajet).toList();
    }

    @Transactional(readOnly = true)
    public List<Trajet> lister() {
        List<Trajet> liste = new ArrayList<>();
        trajets.findAll().forEach(dao -> liste.add(TrajetMapper.versTrajet(dao)));
        return liste;
    }

    public Iterable<VoieDAO> listerVoies() {
        return voies.findAll();
    }

    /** Prolonge le trajet par une voie, qui doit partir de la dernière gare desservie. */
    private void associerVoie(TrajetDAO trajet, VoieDAO voie, Integer quaiArrivee) {
        GareDAO derniereGare = trajet.getArrets().get(trajet.getArrets().size() - 1).getGare();
        CheminFerDAO chemin = voie.getCheminFer();
        GareDAO gareSuivante;
        if (chemin.getGareA().getId().equals(derniereGare.getId())) {
            gareSuivante = chemin.getGareB();
        } else if (chemin.getGareB().getId().equals(derniereGare.getId())) {
            gareSuivante = chemin.getGareA();
        } else {
            throw new IllegalArgumentException("La voie " + voie.getId() + " ne passe pas par " + derniereGare.getNom());
        }
        SegmentTrajetDAO segment = new SegmentTrajetDAO();
        segment.setOrdre(trajet.getSegments().size() + 1);
        segment.setDistance(chemin.getDistance());
        segment.setVoie(voie);
        segment.setTrajet(trajet);
        trajet.getSegments().add(segment);
        ajouterArret(trajet, gareSuivante, quaiArrivee);
    }

    private static void ajouterArret(TrajetDAO trajet, GareDAO gare, Integer quai) {
        if (quai == null || quai < 1 || quai > gare.getNombreQuais()) {
            throw new IllegalArgumentException("Le quai " + quai + " n'existe pas à " + gare.getNom());
        }
        ArretDAO arret = new ArretDAO();
        arret.setOrdre(trajet.getArrets().size() + 1);
        arret.setGare(gare);
        arret.setQuai(quai);
        arret.setTrajet(trajet);
        trajet.getArrets().add(arret);
    }

    private static void associerTrain(TrajetDAO trajet, TrainDAO train) {
        trajet.getSegments().forEach(segment -> segment.setTrain(train));
    }

    /**
     * Calcule la durée en minutes et l'horaire de chaque arrêt. Le train roule à la vitesse
     * maximale permise par la voie et par lui-même ; le temps d'arrêt en gare n'est pas compté.
     */
    private static void calculerDuree(TrajetDAO trajet) {
        int duree = 0;
        trajet.getArrets().get(0).setDateHoraire(trajet.getHeureDepart());
        for (int i = 0; i < trajet.getSegments().size(); i++) {
            SegmentTrajetDAO segment = trajet.getSegments().get(i);
            int vitesse = segment.getVoie().getVitesseMax();
            if (segment.getTrain().getVitesseMax() != null) {
                vitesse = Math.min(vitesse, segment.getTrain().getVitesseMax());
            }
            duree += (int) Math.ceil(segment.getDistance() * 60 / vitesse);
            trajet.getArrets().get(i + 1).setDateHoraire(trajet.getHeureDepart().plusMinutes(duree));
        }
        trajet.setDuree(duree);
    }

    private TrajetDAO trouver(Long id) {
        return trajets.findById(id).orElseThrow(() -> new IntrouvableException("Trajet " + id + " introuvable"));
    }

    private TrainDAO trouverTrain(String matricule) {
        TrainDAO train = trains.findByMatricule(matricule);
        if (train == null) {
            throw new IntrouvableException("Aucun train ne correspond au matricule " + matricule);
        }
        return train;
    }
}
