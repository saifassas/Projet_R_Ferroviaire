package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Représente un aiguillage, jonction permettant aux trains de changer de voie.
 */
public class Aiguillage {

    private Long id;

    private final List<Voie> voies = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne les voies reliées par l'aiguillage, en lecture seule.
     */
    public List<Voie> getVoies() {
        return Collections.unmodifiableList(voies);
    }

    /**
     * Relie une voie à l'aiguillage.
     *
     * @throws IllegalArgumentException si la voie est déjà reliée à cet aiguillage
     */
    public void ajouterVoie(Voie voie) {
        Objects.requireNonNull(voie, "La voie est obligatoire");
        if (voies.contains(voie)) {
            throw new IllegalArgumentException("La voie est déjà reliée à cet aiguillage");
        }
        voies.add(voie);
        voie.ajouterAiguillage(this);
    }
}
