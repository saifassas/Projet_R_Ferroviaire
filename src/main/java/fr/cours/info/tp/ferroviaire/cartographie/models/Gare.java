package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Représente une gare du réseau ferroviaire.
 *
 * Une gare possède un nom et un nombre de quais.
 */
public class Gare {

    private Long id;

    private final List<Quai> quais = new ArrayList<>();

    private final List<CheminFer> cheminsFer = new ArrayList<>();

    private int nombreQuais;

    public Gare() {
    }

    /**
     * Crée une gare avec son premier quai (une gare possède au moins un quai).
     */
    public Gare(String nom, Quai quai) {
        this.nom = nom;
        ajouterQuai(quai);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne les quais de la gare, en lecture seule.
     */
    public List<Quai> getQuais() {
        return Collections.unmodifiableList(quais);
    }

    /**
     * Ajoute un quai à la gare et met à jour le nombre de quais.
     *
     * @throws IllegalArgumentException si le quai appartient déjà à une gare
     */
    public final void ajouterQuai(Quai quai) {
        Objects.requireNonNull(quai, "Le quai est obligatoire");
        if (quai.getGare() != null) {
            throw new IllegalArgumentException("Le quai appartient déjà à une gare");
        }
        quais.add(quai);
        quai.setGare(this);
        nombreQuais = quais.size();
    }

    /**
     * Retourne les chemins de fer reliés à la gare, en lecture seule.
     */
    public List<CheminFer> getCheminsFer() {
        return Collections.unmodifiableList(cheminsFer);
    }

    /** Réservé au constructeur de {@link CheminFer}, qui associe ses deux gares. */
    void ajouterCheminFer(CheminFer cheminFer) {
        cheminsFer.add(cheminFer);
    }

    public int getNombreQuais() {
        return nombreQuais;
    }

    public void setNombreQuais(int nombreQuais) {
        this.nombreQuais = nombreQuais;
    }

    private String nom;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;

    }
}
