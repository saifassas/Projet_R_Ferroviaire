package fr.cours.info.tp.ferroviaire.cartographie;

import fr.cours.info.tp.ferroviaire.bdd.models.CheminFerDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.VoieDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.CheminFerRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import fr.cours.info.tp.ferroviaire.cartographie.models.CheminFer;
import fr.cours.info.tp.ferroviaire.cartographie.models.Gare;
import fr.cours.info.tp.ferroviaire.cartographie.models.Quai;
import fr.cours.info.tp.ferroviaire.cartographie.models.Voie;
import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enregistre en base le réseau construit avec cartographie-lib.
 */
@Service
public class ReseauService {

    private final CartographieService cartographie;
    private final GareRepository gares;
    private final CheminFerRepository cheminsFer;

    @Autowired
    public ReseauService(CartographieService cartographie, GareRepository gares, CheminFerRepository cheminsFer) {
        this.cartographie = cartographie;
        this.gares = gares;
        this.cheminsFer = cheminsFer;
    }

    public Iterable<GareDAO> listerGares() {
        return gares.findAll();
    }

    public Iterable<CheminFerDAO> listerCheminsFer() {
        return cheminsFer.findAll();
    }

    /**
     * Crée une gare dont les quais sont numérotés à partir de 1.
     */
    @Transactional
    public GareDAO creerGare(String nom, int nombreQuais) {
        verifierNom(nom);
        if (nombreQuais < 1) {
            throw new IllegalArgumentException("Une gare possède au moins un quai");
        }
        Gare gare = cartographie.creerGare(nom, new Quai(1));
        for (int numero = 2; numero <= nombreQuais; numero++) {
            cartographie.associerQuai(gare, new Quai(numero));
        }
        GareDAO dao = new GareDAO();
        dao.setNom(gare.getNom());
        dao.setNombreQuais(gare.getNombreQuais());
        return gares.save(dao);
    }

    @Transactional
    public void modifierGare(Long id, String nom) {
        GareDAO gare = trouverGare(id);
        if (!gare.getNom().equals(nom)) {
            verifierNom(nom);
            gare.setNom(nom);
        }
    }

    @Transactional
    public void supprimerGare(Long id) {
        gares.delete(trouverGare(id));
    }

    /**
     * Relie deux gares par un chemin de fer constitué d'une première voie.
     */
    @Transactional
    public CheminFerDAO creerCheminFer(Long gareAId, Long gareBId, Double distance, String sens, Integer vitesseMax) {
        if (gareAId.equals(gareBId)) {
            throw new IllegalArgumentException("Un chemin de fer relie deux gares différentes");
        }
        if (distance == null || distance <= 0) {
            throw new IllegalArgumentException("La distance doit être positive");
        }
        GareDAO gareA = trouverGare(gareAId);
        GareDAO gareB = trouverGare(gareBId);
        CheminFer chemin = cartographie.associerCheminFer(
                cartographie.creerGare(gareA.getNom(), new Quai(1)),
                cartographie.creerGare(gareB.getNom(), new Quai(1)),
                distance, voie(sens, vitesseMax));

        CheminFerDAO dao = new CheminFerDAO();
        dao.setGareA(gareA);
        dao.setGareB(gareB);
        dao.setDistance(chemin.calculerDistance());
        chemin.getVoies().forEach(voie -> enregistrerVoie(dao, voie));
        return cheminsFer.save(dao);
    }

    @Transactional
    public void ajouterVoie(Long cheminFerId, String sens, Integer vitesseMax) {
        CheminFerDAO chemin = trouverCheminFer(cheminFerId);
        enregistrerVoie(chemin, voie(sens, vitesseMax));
        cheminsFer.save(chemin);
    }

    @Transactional
    public void supprimerCheminFer(Long id) {
        cheminsFer.delete(trouverCheminFer(id));
    }

    private static Voie voie(String sens, Integer vitesseMax) {
        if (vitesseMax == null || vitesseMax <= 0) {
            throw new IllegalArgumentException("La vitesse maximale de la voie doit être positive");
        }
        return new Voie(sens, vitesseMax);
    }

    private static void enregistrerVoie(CheminFerDAO chemin, Voie voie) {
        VoieDAO dao = new VoieDAO();
        dao.setSens(voie.getSens());
        dao.setVitesseMax(voie.getVitesseMax());
        dao.setCheminFer(chemin);
        chemin.getVoies().add(dao);
    }

    private void verifierNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la gare est obligatoire");
        }
        if (gares.existsByNom(nom)) {
            throw new IllegalArgumentException("La gare " + nom + " existe déjà");
        }
    }

    private GareDAO trouverGare(Long id) {
        return gares.findById(id).orElseThrow(() -> new IntrouvableException("Gare " + id + " introuvable"));
    }

    private CheminFerDAO trouverCheminFer(Long id) {
        return cheminsFer.findById(id)
                .orElseThrow(() -> new IntrouvableException("Chemin de fer " + id + " introuvable"));
    }
}
