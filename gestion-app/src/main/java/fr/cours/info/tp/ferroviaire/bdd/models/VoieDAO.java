package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Table représentant une voie d'un chemin de fer.
 */
@Entity(name = "voie")
public class VoieDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String sens;

    private Integer vitesseMax;

    @ManyToOne(optional = false)
    private CheminFerDAO cheminFer;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSens() {
        return sens;
    }

    public void setSens(String sens) {
        this.sens = sens;
    }

    public Integer getVitesseMax() {
        return vitesseMax;
    }

    public void setVitesseMax(Integer vitesseMax) {
        this.vitesseMax = vitesseMax;
    }

    public CheminFerDAO getCheminFer() {
        return cheminFer;
    }

    public void setCheminFer(CheminFerDAO cheminFer) {
        this.cheminFer = cheminFer;
    }
}
