package fr.cours.info.tp.ferroviaire.trajet.controller;

import fr.cours.info.tp.ferroviaire.trajet.TrajetService;
import java.util.List;
import org.openapitools.api.TrajetApi;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expose le web-service de recherche des trajets.
 */
@RestController
public class TrajetController {

    @Autowired
    private TrajetService service;

    @GetMapping(TrajetApi.PATH_RECHERCHER_TRAJET)
    public List<Trajet> rechercher(@RequestParam String gareDepart, @RequestParam String gareArrivee) {
        return service.rechercher(gareDepart, gareArrivee);
    }
}
