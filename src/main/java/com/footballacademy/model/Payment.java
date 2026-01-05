package com.footballacademy.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Double montant;
    
    @Column(nullable = false)
    private LocalDate mois;
    
    @Column(name = "is_paid")
    private boolean isPaid;
    
    @Column(name = "player_id")
    private Long playerId;
    
    @Column(name = "parent_id")
    private Long parentId;
    
    // Constructeurs
    public Payment() {}
    
    public Payment(Double montant, LocalDate mois, Long playerId, Long parentId) {
        this.montant = montant;
        this.mois = mois;
        this.playerId = playerId;
        this.parentId = parentId;
        this.isPaid = false;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }
    
    public LocalDate getMois() { return mois; }
    public void setMois(LocalDate mois) { this.mois = mois; }
    
    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }
    
    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }
    
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
}






