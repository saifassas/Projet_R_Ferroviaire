package fr.cours.info.tp.ferroviaire.trajet;

/**
 * Étape d'un trajet à créer : la voie empruntée et le quai d'arrivée dans la gare suivante.
 */
public record Etape(Long voieId, Integer quaiArrivee) {
}
