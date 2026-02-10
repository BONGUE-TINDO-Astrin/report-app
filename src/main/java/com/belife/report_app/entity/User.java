package com.belife.report_app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@NoArgsConstructor @AllArgsConstructor @Getter @Setter
@Table(name = "app_users") // "user" est un mot réservé dans certaines BD (Postgres), on préfére "app_users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password; // On le stockera chiffré plus tard

    private String email;

    // FetchType.EAGER : Quand je charge un User, charge aussi ses rôles immédiatement.
    // Important pour JavaFX pour éviter les erreurs "Session Closed" lors de l'affichage.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles", // Nom de la table de jointure
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    // Méthode utilitaire pour ajouter un rôle facilement
    public void addRole(Role role) {
        this.roles.add(role);
    }

}