package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationSegmentDAO;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservationRepository extends CrudRepository<ReservationDAO, Long> {

    /** Places occupées sur un trajet : les réservations annulées ne comptent pas. */
    @Query("""
            select s from reservation_segment s
            where s.trajetId = :trajetId and s.reservation.statut = 'CONFIRMEE'""")
    List<ReservationSegmentDAO> placesOccupees(@Param("trajetId") Long trajetId);
}
