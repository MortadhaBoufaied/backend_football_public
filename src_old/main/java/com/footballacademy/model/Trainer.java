package com.footballacademy.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "trainers")
public class Trainer {

    /** Shared PK with User stored in column user_id */
    @Id
    @Column(name = "user_id")
    private Long id;

    private String speciality;
    private String experience;
    private String license;
    private String notes;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    // Trainer owns the relationship via trainers.division_id (see Division.java comment)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id", foreignKey = @ForeignKey(name = "fk_trainer_division"))
    @JsonIgnore
    private Division division;

    public Trainer() {}

    public Trainer(User user) { this.user = user; }

    public Long getId() { return id; }

    public String getSpeciality() { return speciality; }
    public void setSpeciality(String speciality) { this.speciality = speciality; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getLicense() { return license; }
    public void setLicense(String license) { this.license = license; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Division getDivision() { return division; }
    public void setDivision(Division division) { this.division = division; }
}






