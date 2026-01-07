package com.footballacademy.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Division entity.
 *
 * Recommendation:
 * - Division DOES NOT cascade remove players/trainers (we don't want deleting a division to delete users).
 * - Player and Trainer own the relationship (@ManyToOne) via division_id.
 */
@Entity
@Table(
        name = "divisions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_division_nom_categorie", columnNames = {"nom", "categorie"})
        }
)
public class Division {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String categorie;

    // Not owner side — no cascade remove. Fetch LAZY to avoid heavy loads.
    @OneToMany(mappedBy = "division", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Player> players = new ArrayList<>();

    @OneToMany(mappedBy = "division", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Trainer> trainers = new ArrayList<>();

    public Division() {}

    public Division(String nom, String categorie) {
        this.nom = nom;
        this.categorie = categorie;
    }

    // === Getters / Setters ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public List<Player> getPlayers() { return players; }
    public void setPlayers(List<Player> players) { this.players = players; }

    public List<Trainer> getTrainers() { return trainers; }
    public void setTrainers(List<Trainer> trainers) { this.trainers = trainers; }

    // Convenience helpers (optional)
    public void addPlayer(Player player) {
        if (player == null) return;
        players.add(player);
        player.setDivision(this);
    }

    public void removePlayer(Player player) {
        if (player == null) return;
        players.remove(player);
        player.setDivision(null);
    }

    public void addTrainer(Trainer trainer) {
        if (trainer == null) return;
        trainers.add(trainer);
        trainer.setDivision(this);
    }

    public void removeTrainer(Trainer trainer) {
        if (trainer == null) return;
        trainers.remove(trainer);
        trainer.setDivision(null);
    }

    /**
     * Attempt to nullify references before deletion so DB FK constraints don't block the delete.
     * Note: this runs inside the JPA lifecycle and the EntityManager transaction — in some cases
     * you might prefer to handle this explicitly inside a DivisionService (recommended).
     */
    @PreRemove
    private void preRemove() {
        // Nullify division in children objects. Ensure this executes in a transaction.
        for (Player p : new ArrayList<>(players)) {
            p.setDivision(null);
        }
        for (Trainer t : new ArrayList<>(trainers)) {
            t.setDivision(null);
        }
    }
}






