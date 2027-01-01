package fr.cours.info.tp.ferroviaire.train.controller;

import fr.cours.info.tp.ferroviaire.gestion.GestionClient;
import org.openapitools.model.Train;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulte un train en appelant l'API train/consulter de l'application de gestion.
 */
@RestController
public class TrainController {

    @Autowired
    private GestionClient gestion;

    @GetMapping("/train")
    public Train consulterTrain(@RequestParam String matricule) {
        return gestion.consulterTrain(matricule);
    }
}
