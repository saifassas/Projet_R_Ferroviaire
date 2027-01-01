package fr.cours.info.tp.ferroviaire.train.controller;

import fr.cours.info.tp.ferroviaire.train.TrainService;
import org.openapitools.model.Train;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Affiche et gère les trains dans l'IHM.
 */
@Controller
public class TrainViewController {

    @Autowired
    private TrainService service;

    @GetMapping("/ihm/train")
    public String ihmConsulterTrain(
            @RequestParam(value = "matricule", required = true) String matricule,
            Model model) {
        model.addAttribute("train", service.rechercher(matricule));
        return "ihm_train";
    }

    @GetMapping("/ihm/trains")
    public String ihmListerTrains(Model model) {
        model.addAttribute("trains", service.lister());
        return "ihm_trains";
    }

    @PostMapping("/ihm/trains/creer")
    public String creer(@RequestParam String matricule) {
        service.creer(matricule);
        return "redirect:/ihm/trains";
    }

    @PostMapping("/ihm/trains/modifier")
    public String modifier(@RequestParam String matricule, @RequestParam String type,
            @RequestParam Integer vitesseMax) {
        service.modifier(new Train(matricule).type(type).vitesseMax(vitesseMax));
        return "redirect:/ihm/trains";
    }

    @PostMapping("/ihm/trains/supprimer")
    public String supprimer(@RequestParam String matricule) {
        service.supprimer(new Train(matricule));
        return "redirect:/ihm/trains";
    }
}
