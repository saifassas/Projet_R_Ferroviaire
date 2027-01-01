package fr.cours.info.tp.ferroviaire.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationSegmentDAO;
import fr.cours.info.tp.ferroviaire.gestion.GestionClient;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openapitools.model.Arret;
import org.openapitools.model.Gare;
import org.openapitools.model.Place;
import org.openapitools.model.Quai;
import org.openapitools.model.SegmentTrajet;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

/** Scénario 4 du TP : le train va de C à A en passant par B et a une place fenêtre et une place couloir. */
@SpringBootTest
@Transactional
class Scenario4Test {

    private static final LocalDateTime DEPART = LocalDateTime.of(2027, 1, 23, 8, 30);

    @MockitoBean
    private GestionClient gestion;

    @Autowired
    private ReservationService service;

    @BeforeEach
    void setUp() {
        when(gestion.rechercherTrajet(anyString(), anyString())).thenReturn(List.of(trajetCBA()));
    }

    @Test
    void deux_usagers_dans_le_meme_train_sur_la_section_C_B() {
        ReservationDAO versB = service.reserver("Alice", "alice@example.com", trajet("Gare C", "Gare B"), "fenêtre");
        ReservationDAO versA = service.reserver("Bob", "bob@example.com", trajet("Gare C", "Gare A"), "couloir");

        assertEquals(1, versB.getSegments().size());
        assertEquals(2, versA.getSegments().size());
        ReservationSegmentDAO alice = versB.getSegments().get(0);
        ReservationSegmentDAO bob = versA.getSegments().get(0);
        assertEquals("Gare C", alice.getGareDepart());
        assertEquals("Gare B", alice.getGareArrivee());
        assertEquals(DEPART, alice.getHeureDepart());
        assertEquals(alice.getHeureDepart(), bob.getHeureDepart());
        assertEquals(alice.getOrdreSegment(), bob.getOrdreSegment());
        assertEquals(alice.getMatriculeTrain(), bob.getMatriculeTrain());
        assertNotEquals(alice.getNumeroPlace(), bob.getNumeroPlace());
    }

    @Test
    void trajet_limite_aux_gares_demandees() {
        Trajet trajet = trajet("Gare B", "Gare A");

        assertEquals(DEPART.plusMinutes(33), trajet.getHeureDepart().toLocalDateTime());
        assertEquals(37, trajet.getDuree());
        assertEquals(1, trajet.getSegments().size());
        assertEquals(2, trajet.getSegments().get(0).getOrdre());
    }

    @Test
    void place_deja_prise_ko_puis_liberee_par_annulation() {
        Trajet trajet = trajet("Gare C", "Gare B");
        ReservationDAO alice = service.reserver("Alice", "alice@example.com", trajet, "fenêtre");

        assertFalse(service.verifierDisponibilite(trajet, "fenêtre"));
        assertFalse(service.verifierDisponibilite(trajet("Gare C", "Gare A"), "fenêtre"));
        assertTrue(service.verifierDisponibilite(trajet("Gare B", "Gare A"), "fenêtre"));
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver("Bob", "bob@example.com", trajet, "fenêtre"));

        service.annulerReservation(alice.getId());

        assertEquals("ANNULEE", service.consulter(alice.getId()).getStatut());
        assertTrue(service.verifierDisponibilite(trajet, "fenêtre"));
    }

    private Trajet trajet(String depart, String arrivee) {
        return service.rechercherTrajet(depart, arrivee).get(0);
    }

    private static Trajet trajetCBA() {
        Train train = new Train("8921").addWagonsItem(new Wagon().numero(1).nombreDePlaces(2)
                .addPlacesItem(new Place().numero("1").emplacement("fenêtre"))
                .addPlacesItem(new Place().numero("2").emplacement("couloir")));
        return new Trajet().id(1L).heureDepart(date(0)).duree(70)
                .arrets(List.of(arret(1, "Gare C", 0), arret(2, "Gare B", 33), arret(3, "Gare A", 70)))
                .segments(List.of(new SegmentTrajet().ordre(1).train(train), new SegmentTrajet().ordre(2).train(train)));
    }

    private static Arret arret(int ordre, String gare, int minutes) {
        return new Arret().ordre(ordre).gare(new Gare().nom(gare)).quai(new Quai().numero(1)).dateHoraire(date(minutes));
    }

    private static OffsetDateTime date(int minutes) {
        return DEPART.plusMinutes(minutes).atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }
}
