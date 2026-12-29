package fr.cours.info.tp.ferroviaire.cartographie;

import fr.cours.info.tp.ferroviaire.cartographie.models.CheminFer;
import fr.cours.info.tp.ferroviaire.cartographie.models.Gare;
import fr.cours.info.tp.ferroviaire.cartographie.models.Quai;
import fr.cours.info.tp.ferroviaire.cartographie.models.Voie;
import java.util.List;

/**
 * Point d'entrée de la bibliothèque pour construire la cartographie du réseau.
 */
public class CartographieService {

    /**
     * Crée une gare avec son premier quai.
     */
    public Gare creerGare(String nom, Quai quai) {
        return new Gare(nom, quai);
    }

    /**
     * Associe un quai supplémentaire à une gare.
     */
    public void associerQuai(Gare gare, Quai quai) {
        gare.ajouterQuai(quai);
    }

    /**
     * Relie deux gares par un nouveau chemin de fer constitué d'une première voie.
     */
    public CheminFer associerCheminFer(Gare gareA, Gare gareB, Double distance, Voie voie) {
        return new CheminFer(gareA, gareB, distance, voie);
    }

    /**
     * Ajoute une voie à un chemin de fer.
     */
    public void ajouterVoie(CheminFer cheminFer, Voie voie) {
        cheminFer.ajouterVoie(voie);
    }

    /**
     * Calcule la distance totale d'une succession de chemins de fer.
     *
     * La continuité de la succession n'est pas vérifiée.
     */
    public Double calculerDistance(List<CheminFer> cheminsFer) {
        return cheminsFer.stream().mapToDouble(CheminFer::calculerDistance).sum();
    }
}
