package com.asmaa.entities;

import com.asmaa.entities.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "utilisateur_id")
    private User utilisateur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evenement_id")
    private Event evenement;

    @Column(nullable = false)
    @Min(value = 1, message = "Le nombre de places doit être supérieur à 0")
    @Max(value = 10, message = "Une réservation ne peut pas dépasser 10 places")
    private Integer nombrePlaces;

    @Column(nullable = false)
    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant total doit être positif ou nul")
    private Double montantTotal;

    @Column(nullable = false)
    private LocalDateTime dateReservation = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus statut = ReservationStatus.EN_ATTENTE;

    @Column(unique = true, nullable = false, length = 16)
    private String codeReservation;

    @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères")
    private String commentaire;
}