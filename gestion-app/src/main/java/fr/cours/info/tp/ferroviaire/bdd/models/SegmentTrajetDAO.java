package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * Table représentant un segment de trajet entre deux arrêts.
 */
@Entity(name = "segment_trajet")
public class SegmentTrajetDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Integer ordre;

    private Double distance;

    @ManyToOne(optional = false)
    private VoieDAO voie;

    @ManyToOne(optional = false)
    private TrainDAO train;

    @ManyToOne(optional = false)
    private TrajetDAO trajet;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getOrdre() {
        return ordre;
    }

    public void setOrdre(Integer ordre) {
        this.ordre = ordre;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public VoieDAO getVoie() {
        return voie;
    }

    public void setVoie(VoieDAO voie) {
        this.voie = voie;
    }

    public TrainDAO getTrain() {
        return train;
    }

    public void setTrain(TrainDAO train) {
        this.train = train;
    }

    public TrajetDAO getTrajet() {
        return trajet;
    }

    public void setTrajet(TrajetDAO trajet) {
        this.trajet = trajet;
    }
}
