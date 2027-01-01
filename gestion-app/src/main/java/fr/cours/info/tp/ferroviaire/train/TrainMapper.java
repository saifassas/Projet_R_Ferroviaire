package fr.cours.info.tp.ferroviaire.train;

import fr.cours.info.tp.ferroviaire.bdd.models.PlaceDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import org.openapitools.model.Place;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;

/**
 * Convertit les trains de la base vers les objets de l'API REST.
 */
public final class TrainMapper {

    private TrainMapper() {
    }

    public static Train versTrain(TrainDAO dao) {
        Train train = new Train(dao.getMatricule()).type(dao.getType()).vitesseMax(dao.getVitesseMax());
        dao.getWagons().forEach(wagon -> train.addWagonsItem(versWagon(wagon)));
        return train;
    }

    static Wagon versWagon(WagonDAO dao) {
        Wagon wagon = new Wagon().numero(dao.getNumero()).nombreDePlaces(dao.getNombreDePlaces());
        for (PlaceDAO place : dao.getPlaces()) {
            wagon.addPlacesItem(new Place().numero(place.getNumero()).emplacement(place.getEmplacement()));
        }
        return wagon;
    }
}
