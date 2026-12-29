package fr.cours.info.tp.ferroviaire.cartographie.models;
/**
 * Représente une gare du réseau ferroviaire.
 *
 * Une gare possède un nom et un nombre de quais.
 */
public class Gare {

    private int nombreQuais;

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
