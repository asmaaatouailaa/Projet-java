package com.asmaa.entities;

import com.asmaa.entities.enums.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @Column(unique = true, nullable = false, length = 150)
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @Column(nullable = false, length = 255)
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(nullable = false)
    private LocalDateTime dateInscription = LocalDateTime.now();

    @Column(nullable = false)
    private Boolean actif = true;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères")
    private String telephone;

    // Relations
    @OneToMany(mappedBy = "organisateur", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Event> evenementsOrganises;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Reservation> reservations;
}