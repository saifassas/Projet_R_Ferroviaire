package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/**
 * Table représentant une place réservée sur un segment de trajet.
 */
@Entity(name = "reservation_segment")
public class ReservationSegmentDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Long trajetId;

    private Integer ordreSegment;

    private String matriculeTrain;

    private Integer numeroWagon;

    private String numeroPlace;

    private String gareDepart;

    private Integer quaiDepart;

    private LocalDateTime heureDepart;

    private String gareArrivee;

    @ManyToOne(optional = false)
    private ReservationDAO reservation;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTrajetId() {
        return trajetId;
    }

    public void setTrajetId(Long trajetId) {
        this.trajetId = trajetId;
    }

    public Integer getOrdreSegment() {
        return ordreSegment;
    }

    public void setOrdreSegment(Integer ordreSegment) {
        this.ordreSegment = ordreSegment;
    }

    public String getMatriculeTrain() {
        return matriculeTrain;
    }

    public void setMatriculeTrain(String matriculeTrain) {
        this.matriculeTrain = matriculeTrain;
    }

    public Integer getNumeroWagon() {
        return numeroWagon;
    }

    public void setNumeroWagon(Integer numeroWagon) {
        this.numeroWagon = numeroWagon;
    }

    public String getNumeroPlace() {
        return numeroPlace;
    }

    public void setNumeroPlace(String numeroPlace) {
        this.numeroPlace = numeroPlace;
    }

    public String getGareDepart() {
        return gareDepart;
    }

    public void setGareDepart(String gareDepart) {
        this.gareDepart = gareDepart;
    }

    public Integer getQuaiDepart() {
        return quaiDepart;
    }

    public void setQuaiDepart(Integer quaiDepart) {
        this.quaiDepart = quaiDepart;
    }

    public LocalDateTime getHeureDepart() {
        return heureDepart;
    }

    public void setHeureDepart(LocalDateTime heureDepart) {
        this.heureDepart = heureDepart;
    }

    public String getGareArrivee() {
        return gareArrivee;
    }

    public void setGareArrivee(String gareArrivee) {
        this.gareArrivee = gareArrivee;
    }

    public ReservationDAO getReservation() {
        return reservation;
    }

    public void setReservation(ReservationDAO reservation) {
        this.reservation = reservation;
    }
}
