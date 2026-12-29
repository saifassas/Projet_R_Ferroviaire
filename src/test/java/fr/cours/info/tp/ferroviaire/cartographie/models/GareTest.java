package fr.cours.info.tp.ferroviaire.cartographie.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GareTest {

    @Test
    void creer_gare_avec_un_quai_ok() {
        Quai quai = new Quai(1);

        Gare gare = new Gare("Le Mans", quai);
        gare.setId(10L);

        assertEquals(10L, gare.getId());
        assertEquals("Le Mans", gare.getNom());
        assertEquals(List.of(quai), gare.getQuais());
        assertEquals(1, gare.getNombreQuais());
        assertEquals(1, quai.getNumero());
        assertSame(gare, quai.getGare());
    }

    @Test
    void creer_gare_sans_quai_ko() {
        assertThrows(NullPointerException.class, () -> new Gare("Le Mans", null));
    }

    @Test
    void ajouter_quai_met_a_jour_le_nombre_de_quais() {
        Gare gare = new Gare("Le Mans", new Quai(1));

        gare.ajouterQuai(new Quai(2));

        assertEquals(2, gare.getQuais().size());
        assertEquals(2, gare.getNombreQuais());
    }

    @Test
    void ajouter_quai_deja_rattache_ko() {
        Quai quai = new Quai(1);
        Gare gare = new Gare("Le Mans", quai);
        Gare autreGare = new Gare("Angers", new Quai(1));

        assertThrows(IllegalArgumentException.class, () -> autreGare.ajouterQuai(quai));
        assertThrows(IllegalArgumentException.class, () -> gare.ajouterQuai(quai));
        assertEquals(1, autreGare.getNombreQuais());
        assertSame(gare, quai.getGare());
    }

    @Test
    void quais_non_modifiables_directement() {
        Gare gare = new Gare("Le Mans", new Quai(1));

        assertThrows(UnsupportedOperationException.class, () -> gare.getQuais().clear());
    }

    @Test
    void constructeur_vide_et_accesseurs_existants_conserves() {
        Gare gare = new Gare();
        gare.setNom("Angers");
        gare.setNombreQuais(3);

        assertEquals("Angers", gare.getNom());
        assertEquals(3, gare.getNombreQuais());
        assertTrue(gare.getQuais().isEmpty());
    }
}
