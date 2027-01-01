package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TrajetRepository extends CrudRepository<TrajetDAO, Long> {

    /** Trajets qui desservent la gare de départ puis, plus loin, la gare d'arrivée. */
    @Query("""
            select distinct t from trajet t join t.arrets d join t.arrets a
            where lower(d.gare.nom) = lower(:gareDepart) and lower(a.gare.nom) = lower(:gareArrivee)
            and d.ordre < a.ordre order by t.heureDepart""")
    List<TrajetDAO> rechercher(@Param("gareDepart") String gareDepart, @Param("gareArrivee") String gareArrivee);
}
