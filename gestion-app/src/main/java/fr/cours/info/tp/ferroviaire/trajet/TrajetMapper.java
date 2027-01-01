package fr.cours.info.tp.ferroviaire.trajet;

import fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.SegmentTrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.train.TrainMapper;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.openapitools.model.Arret;
import org.openapitools.model.Gare;
import org.openapitools.model.Quai;
import org.openapitools.model.SegmentTrajet;
import org.openapitools.model.Trajet;
import org.openapitools.model.Voie;

/**
 * Convertit les trajets de la base vers les objets de l'API REST.
 */
final class TrajetMapper {

    private TrajetMapper() {
    }

    static Trajet versTrajet(TrajetDAO dao) {
        Trajet trajet = new Trajet().id(dao.getId()).heureDepart(versDate(dao.getHeureDepart())).duree(dao.getDuree());
        dao.getArrets().forEach(arret -> trajet.addArretsItem(versArret(arret)));
        dao.getSegments().forEach(segment -> trajet.addSegmentsItem(versSegment(segment)));
        return trajet;
    }

    private static Arret versArret(ArretDAO dao) {
        return new Arret().ordre(dao.getOrdre()).dateHoraire(versDate(dao.getDateHoraire()))
                .gare(new Gare().id(dao.getGare().getId()).nom(dao.getGare().getNom()))
                .quai(new Quai().numero(dao.getQuai()));
    }

    private static SegmentTrajet versSegment(SegmentTrajetDAO dao) {
        return new SegmentTrajet().ordre(dao.getOrdre()).distance(dao.getDistance())
                .voie(new Voie().id(dao.getVoie().getId()).sens(dao.getVoie().getSens())
                        .vitesseMax(dao.getVoie().getVitesseMax()))
                .train(TrainMapper.versTrain(dao.getTrain()));
    }

    private static OffsetDateTime versDate(LocalDateTime date) {
        return date.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }
}
