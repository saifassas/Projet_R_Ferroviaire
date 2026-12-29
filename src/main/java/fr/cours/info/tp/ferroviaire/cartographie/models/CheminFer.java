package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Représente un chemin de fer reliant deux gares.
 *
 * Un chemin de fer est constitué d'une ou plusieurs voies.
 */
public class CheminFer {

    private Long id;

    private Double distance;

    private final Gare gareA;

    private final Gare gareB;

    private final List<Voie> voies = new ArrayList<>();

    /**
     * Crée un chemin de fer avec sa première voie et l'associe aux deux gares.
     *
     * @throws IllegalArgumentException si les deux gares sont identiques
     *                                  ou si la voie appartient déjà à un chemin de fer
     */
    public CheminFer(Gare gareA, Gare gareB, Double distance, Voie voie) {
        this.gareA = Objects.requireNonNull(gareA, "La gare A est obligatoire");
        this.gareB = Objects.requireNonNull(gareB, "La gare B est obligatoire");
        if (gareA == gareB) {
            throw new IllegalArgumentException("Un chemin de fer relie deux gares différentes");
        }
        setDistance(distance);
        ajouterVoie(voie);
        gareA.ajouterCheminFer(this);
        gareB.ajouterCheminFer(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getDistance() {
        return distance;
    }

    public final void setDistance(Double distance) {
        this.distance = Objects.requireNonNull(distance, "La distance est obligatoire");
    }

    public Gare getGareA() {
        return gareA;
    }

    public Gare getGareB() {
        return gareB;
    }

    /**
     * Retourne les voies du chemin de fer, en lecture seule.
     */
    public List<Voie> getVoies() {
        return Collections.unmodifiableList(voies);
    }

    /**
     * Ajoute une voie au chemin de fer.
     *
     * @throws IllegalArgumentException si la voie appartient déjà à un chemin de fer
     */
    public final void ajouterVoie(Voie voie) {
        Objects.requireNonNull(voie, "La voie est obligatoire");
        if (voie.getCheminFer() != null) {
            throw new IllegalArgumentException("La voie appartient déjà à un chemin de fer");
        }
        voies.add(voie);
        voie.setCheminFer(this);
    }

    /**
     * Calcule la distance entre les deux gares reliées par ce chemin de fer.
     */
    public Double calculerDistance() {
        return distance;
    }
}
