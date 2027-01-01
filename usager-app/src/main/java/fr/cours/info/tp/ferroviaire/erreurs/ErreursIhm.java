package fr.cours.info.tp.ferroviaire.erreurs;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.ResourceAccessException;

/**
 * Affiche une page d'erreur lisible à l'usager.
 */
@ControllerAdvice
public class ErreursIhm {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String demandeInvalide(IllegalArgumentException erreur, Model model) {
        model.addAttribute("message", erreur.getMessage());
        return "erreur";
    }

    @ExceptionHandler(ResourceAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String gestionInjoignable(Model model) {
        model.addAttribute("message", "L'application de gestion ne répond pas. Réessayez plus tard.");
        return "erreur";
    }
}
