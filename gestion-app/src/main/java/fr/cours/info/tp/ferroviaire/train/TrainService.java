package fr.cours.info.tp.ferroviaire.train;

import fr.cours.info.tp.ferroviaire.bdd.models.PlaceDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import java.util.ArrayList;
import java.util.List;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gère les trains du réseau et leurs wagons.
 */
@Service
public class TrainService {

    private static final List<String> TYPES = List.of("TER", "TGV");

    private final TrainRepository repository;

    @Autowired
    public TrainService(TrainRepository repository) {
        this.repository = repository;
    }

    /**
     * Crée et enregistre un train sans wagon à partir de son matricule.
     */
    @Transactional
    public Train creer(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            throw new IllegalArgumentException("Le matricule est obligatoire");
        }
        if (repository.findByMatricule(matricule) != null) {
            throw new IllegalArgumentException("Le matricule " + matricule + " existe déjà");
        }
        TrainDAO train = new TrainDAO();
        train.setMatricule(matricule);
        repository.save(train);
        return TrainMapper.versTrain(train);
    }

    /**
     * Modifie le type et la vitesse maximale du train.
     */
    @Transactional
    public void modifier(Train train) {
        if (!TYPES.contains(train.getType())) {
            throw new IllegalArgumentException("Le type du train doit être TER ou TGV");
        }
        if (train.getVitesseMax() == null || train.getVitesseMax() <= 0) {
            throw new IllegalArgumentException("La vitesse maximale doit être positive");
        }
        TrainDAO dao = trouver(train.getMatricule());
        dao.setType(train.getType());
        dao.setVitesseMax(train.getVitesseMax());
    }

    @Transactional
    public void supprimer(Train train) {
        repository.delete(trouver(train.getMatricule()));
    }

    /**
     * Recherche un train par son matricule.
     *
     * @throws IntrouvableException si aucun train ne correspond
     */
    @Transactional(readOnly = true)
    public Train rechercher(String matricule) {
        return TrainMapper.versTrain(trouver(matricule));
    }

    @Transactional(readOnly = true)
    public List<Train> lister() {
        List<Train> trains = new ArrayList<>();
        repository.findAll().forEach(dao -> trains.add(TrainMapper.versTrain(dao)));
        return trains;
    }

    /**
     * Ajoute un wagon au train, avec ses places réparties par rangées de quatre :
     * fenêtre, couloir, couloir, fenêtre.
     */
    @Transactional
    public Wagon nouveauWagon(Train train, int nombreDePlaces) {
        if (nombreDePlaces <= 0) {
            throw new IllegalArgumentException("Un wagon doit avoir au moins une place");
        }
        TrainDAO trainDao = trouver(train.getMatricule());
        WagonDAO wagon = new WagonDAO();
        wagon.setNumero(trainDao.getWagons().stream().mapToInt(WagonDAO::getNumero).max().orElse(0) + 1);
        wagon.setNombreDePlaces(nombreDePlaces);
        wagon.setTrain(trainDao);
        for (int i = 0; i < nombreDePlaces; i++) {
            PlaceDAO place = new PlaceDAO();
            place.setNumero(String.valueOf(i + 1));
            place.setEmplacement(i % 4 == 0 || i % 4 == 3 ? "fenêtre" : "couloir");
            place.setWagon(wagon);
            wagon.getPlaces().add(place);
        }
        trainDao.getWagons().add(wagon);
        return TrainMapper.versWagon(wagon);
    }

    @Transactional
    public void retirerWagon(Train train, Wagon wagon) {
        TrainDAO dao = trouver(train.getMatricule());
        if (!dao.getWagons().removeIf(w -> w.getNumero().equals(wagon.getNumero()))) {
            throw new IntrouvableException("Wagon " + wagon.getNumero() + " introuvable");
        }
    }

    private TrainDAO trouver(String matricule) {
        TrainDAO train = repository.findByMatricule(matricule);
        if (train == null) {
            throw new IntrouvableException("Aucun train ne correspond au matricule " + matricule);
        }
        return train;
    }
}
