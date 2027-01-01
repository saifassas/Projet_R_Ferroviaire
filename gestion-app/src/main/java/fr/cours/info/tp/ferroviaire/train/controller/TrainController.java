package fr.cours.info.tp.ferroviaire.train.controller;

import fr.cours.info.tp.ferroviaire.train.TrainService;
import org.openapitools.api.TrainApi;
import org.openapitools.model.Train;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expose les web-services de consultation des trains.
 */
@RestController
public class TrainController {

    @Autowired
    private TrainService service;

    @GetMapping(TrainApi.PATH_CONSULTER_TRAIN)
    public Train consulterTrain(
            @RequestParam(value = "matricule", required = true) String matricule) {
        return service.rechercher(matricule);
    }
}
