package fr.cours.info.tp.ferroviaire.train;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;

@ExtendWith(MockitoExtension.class)
class TrainServiceTest {

    @Mock
    private TrainRepository repository;

    @InjectMocks
    private TrainService service;

    @Test
    void creer_matricule_ok() {
        Train train = service.creer("8921");

        assertEquals("8921", train.getMatricule());
        assertNotNull(train.getWagons());
        assertTrue(train.getWagons().isEmpty());
        verify(repository).save(any(TrainDAO.class));
    }

    @Test
    void creer_matricule_existant_ko() {
        when(repository.findByMatricule("8921")).thenReturn(train("8921"));

        assertThrows(IllegalArgumentException.class, () -> service.creer("8921"));
        verify(repository, never()).save(any());
    }

    @Test
    void rechercher_ok() {
        when(repository.findByMatricule("8921")).thenReturn(train("8921"));

        Train train = service.rechercher("8921");

        assertEquals("8921", train.getMatricule());
        assertEquals("TER", train.getType());
        assertEquals(160, train.getVitesseMax());
    }

    @Test
    void rechercher_matricule_inconnu_ko() {
        assertThrows(IntrouvableException.class, () -> service.rechercher("0000"));
    }

    @Test
    void nouveauWagon_numerote_le_wagon_et_cree_ses_places() {
        when(repository.findByMatricule("8921")).thenReturn(train("8921"));

        service.nouveauWagon(new Train("8921"), 20);
        Wagon wagon = service.nouveauWagon(new Train("8921"), 30);

        assertEquals(2, wagon.getNumero());
        assertEquals(30, wagon.getNombreDePlaces());
        assertEquals(30, wagon.getPlaces().size());
        assertEquals("fenêtre", wagon.getPlaces().get(0).getEmplacement());
        assertEquals("couloir", wagon.getPlaces().get(1).getEmplacement());
    }

    @Test
    void retirerWagon_ok() {
        when(repository.findByMatricule("8921")).thenReturn(train("8921"));
        Wagon wagon = service.nouveauWagon(new Train("8921"), 20);

        service.retirerWagon(new Train("8921"), wagon);

        assertTrue(service.rechercher("8921").getWagons().isEmpty());
    }

    private static TrainDAO train(String matricule) {
        TrainDAO train = new TrainDAO();
        train.setMatricule(matricule);
        train.setType("TER");
        train.setVitesseMax(160);
        return train;
    }
}
