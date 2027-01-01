package fr.cours.info.tp.ferroviaire.cartographie.controller;

import fr.cours.info.tp.ferroviaire.cartographie.ReseauService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Affiche et gère le réseau (gares, chemins de fer, voies) dans l'IHM.
 */
@Controller
public class CartographieController {

    private static final String RESEAU = "redirect:/ihm/reseau";

    @Autowired
    private ReseauService service;

    @GetMapping("/")
    public String accueil() {
        return "ihm_accueil";
    }

    @GetMapping("/ihm/reseau")
    public String afficherReseau(Model model) {
        model.addAttribute("gares", service.listerGares());
        model.addAttribute("chemins", service.listerCheminsFer());
        return "ihm_reseau";
    }

    @PostMapping("/ihm/gares/creer")
    public String creerGare(@RequestParam String nom, @RequestParam int nombreQuais) {
        service.creerGare(nom, nombreQuais);
        return RESEAU;
    }

    @PostMapping("/ihm/gares/modifier")
    public String modifierGare(@RequestParam Long id, @RequestParam String nom) {
        service.modifierGare(id, nom);
        return RESEAU;
    }

    @PostMapping("/ihm/gares/supprimer")
    public String supprimerGare(@RequestParam Long id) {
        service.supprimerGare(id);
        return RESEAU;
    }

    @PostMapping("/ihm/chemins/creer")
    public String creerCheminFer(@RequestParam Long gareA, @RequestParam Long gareB, @RequestParam Double distance,
            @RequestParam String sens, @RequestParam Integer vitesseMax) {
        service.creerCheminFer(gareA, gareB, distance, sens, vitesseMax);
        return RESEAU;
    }

    @PostMapping("/ihm/chemins/supprimer")
    public String supprimerCheminFer(@RequestParam Long id) {
        service.supprimerCheminFer(id);
        return RESEAU;
    }

    @PostMapping("/ihm/voies/creer")
    public String ajouterVoie(@RequestParam Long cheminFer, @RequestParam String sens,
            @RequestParam Integer vitesseMax) {
        service.ajouterVoie(cheminFer, sens, vitesseMax);
        return RESEAU;
    }
}
