package com.asmaa.repositories;

import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.Event;
import com.asmaa.entities.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // Réservations d'un utilisateur
    List<Reservation> findByUtilisateur(User utilisateur);

    // Réservations d'un événement avec un statut donné
    List<Reservation> findByEvenementAndStatut(Event evenement, ReservationStatus statut);

    // Nombre total de places réservées (confirmées) pour un événement
    @Query("SELECT COALESCE(SUM(r.nombrePlaces), 0) FROM Reservation r WHERE r.evenement = :event AND r.statut = 'CONFIRMEE'")
    Integer countReservedPlacesByEvent(@Param("event") Event event);

    // Réservation par code
    Optional<Reservation> findByCodeReservation(String code);

    // Réservations entre deux dates
    List<Reservation> findByDateReservationBetween(LocalDateTime start, LocalDateTime end);

    // Réservations confirmées d'un utilisateur
    List<Reservation> findByUtilisateurAndStatut(User utilisateur, ReservationStatus statut);

    // Montant total des réservations confirmées par utilisateur
    @Query("SELECT COALESCE(SUM(r.montantTotal), 0) FROM Reservation r WHERE r.utilisateur = :user AND r.statut = 'CONFIRMEE'")
    Double sumMontantTotalByUtilisateur(@Param("user") User user);

    // Réservations d'un événement
    List<Reservation> findByEvenement(Event evenement);
}