package fr.cours.info.tp.ferroviaire.gestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GestionClientTest {

    private MockRestServiceServer serveur;
    private GestionClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://gestion");
        serveur = MockRestServiceServer.bindTo(builder).build();
        client = new GestionClient(builder.build());
    }

    @Test
    void consulterTrain_ok() {
        serveur.expect(requestTo("http://gestion/train/consulter?matricule=1234"))
                .andRespond(withSuccess("""
                        {"matricule":"1234","type":"TER","vitesseMax":160,"wagons":[]}""", MediaType.APPLICATION_JSON));

        Train train = client.consulterTrain("1234");

        assertEquals("1234", train.getMatricule());
        assertEquals("TER", train.getType());
    }

    @Test
    void consulterTrain_inconnu_ko() {
        serveur.expect(requestTo("http://gestion/train/consulter?matricule=0")).andRespond(withResourceNotFound());

        assertThrows(IntrouvableException.class, () -> client.consulterTrain("0"));
    }

    @Test
    void rechercherTrajet_ok() {
        serveur.expect(queryParam("gareDepart", "Gare%20C")).andExpect(queryParam("gareArrivee", "Gare%20A"))
                .andRespond(withSuccess("""
                        [{"id":1,"heureDepart":"2027-01-23T08:30:00+01:00","duree":70,"arrets":[],"segments":[]}]""",
                        MediaType.APPLICATION_JSON));

        List<Trajet> trajets = client.rechercherTrajet("Gare C", "Gare A");

        assertEquals(1, trajets.size());
        assertEquals(70, trajets.get(0).getDuree());
    }
}
