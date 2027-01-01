package fr.cours.info.tp.ferroviaire.erreurs;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Affiche une page d'erreur lisible quand une saisie est refusée.
 */
@ControllerAdvice
public class ErreursIhm {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String saisieInvalide(IllegalArgumentException erreur, Model model) {
        model.addAttribute("message", erreur.getMessage());
        return "ihm_erreur";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String elementUtilise(Model model) {
        model.addAttribute("message", "Opération refusée : cet élément est encore utilisé ailleurs.");
        return "ihm_erreur";
    }
}
