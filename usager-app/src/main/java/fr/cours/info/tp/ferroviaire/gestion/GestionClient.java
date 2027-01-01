package fr.cours.info.tp.ferroviaire.gestion;

import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import java.util.List;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Appelle l'API REST de l'application de gestion.
 */
@Component
public class GestionClient {

    private final RestClient client;

    @Autowired
    public GestionClient(RestClient client) {
        this.client = client;
    }

    public Train consulterTrain(String matricule) {
        try {
            return client.get().uri("/train/consulter?matricule={matricule}", matricule)
                    .retrieve().body(Train.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new IntrouvableException("Aucun train ne correspond au matricule " + matricule);
        }
    }

    public List<Trajet> rechercherTrajet(String gareDepart, String gareArrivee) {
        return client.get()
                .uri("/trajet/rechercher?gareDepart={depart}&gareArrivee={arrivee}", gareDepart, gareArrivee)
                .retrieve().body(new ParameterizedTypeReference<List<Trajet>>() { });
    }
}
