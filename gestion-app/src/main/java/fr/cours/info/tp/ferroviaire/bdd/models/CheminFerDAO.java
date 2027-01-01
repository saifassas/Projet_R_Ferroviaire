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
 * Table représentant un chemin de fer entre deux gares.
 */
@Entity(name = "chemin_fer")
public class CheminFerDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Double distance;

    @ManyToOne(optional = false)
    private GareDAO gareA;

    @ManyToOne(optional = false)
    private GareDAO gareB;

    @OneToMany(mappedBy = "cheminFer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<VoieDAO> voies = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public GareDAO getGareA() {
        return gareA;
    }

    public void setGareA(GareDAO gareA) {
        this.gareA = gareA;
    }

    public GareDAO getGareB() {
        return gareB;
    }

    public void setGareB(GareDAO gareB) {
        this.gareB = gareB;
    }

    public List<VoieDAO> getVoies() {
        return voies;
    }
}
