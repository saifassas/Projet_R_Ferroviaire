package fr.cours.info.tp.ferroviaire.reservation.controller;

import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import fr.cours.info.tp.ferroviaire.reservation.ReservationService;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Pages de recherche de trajet et de réservation.
 */
@Controller
public class ReservationController {

    @Autowired
    private ReservationService service;

    @GetMapping("/")
    public String accueil() {
        return "rechercher";
    }

    @GetMapping("/trajets")
    public String chercherTrajet(@RequestParam String gareDepart, @RequestParam String gareArrivee, Model model) {
        model.addAttribute("gareDepart", gareDepart);
        model.addAttribute("gareArrivee", gareArrivee);
        model.addAttribute("trajets", service.rechercherTrajet(gareDepart, gareArrivee));
        return "trajets";
    }

    @PostMapping("/reservations")
    public String reserver(@RequestParam Long trajetId, @RequestParam String gareDepart,
            @RequestParam String gareArrivee, @RequestParam String nom, @RequestParam String email,
            @RequestParam String typePlace) {
        Trajet trajet = service.rechercherTrajet(gareDepart, gareArrivee).stream()
                .filter(t -> t.getId().equals(trajetId)).findFirst()
                .orElseThrow(() -> new IntrouvableException("Ce trajet n'existe plus"));
        return "redirect:/reservations/" + service.reserver(nom, email, trajet, typePlace).getId();
    }

    @GetMapping("/reservations/{id}")
    public String afficherConfirmation(@PathVariable Long id, Model model) {
        model.addAttribute("reservation", service.consulter(id));
        return "confirmation";
    }

    @PostMapping("/reservations/{id}/annuler")
    public String annulerReservation(@PathVariable Long id) {
        service.annulerReservation(id);
        return "redirect:/reservations/" + id;
    }
}
