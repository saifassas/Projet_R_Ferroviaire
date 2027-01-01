package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;

/**
 * Table représentant un wagon d'un train.
 */
@Entity(name = "wagon")
public class WagonDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Integer numero;

    private Integer nombreDePlaces;

    @ManyToOne(optional = false)
    private TrainDAO train;

    @OneToMany(mappedBy = "wagon", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<PlaceDAO> places = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public Integer getNombreDePlaces() {
        return nombreDePlaces;
    }

    public void setNombreDePlaces(Integer nombreDePlaces) {
        this.nombreDePlaces = nombreDePlaces;
    }

    public TrainDAO getTrain() {
        return train;
    }

    public void setTrain(TrainDAO train) {
        this.train = train;
    }

    public List<PlaceDAO> getPlaces() {
        return places;
    }
}
