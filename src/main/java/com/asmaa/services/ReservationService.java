package com.asmaa.services;

import com.asmaa.entities.Event;
import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final EventRepository eventRepository;

    // Création d'une réservation
    public Reservation createReservation(User utilisateur, Long eventId, int nombrePlaces, String commentaire) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement introuvable"));

        if (event.getStatut() != EventStatus.PUBLIE) {
            throw new RuntimeException("Seuls les événements publiés peuvent être réservés");
        }
        if (event.getDateFin() != null && event.getDateFin().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("L'événement est déjà terminé");
        }

        if (nombrePlaces < 1 || nombrePlaces > 10) {
            throw new RuntimeException("Une réservation doit être comprise entre 1 et 10 places");
        }

        int reserved = reservationRepository.countReservedPlacesByEvent(event);
        if (reserved + nombrePlaces > event.getCapaciteMax()) {
            throw new RuntimeException("Capacité maximale atteinte pour cet événement");
        }

        Reservation reservation = new Reservation();
        reservation.setUtilisateur(utilisateur);
        reservation.setEvenement(event);
        reservation.setNombrePlaces(nombrePlaces);
        reservation.setMontantTotal(nombrePlaces * event.getPrixUnitaire());
        reservation.setDateReservation(LocalDateTime.now());
        reservation.setStatut(ReservationStatus.EN_ATTENTE);
        reservation.setCodeReservation(generateReservationCode());
        reservation.setCommentaire(commentaire);

        return reservationRepository.save(reservation);
    }

    // Confirmation d'une réservation
    public Reservation confirmReservation(Long reservationId) {
        return confirmReservation(reservationId, null);
    }

    public Reservation confirmReservation(Long reservationId, User currentUser) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable"));

        if (reservation.getStatut() != ReservationStatus.EN_ATTENTE) {
            throw new RuntimeException("Seules les réservations en attente peuvent être confirmées");
        }

        Event event = reservation.getEvenement();
        int reserved = reservationRepository.countReservedPlacesByEvent(event);
        if (reserved + reservation.getNombrePlaces() > event.getCapaciteMax()) {
            throw new RuntimeException("Capacité maximale atteinte pour cet événement");
        }

        reservation.setStatut(ReservationStatus.CONFIRMEE);
        return reservationRepository.save(reservation);
    }

    // Annulation d'une réservation (règle des 48h)
    public Reservation cancelReservation(Long reservationId, User currentUser) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable"));

        if (!reservation.getUtilisateur().getId().equals(currentUser.getId())
                && currentUser.getRole() != null
                && currentUser.getRole().name().equals("CLIENT")) {
            throw new RuntimeException("Vous ne pouvez annuler que vos propres réservations");
        }

        Event event = reservation.getEvenement();
        if (!canBeCancelled(event)) {
            throw new RuntimeException("Les réservations ne peuvent être annulées que jusqu'à 48h avant l'événement");
        }

        reservation.setStatut(ReservationStatus.ANNULEE);
        return reservationRepository.save(reservation);
    }

    public List<Reservation> getReservationsForUser(User utilisateur) {
        return reservationRepository.findByUtilisateur(utilisateur);
    }

    public Reservation findByCode(String code) {
        return reservationRepository.findByCodeReservation(code)
                .orElseThrow(() -> new RuntimeException("Réservation introuvable pour le code fourni"));
    }

    // Exemple simple de récapitulatif sous forme de chaîne
    public String buildRecap(Reservation reservation) {
        return "Réservation " + reservation.getCodeReservation() +
                " - Événement: " + reservation.getEvenement().getTitre() +
                " - Places: " + reservation.getNombrePlaces() +
                " - Montant: " + reservation.getMontantTotal() + " DH";
    }

    private boolean canBeCancelled(Event event) {
        if (event.getDateDebut() == null) return false;
        Duration d = Duration.between(LocalDateTime.now(), event.getDateDebut());
        return d.toHours() >= 48;
    }

    private String generateReservationCode() {
        // Format simple EVT-XXXXX où X sont des chiffres
        String random = String.valueOf(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        if (random.length() > 5) {
            random = random.substring(0, 5);
        }
        return "EVT-" + String.format("%05d", Integer.parseInt(random));
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
}
