package com.footballacademy.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(name = "date_naissance")
    private LocalDate dateNaiss;

    private String tel;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String mdp;

    // Add role field to determine which entity to create
    @Enumerated(EnumType.STRING)
    @Column(name = "main_role", nullable = false)
    private UserRole mainRole;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    // Add enum for user roles
    public enum UserRole {
        PLAYER, PARENT, TRAINER, ADMIN
    }

    public User() {}

    public User(String nom, LocalDate dateNaiss, String tel, String email, String mdp, UserRole mainRole) {
        this.nom = nom;
        this.dateNaiss = dateNaiss;
        this.tel = tel;
        this.email = email;
        this.mdp = mdp;
        this.mainRole = mainRole;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public LocalDate getDateNaiss() { return dateNaiss; }
    public void setDateNaiss(LocalDate dateNaiss) { this.dateNaiss = dateNaiss; }

    public String getTel() { return tel; }
    public void setTel(String tel) { this.tel = tel; }


public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMdp() { return mdp; }
    public void setMdp(String mdp) { this.mdp = mdp; }

    public UserRole getMainRole() { return mainRole; }
    public void setMainRole(UserRole mainRole) { this.mainRole = mainRole; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }
    public void addRole(Role role) { this.roles.add(role); }

    /**
     * Convenience check for roles (supports both mainRole enum and mapped Role entities).
     */
    public boolean hasRole(String roleName) {
        if (roleName == null) return false;
        String rn = roleName.trim().toUpperCase();
        if (rn.startsWith("ROLE_")) rn = rn.substring(5);
        if (this.mainRole != null && this.mainRole.name().equalsIgnoreCase(rn)) return true;
        if (this.roles != null) {
            for (Role r : this.roles) {
                if (r != null && r.getName() != null) {
                    String n = r.getName().trim().toUpperCase();
                    if (n.startsWith("ROLE_")) n = n.substring(5);
                    if (n.equalsIgnoreCase(rn)) return true;
                }
            }
        }
        return false;
    }
}






