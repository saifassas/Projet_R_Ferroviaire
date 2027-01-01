package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.UsagerDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsagerRepository extends CrudRepository<UsagerDAO, Long> {

    UsagerDAO findByEmail(String email);
}
