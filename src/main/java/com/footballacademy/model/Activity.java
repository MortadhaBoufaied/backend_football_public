package com.footballacademy.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "activities")
@Inheritance(strategy = InheritanceType.JOINED)
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "trainer_id")
    private Long trainerId;
    
    @Column(nullable = false)
    private String titre;
    
    private String description;
    
    @Column(nullable = false)
    private LocalDate date;
    
    private String lieu;
    
    // Constructeurs
    public Activity() {}
    
    public Activity(Long trainerId, String titre, String description, LocalDate date, String lieu) {
        this.trainerId = trainerId;
        this.titre = titre;
        this.description = description;
        this.date = date;
        this.lieu = lieu;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getTrainerId() { return trainerId; }
    public void setTrainerId(Long trainerId) { this.trainerId = trainerId; }
    
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }
}






