package fr.cours.info.tp.ferroviaire.cartographie.models;

/**
 * Représente un quai d'une gare.
 *
 * Un quai appartient à une seule gare.
 */
public class Quai {

    private Integer numero;

    private Gare gare;

    public Quai() {
    }

    public Quai(Integer numero) {
        this.numero = numero;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public Gare getGare() {
        return gare;
    }

    /** Réservé à {@link Gare#ajouterQuai(Quai)}, qui garde les deux côtés cohérents. */
    void setGare(Gare gare) {
        this.gare = gare;
    }
}
