package fr.cours.info.tp.ferroviaire.train.controller;

import fr.cours.info.tp.ferroviaire.train.TrainService;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gère les wagons d'un train dans l'IHM.
 */
@Controller
public class WagonController {

    @Autowired
    private TrainService service;

    @PostMapping("/ihm/wagons/creer")
    public String creer(@RequestParam String matricule, @RequestParam int nombreDePlaces,
            RedirectAttributes redirection) {
        service.nouveauWagon(new Train(matricule), nombreDePlaces);
        redirection.addAttribute("matricule", matricule);
        return "redirect:/ihm/train";
    }

    @PostMapping("/ihm/wagons/supprimer")
    public String supprimer(@RequestParam String matricule, @RequestParam Integer numero,
            RedirectAttributes redirection) {
        service.retirerWagon(new Train(matricule), new Wagon().numero(numero));
        redirection.addAttribute("matricule", matricule);
        return "redirect:/ihm/train";
    }
}
