package fr.cours.info.tp.ferroviaire.trajet.controller;

import fr.cours.info.tp.ferroviaire.cartographie.ReseauService;
import fr.cours.info.tp.ferroviaire.train.TrainService;
import fr.cours.info.tp.ferroviaire.trajet.Etape;
import fr.cours.info.tp.ferroviaire.trajet.TrajetService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Affiche et gère les trajets dans l'IHM.
 */
@Controller
public class TrajetViewController {

    @Autowired
    private TrajetService service;
    @Autowired
    private ReseauService reseau;
    @Autowired
    private TrainService trains;

    @GetMapping("/ihm/trajets")
    public String afficher(Model model) {
        model.addAttribute("trajets", service.lister());
        model.addAttribute("gares", reseau.listerGares());
        model.addAttribute("voies", service.listerVoies());
        model.addAttribute("trains", trains.lister());
        return "ihm_trajets";
    }

    /** Les lignes du formulaire laissées sans voie sont ignorées. */
    @PostMapping("/ihm/trajets/creer")
    public String creer(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime heureDepart,
            @RequestParam Long gareDepart, @RequestParam Integer quaiDepart, @RequestParam String matricule,
            @RequestParam List<String> voies, @RequestParam List<Integer> quais) {
        List<Etape> etapes = new ArrayList<>();
        for (int i = 0; i < voies.size(); i++) {
            if (!voies.get(i).isBlank()) {
                etapes.add(new Etape(Long.valueOf(voies.get(i)), quais.get(i)));
            }
        }
        service.creer(heureDepart, gareDepart, quaiDepart, matricule, etapes);
        return "redirect:/ihm/trajets";
    }

    @PostMapping("/ihm/trajets/modifier")
    public String modifier(@RequestParam Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime heureDepart,
            @RequestParam String matricule) {
        service.modifier(id, heureDepart, matricule);
        return "redirect:/ihm/trajets";
    }

    @PostMapping("/ihm/trajets/supprimer")
    public String supprimer(@RequestParam Long id) {
        service.supprimer(id);
        return "redirect:/ihm/trajets";
    }
}
