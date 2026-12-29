package fr.cours.info.tp.ferroviaire.cartographie.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class AiguillageTest {

    @Test
    void aiguillage_et_voie_sans_liaison_par_defaut() {
        Aiguillage aiguillage = new Aiguillage();
        aiguillage.setId(3L);

        assertEquals(3L, aiguillage.getId());
        assertTrue(aiguillage.getVoies().isEmpty());
        assertTrue(new Voie("A-B", 160).getAiguillages().isEmpty());
    }

    @Test
    void aiguillage_relie_plusieurs_voies() {
        Voie voie1 = new Voie("A-B", 160);
        Voie voie2 = new Voie("A-B", 120);
        Aiguillage aiguillage = new Aiguillage();

        aiguillage.ajouterVoie(voie1);
        aiguillage.ajouterVoie(voie2);

        assertEquals(List.of(voie1, voie2), aiguillage.getVoies());
        assertEquals(List.of(aiguillage), voie1.getAiguillages());
        assertEquals(List.of(aiguillage), voie2.getAiguillages());
    }

    @Test
    void voie_peut_avoir_plusieurs_aiguillages() {
        Voie voie = new Voie("A-B", 160);
        Aiguillage aiguillage1 = new Aiguillage();
        Aiguillage aiguillage2 = new Aiguillage();

        aiguillage1.ajouterVoie(voie);
        aiguillage2.ajouterVoie(voie);

        assertEquals(List.of(aiguillage1, aiguillage2), voie.getAiguillages());
    }

    @Test
    void ajouter_deux_fois_la_meme_voie_ko() {
        Voie voie = new Voie("A-B", 160);
        Aiguillage aiguillage = new Aiguillage();
        aiguillage.ajouterVoie(voie);

        assertThrows(IllegalArgumentException.class, () -> aiguillage.ajouterVoie(voie));
        assertEquals(1, aiguillage.getVoies().size());
        assertEquals(1, voie.getAiguillages().size());
    }
}
