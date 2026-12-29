package fr.cours.info.tp.ferroviaire.cartographie.models;

/**
 * Représente une voie d'un chemin de fer, parcourue dans un sens unique
 * et à une vitesse limitée.
 */
public class Voie {

    private Long id;

    private String sens;

    private Integer vitesseMax;

    private CheminFer cheminFer;

    public Voie() {
    }

    public Voie(String sens, Integer vitesseMax) {
        this.sens = sens;
        this.vitesseMax = vitesseMax;
    }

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

    public CheminFer getCheminFer() {
        return cheminFer;
    }

    /** Réservé à {@link CheminFer#ajouterVoie(Voie)}, qui garde les deux côtés cohérents. */
    void setCheminFer(CheminFer cheminFer) {
        this.cheminFer = cheminFer;
    }
}
