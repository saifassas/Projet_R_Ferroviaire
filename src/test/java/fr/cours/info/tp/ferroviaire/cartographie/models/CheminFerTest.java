package fr.cours.info.tp.ferroviaire.cartographie.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CheminFerTest {

    private Gare gareA;
    private Gare gareB;

    @BeforeEach
    void setUp() {
        gareA = new Gare("Le Mans", new Quai(1));
        gareB = new Gare("Angers", new Quai(1));
    }

    @Test
    void creer_chemin_relie_les_deux_gares() {
        Voie voie = new Voie("A-B", 160);

        CheminFer chemin = new CheminFer(gareA, gareB, 97.5, voie);
        chemin.setId(5L);

        assertEquals(5L, chemin.getId());
        assertSame(gareA, chemin.getGareA());
        assertSame(gareB, chemin.getGareB());
        assertEquals(List.of(chemin), gareA.getCheminsFer());
        assertEquals(List.of(chemin), gareB.getCheminsFer());
        assertEquals(List.of(voie), chemin.getVoies());
        assertSame(chemin, voie.getCheminFer());
    }

    @Test
    void voie_porte_sens_et_vitesse_max() {
        Voie voie = new Voie("A-B", 160);
        voie.setId(7L);

        assertEquals(7L, voie.getId());
        assertEquals("A-B", voie.getSens());
        assertEquals(160, voie.getVitesseMax());
    }

    @Test
    void ajouter_une_deuxieme_voie_ok() {
        CheminFer chemin = new CheminFer(gareA, gareB, 97.5, new Voie("A-B", 160));

        chemin.ajouterVoie(new Voie("B-A", 160));

        assertEquals(2, chemin.getVoies().size());
    }

    @Test
    void ajouter_voie_d_un_autre_chemin_ko() {
        Voie voie = new Voie("A-B", 160);
        new CheminFer(gareA, gareB, 97.5, voie);
        CheminFer autre = new CheminFer(gareA, gareB, 110.0, new Voie("A-B", 220));

        assertThrows(IllegalArgumentException.class, () -> autre.ajouterVoie(voie));
        assertEquals(1, autre.getVoies().size());
    }

    @Test
    void calculer_distance_retourne_la_distance_du_chemin() {
        CheminFer chemin = new CheminFer(gareA, gareB, 97.5, new Voie("A-B", 160));

        assertEquals(97.5, chemin.calculerDistance());
    }

    @Test
    void creer_chemin_invalide_ko_sans_modifier_les_gares() {
        Voie voie = new Voie("A-B", 160);

        assertThrows(NullPointerException.class, () -> new CheminFer(gareA, null, 97.5, voie));
        assertThrows(NullPointerException.class, () -> new CheminFer(gareA, gareB, null, voie));
        assertThrows(NullPointerException.class, () -> new CheminFer(gareA, gareB, 97.5, null));
        assertThrows(IllegalArgumentException.class, () -> new CheminFer(gareA, gareA, 97.5, voie));
        assertTrue(gareA.getCheminsFer().isEmpty());
        assertTrue(gareB.getCheminsFer().isEmpty());
    }

    @Test
    void une_gare_peut_avoir_plusieurs_chemins() {
        Gare gareC = new Gare("Nantes", new Quai(1));

        CheminFer ab = new CheminFer(gareA, gareB, 97.5, new Voie("A-B", 160));
        CheminFer bc = new CheminFer(gareB, gareC, 88.0, new Voie("B-C", 160));

        assertEquals(List.of(ab, bc), gareB.getCheminsFer());
    }
}
