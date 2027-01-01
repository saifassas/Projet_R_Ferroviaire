package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/**
 * Table représentant un arrêt d'un trajet.
 */
@Entity(name = "arret")
public class ArretDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private Integer ordre;

    private LocalDateTime dateHoraire;

    @ManyToOne(optional = false)
    private GareDAO gare;

    private Integer quai;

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

    public LocalDateTime getDateHoraire() {
        return dateHoraire;
    }

    public void setDateHoraire(LocalDateTime dateHoraire) {
        this.dateHoraire = dateHoraire;
    }

    public GareDAO getGare() {
        return gare;
    }

    public void setGare(GareDAO gare) {
        this.gare = gare;
    }

    public Integer getQuai() {
        return quai;
    }

    public void setQuai(Integer quai) {
        this.quai = quai;
    }

    public TrajetDAO getTrajet() {
        return trajet;
    }

    public void setTrajet(TrajetDAO trajet) {
        this.trajet = trajet;
    }
}
