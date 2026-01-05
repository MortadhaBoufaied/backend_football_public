package com.footballacademy.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "trainings")
@PrimaryKeyJoinColumn(name = "activity_id")
public class Training extends Activity {

    private String sessionType;
    private String objectives;

    // Constructors
    public Training() {}

    public Training(Long trainerId, String titre, String description, LocalDate date, String lieu,
                    String sessionType, String objectives) {
        super(trainerId, titre, description, date, lieu);
        this.sessionType = sessionType;
        this.objectives = objectives;
    }

    // Getters and Setters
    public String getSessionType() {
        return sessionType;
    }

    public void setSessionType(String sessionType) {
        this.sessionType = sessionType;
    }

    public String getObjectives() {
        return objectives;
    }

    public void setObjectives(String objectives) {
        this.objectives = objectives;
    }
}






