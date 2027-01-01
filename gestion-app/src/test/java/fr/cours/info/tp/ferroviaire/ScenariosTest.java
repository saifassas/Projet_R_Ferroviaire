package fr.cours.info.tp.ferroviaire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.cours.info.tp.ferroviaire.cartographie.ReseauService;
import fr.cours.info.tp.ferroviaire.bdd.models.CheminFerDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.train.TrainService;
import fr.cours.info.tp.ferroviaire.trajet.Etape;
import fr.cours.info.tp.ferroviaire.trajet.TrajetService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Scénarios 1, 2 et 3 du TP, avec la base H2 réelle. */
@SpringBootTest
@Transactional
class ScenariosTest {

    private static final LocalDateTime DEPART = LocalDateTime.of(2027, 1, 23, 8, 30);

    @Autowired
    private ReseauService reseau;
    @Autowired
    private TrainService trains;
    @Autowired
    private TrajetService trajets;

    private GareDAO gareA;
    private GareDAO gareB;
    private GareDAO gareC;
    private CheminFerDAO cheminAB;
    private CheminFerDAO cheminBC;

    private void scenario1() {
        gareA = reseau.creerGare("Gare A", 1);
        gareC = reseau.creerGare("Gare C", 1);
        gareB = reseau.creerGare("Gare B", 1);
        cheminAB = reseau.creerCheminFer(gareA.getId(), gareB.getId(), 97.5, "alterné", 160);
        cheminBC = reseau.creerCheminFer(gareB.getId(), gareC.getId(), 88.0, "B-C", 220);
        reseau.ajouterVoie(cheminBC.getId(), "C-B", 220);
    }

    private void scenario2() {
        trains.creer("8921");
        trains.modifier(new Train("8921").type("TER").vitesseMax(160));
        for (int places : new int[] {20, 20, 30}) {
            trains.nouveauWagon(new Train("8921"), places);
        }
    }

    private Trajet scenario3() {
        return trajets.creer(DEPART, gareA.getId(), 1, "8921",
                List.of(new Etape(voie(cheminAB, 0), 1), new Etape(voie(cheminBC, 0), 1)));
    }

    private static Long voie(CheminFerDAO chemin, int index) {
        return chemin.getVoies().get(index).getId();
    }

    @Test
    void scenario_1_gare_avec_deux_chemins_de_fer() {
        scenario1();

        assertEquals(1, gareB.getNombreQuais());
        assertEquals(1, cheminAB.getVoies().size());
        assertEquals(2, cheminBC.getVoies().size());
    }

    @Test
    void scenario_2_ter_avec_trois_wagons() {
        scenario2();

        Train train = trains.rechercher("8921");
        assertEquals("TER", train.getType());
        assertEquals(List.of(20, 20, 30), train.getWagons().stream().map(Wagon::getNombreDePlaces).toList());
    }

    @Test
    void scenario_3_trajet_de_A_a_C_passant_par_B() {
        scenario1();
        scenario2();

        Trajet trajet = scenario3();

        assertEquals(List.of("Gare A", "Gare B", "Gare C"),
                trajet.getArrets().stream().map(a -> a.getGare().getNom()).toList());
        assertEquals(2, trajet.getSegments().size());
        assertTrue(trajet.getSegments().stream().allMatch(s -> s.getTrain().getMatricule().equals("8921")));
        // 97,5 km puis 88 km à 160 km/h : 37 min + 33 min
        assertEquals(70, trajet.getDuree());
        assertEquals(DEPART.plusMinutes(37), trajet.getArrets().get(1).getDateHoraire().toLocalDateTime());
    }

    @Test
    void rechercher_respecte_le_sens_du_trajet() {
        scenario1();
        scenario2();
        scenario3();

        assertEquals(1, trajets.rechercher("Gare A", "Gare C").size());
        assertEquals(1, trajets.rechercher("gare b", "gare c").size());
        assertTrue(trajets.rechercher("Gare C", "Gare A").isEmpty());
    }

    @Test
    void modifier_recalcule_la_duree_et_les_horaires() {
        scenario1();
        scenario2();
        Trajet trajet = scenario3();
        trains.creer("TGV1");
        trains.modifier(new Train("TGV1").type("TGV").vitesseMax(320));

        Trajet modifie = trajets.modifier(trajet.getId(), DEPART.plusHours(1), "TGV1");

        // limité par les voies : 160 km/h puis 220 km/h, soit 37 min + 24 min
        assertEquals(61, modifie.getDuree());
        assertEquals(DEPART.plusHours(1), modifie.getHeureDepart().toLocalDateTime());
    }

    @Test
    void trajet_invalide_ko() {
        scenario1();
        scenario2();

        assertThrows(IllegalArgumentException.class, () -> trajets.creer(DEPART, gareA.getId(), 1, "8921",
                List.of(new Etape(voie(cheminBC, 0), 1))));
        assertThrows(IllegalArgumentException.class, () -> trajets.creer(DEPART, gareA.getId(), 1, "8921",
                List.of(new Etape(voie(cheminAB, 0), 9))));
        assertThrows(IllegalArgumentException.class,
                () -> trajets.creer(DEPART, gareA.getId(), 1, "8921", List.of()));
    }

    @Test
    void supprimer_trajet_ok() {
        scenario1();
        scenario2();
        Trajet trajet = scenario3();

        trajets.supprimer(trajet.getId());

        assertTrue(trajets.rechercher("Gare A", "Gare C").isEmpty());
    }

    @Test
    void creer_gare_invalide_ko() {
        reseau.creerGare("Gare A", 1);

        assertThrows(IllegalArgumentException.class, () -> reseau.creerGare("Gare A", 1));
        assertThrows(IllegalArgumentException.class, () -> reseau.creerGare("Gare D", 0));
    }
}
