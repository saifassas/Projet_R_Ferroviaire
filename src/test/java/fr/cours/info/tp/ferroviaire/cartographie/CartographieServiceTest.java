package fr.cours.info.tp.ferroviaire.cartographie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import fr.cours.info.tp.ferroviaire.cartographie.models.CheminFer;
import fr.cours.info.tp.ferroviaire.cartographie.models.Gare;
import fr.cours.info.tp.ferroviaire.cartographie.models.Quai;
import fr.cours.info.tp.ferroviaire.cartographie.models.Voie;
import java.util.List;
import org.junit.jupiter.api.Test;

class CartographieServiceTest {

    private final CartographieService service = new CartographieService();

    @Test
    void creerGare_avec_un_quai_ok() {
        Quai quai = new Quai(1);

        Gare gare = service.creerGare("Le Mans", quai);

        assertEquals("Le Mans", gare.getNom());
        assertEquals(List.of(quai), gare.getQuais());
    }

    @Test
    void associerQuai_ok() {
        Gare gare = service.creerGare("Le Mans", new Quai(1));
        Quai quai = new Quai(2);

        service.associerQuai(gare, quai);

        assertEquals(2, gare.getNombreQuais());
        assertSame(gare, quai.getGare());
    }

    /** Scénario 1 du TP : une gare avec un quai, deux chemins de fer, l'un à une voie, l'autre à deux. */
    @Test
    void scenario_1_nouvelle_gare_avec_deux_chemins_de_fer() {
        Gare gareA = service.creerGare("Gare A", new Quai(1));
        Gare gareC = service.creerGare("Gare C", new Quai(1));

        Gare gareB = service.creerGare("Gare B", new Quai(1));
        CheminFer cheminAB = service.associerCheminFer(gareA, gareB, 97.5, new Voie("A-B", 160));
        CheminFer cheminBC = service.associerCheminFer(gareB, gareC, 88.0, new Voie("B-C", 220));
        service.ajouterVoie(cheminBC, new Voie("C-B", 220));

        assertEquals(1, gareB.getNombreQuais());
        assertEquals(List.of(cheminAB, cheminBC), gareB.getCheminsFer());
        assertEquals(1, cheminAB.getVoies().size());
        assertEquals(2, cheminBC.getVoies().size());
        assertEquals(List.of(cheminAB), gareA.getCheminsFer());
        assertEquals(List.of(cheminBC), gareC.getCheminsFer());
    }

    @Test
    void calculerDistance_additionne_une_succession_de_chemins() {
        Gare gareA = service.creerGare("Gare A", new Quai(1));
        Gare gareB = service.creerGare("Gare B", new Quai(1));
        Gare gareC = service.creerGare("Gare C", new Quai(1));
        CheminFer cheminAB = service.associerCheminFer(gareA, gareB, 97.5, new Voie("A-B", 160));
        CheminFer cheminBC = service.associerCheminFer(gareB, gareC, 88.0, new Voie("B-C", 160));

        assertEquals(97.5, service.calculerDistance(List.of(cheminAB)));
        assertEquals(185.5, service.calculerDistance(List.of(cheminAB, cheminBC)));
        assertEquals(0.0, service.calculerDistance(List.of()));
    }
}
