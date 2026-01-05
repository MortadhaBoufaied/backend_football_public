package com.footballacademy.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class Admin {

    @Id
    private Long id; // Shared with User

    private String responsibility;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    public Admin() {}

    public Admin(User user, String responsibility) {
        this.user = user;
        this.responsibility = responsibility != null ? responsibility : "";
    }

    public Long getId() { return id; }

    public String getResponsibility() { return responsibility; }
    public void setResponsibility(String responsibility) { this.responsibility = responsibility; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}






