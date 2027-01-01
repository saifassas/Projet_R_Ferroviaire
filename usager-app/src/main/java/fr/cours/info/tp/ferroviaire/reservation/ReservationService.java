package fr.cours.info.tp.ferroviaire.reservation;

import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationSegmentDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.UsagerDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.UsagerRepository;
import fr.cours.info.tp.ferroviaire.erreurs.IntrouvableException;
import fr.cours.info.tp.ferroviaire.gestion.GestionClient;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.openapitools.model.Arret;
import org.openapitools.model.Place;
import org.openapitools.model.SegmentTrajet;
import org.openapitools.model.Train;
import org.openapitools.model.Trajet;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Recherche des trajets et gère les réservations des usagers.
 */
@Service
public class ReservationService {

    private static final String CONFIRMEE = "CONFIRMEE";
    private static final String ANNULEE = "ANNULEE";

    /** Place choisie dans un train. */
    private record PlaceChoisie(Integer wagon, String place) {
    }

    private final GestionClient gestion;
    private final ReservationRepository reservations;
    private final UsagerRepository usagers;

    @Autowired
    public ReservationService(GestionClient gestion, ReservationRepository reservations, UsagerRepository usagers) {
        this.gestion = gestion;
        this.reservations = reservations;
        this.usagers = usagers;
    }

    /**
     * Recherche les trajets entre deux gares, limités à la portion demandée par l'usager.
     */
    public List<Trajet> rechercherTrajet(String gareDepart, String gareArrivee) {
        return gestion.rechercherTrajet(gareDepart, gareArrivee).stream()
                .map(trajet -> limiter(trajet, gareDepart, gareArrivee)).toList();
    }

    /**
     * Indique s'il reste une place du type demandé, libre sur tout le trajet.
     */
    @Transactional(readOnly = true)
    public boolean verifierDisponibilite(Trajet trajet, String typePlace) {
        return choisirPlaces(trajet, typePlace).isPresent();
    }

    /**
     * Réserve une place sur chaque segment du trajet. L'usager garde la même place tant qu'il reste dans le même train.
     *
     * @throws IllegalArgumentException s'il ne reste aucune place du type demandé
     */
    @Transactional
    public ReservationDAO reserver(String nom, String email, Trajet trajet, String typePlace) {
        Map<String, PlaceChoisie> places = choisirPlaces(trajet, typePlace).orElseThrow(
                () -> new IllegalArgumentException("Il ne reste aucune place côté " + typePlace + " sur ce trajet"));
        ReservationDAO reservation = new ReservationDAO();
        reservation.setDateReservation(LocalDateTime.now());
        reservation.setStatut(CONFIRMEE);
        reservation.setUsager(trouverOuCreerUsager(nom, email));
        for (int i = 0; i < trajet.getSegments().size(); i++) {
            SegmentTrajet segment = trajet.getSegments().get(i);
            Arret depart = trajet.getArrets().get(i);
            String matricule = segment.getTrain().getMatricule();
            ReservationSegmentDAO dao = new ReservationSegmentDAO();
            dao.setTrajetId(trajet.getId());
            dao.setOrdreSegment(segment.getOrdre());
            dao.setMatriculeTrain(matricule);
            dao.setNumeroWagon(places.get(matricule).wagon());
            dao.setNumeroPlace(places.get(matricule).place());
            dao.setGareDepart(depart.getGare().getNom());
            dao.setQuaiDepart(depart.getQuai().getNumero());
            dao.setHeureDepart(depart.getDateHoraire().toLocalDateTime());
            dao.setGareArrivee(trajet.getArrets().get(i + 1).getGare().getNom());
            dao.setReservation(reservation);
            reservation.getSegments().add(dao);
        }
        return reservations.save(reservation);
    }

    /**
     * Annule une réservation, ce qui libère ses places.
     */
    @Transactional
    public void annulerReservation(Long id) {
        consulter(id).setStatut(ANNULEE);
    }

    public ReservationDAO consulter(Long id) {
        return reservations.findById(id)
                .orElseThrow(() -> new IntrouvableException("Réservation " + id + " introuvable"));
    }

    private UsagerDAO trouverOuCreerUsager(String nom, String email) {
        UsagerDAO usager = usagers.findByEmail(email);
        if (usager == null) {
            usager = new UsagerDAO();
            usager.setNom(nom);
            usager.setEmail(email);
            usagers.save(usager);
        }
        return usager;
    }

    /** Choisit une place par train emprunté ; vide si l'un des trains n'a plus de place libre. */
    private Optional<Map<String, PlaceChoisie>> choisirPlaces(Trajet trajet, String typePlace) {
        List<ReservationSegmentDAO> occupees = reservations.placesOccupees(trajet.getId());
        Map<String, PlaceChoisie> choix = new HashMap<>();
        for (SegmentTrajet segment : trajet.getSegments()) {
            Train train = segment.getTrain();
            if (choix.containsKey(train.getMatricule())) {
                continue;
            }
            List<Integer> ordres = trajet.getSegments().stream()
                    .filter(s -> s.getTrain().getMatricule().equals(train.getMatricule()))
                    .map(SegmentTrajet::getOrdre).toList();
            Optional<PlaceChoisie> place = placeLibre(train, typePlace, ordres, occupees);
            if (place.isEmpty()) {
                return Optional.empty();
            }
            choix.put(train.getMatricule(), place.get());
        }
        return Optional.of(choix);
    }

    private static Optional<PlaceChoisie> placeLibre(Train train, String typePlace, List<Integer> ordres,
            List<ReservationSegmentDAO> occupees) {
        for (Wagon wagon : train.getWagons()) {
            for (Place place : wagon.getPlaces()) {
                boolean occupee = occupees.stream().anyMatch(o -> ordres.contains(o.getOrdreSegment())
                        && Objects.equals(o.getMatriculeTrain(), train.getMatricule())
                        && Objects.equals(o.getNumeroWagon(), wagon.getNumero())
                        && Objects.equals(o.getNumeroPlace(), place.getNumero()));
                if (!occupee && place.getEmplacement().equals(typePlace)) {
                    return Optional.of(new PlaceChoisie(wagon.getNumero(), place.getNumero()));
                }
            }
        }
        return Optional.empty();
    }

    /** Ne garde que les arrêts et segments entre les deux gares, avec les horaires en heure locale. */
    private static Trajet limiter(Trajet trajet, String gareDepart, String gareArrivee) {
        List<Arret> arrets = trajet.getArrets();
        int debut = indexGare(arrets, gareDepart, 0);
        int fin = indexGare(arrets, gareArrivee, debut + 1);
        List<Arret> portion = arrets.subList(debut, fin + 1).stream()
                .map(a -> new Arret().ordre(a.getOrdre()).gare(a.getGare()).quai(a.getQuai())
                        .dateHoraire(heureLocale(a.getDateHoraire()))).toList();
        OffsetDateTime depart = portion.get(0).getDateHoraire();
        OffsetDateTime arrivee = portion.get(portion.size() - 1).getDateHoraire();
        return new Trajet().id(trajet.getId()).heureDepart(depart)
                .duree((int) Duration.between(depart, arrivee).toMinutes())
                .arrets(portion).segments(trajet.getSegments().subList(debut, fin));
    }

    private static int indexGare(List<Arret> arrets, String nom, int debut) {
        for (int i = debut; i < arrets.size(); i++) {
            if (arrets.get(i).getGare().getNom().equalsIgnoreCase(nom)) {
                return i;
            }
        }
        throw new IllegalArgumentException("La gare " + nom + " n'est pas desservie par ce trajet");
    }

    private static OffsetDateTime heureLocale(OffsetDateTime date) {
        return date.atZoneSameInstant(ZoneId.systemDefault()).toOffsetDateTime();
    }
}
