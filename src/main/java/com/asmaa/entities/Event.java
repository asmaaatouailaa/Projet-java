package com.asmaa.entities;

import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "events")  // Ajoutez ceci pour éviter les conflits avec les mots réservés SQL
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 5, max = 100, message = "Le titre doit contenir entre 5 et 100 caractères")
    private String titre;

    @Column(length = 1000)
    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventCategory categorie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus statut = EventStatus.BROUILLON;

    @Column(nullable = false)
    @Future(message = "La date de début doit être dans le futur")
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    @Column(nullable = false, length = 255)
    @NotBlank(message = "Le lieu est obligatoire")
    private String lieu;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "La ville est obligatoire")
    private String ville;

    @Column(nullable = false)
    @Min(value = 1, message = "La capacité maximale doit être supérieure à 0")
    private Integer capaciteMax;

    @Column(nullable = false)
    @Min(value = 0, message = "Les places restantes ne peuvent pas être négatives")
    private Integer placesRestantes;

    @Column(nullable = false)
    @DecimalMin(value = "0.0", inclusive = true, message = "Le prix unitaire doit être positif ou nul")
    private Double prixUnitaire;

    private String imageUrl;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organisateur_id")
    private User organisateur;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime dateModification = LocalDateTime.now();

    @OneToMany(mappedBy = "evenement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations;
}