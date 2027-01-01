package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Table représentant une réservation.
 */
@Entity(name = "reservation")
public class ReservationDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private LocalDateTime dateReservation;

    private String statut;

    @ManyToOne(optional = false)
    private UsagerDAO usager;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordreSegment")
    private List<ReservationSegmentDAO> segments = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public UsagerDAO getUsager() {
        return usager;
    }

    public void setUsager(UsagerDAO usager) {
        this.usager = usager;
    }

    public List<ReservationSegmentDAO> getSegments() {
        return segments;
    }
}
