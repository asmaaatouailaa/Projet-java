package com.asmaa.services;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    // Création d'un événement (ADMIN ou ORGANIZER)
    public Event createEvent(Event event, User currentUser) {
        if (currentUser == null || currentUser.getRole() == null) {
            throw new RuntimeException("Utilisateur non authentifié");
        }
        switch (currentUser.getRole()) {
            case ADMIN, ORGANIZER -> {
            }
            default -> throw new RuntimeException("Seuls ADMIN ou ORGANIZER peuvent créer un événement");
        }

        validateEventDates(event.getDateDebut(), event.getDateFin());

        event.setOrganisateur(currentUser);
        event.setStatut(EventStatus.BROUILLON);
        event.setPlacesRestantes(event.getCapaciteMax());
        event.setDateCreation(LocalDateTime.now());
        event.setDateModification(LocalDateTime.now());

        return eventRepository.save(event);
    }

    // Modification d'un événement (créateur ou ADMIN)
    public Event updateEvent(Long eventId, Event updated, User currentUser) {
        Event existing = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement introuvable"));

        if (existing.getStatut() == EventStatus.TERMINE) {
            throw new RuntimeException("Un événement terminé ne peut plus être modifié");
        }

        ensureOwnerOrAdmin(existing, currentUser);

        validateEventDates(updated.getDateDebut(), updated.getDateFin());

        existing.setTitre(updated.getTitre());
        existing.setDescription(updated.getDescription());
        existing.setCategorie(updated.getCategorie());
        existing.setDateDebut(updated.getDateDebut());
        existing.setDateFin(updated.getDateFin());
        existing.setLieu(updated.getLieu());
        existing.setVille(updated.getVille());
        existing.setPrixUnitaire(updated.getPrixUnitaire());
        existing.setImageUrl(updated.getImageUrl());

        // Mise à jour de la capacité en tenant compte des places déjà confirmées
        int reservedPlaces = reservationRepository.countReservedPlacesByEvent(existing);
        if (updated.getCapaciteMax() < reservedPlaces) {
            throw new RuntimeException("La nouvelle capacité est inférieure aux places déjà réservées");
        }
        existing.setCapaciteMax(updated.getCapaciteMax());
        existing.setPlacesRestantes(updated.getCapaciteMax() - reservedPlaces);

        existing.setDateModification(LocalDateTime.now());

        return eventRepository.save(existing);
    }

    // Publication d'un événement (BROUILLON -> PUBLIE)
    public Event publishEvent(Long eventId, User currentUser) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement introuvable"));

        ensureOwnerOrAdmin(event, currentUser);

        if (event.getStatut() != EventStatus.BROUILLON) {
            throw new RuntimeException("Seuls les événements en brouillon peuvent être publiés");
        }

        if (!isEventComplete(event)) {
            throw new RuntimeException("L'événement n'est pas complet, impossible de le publier");
        }

        event.setStatut(EventStatus.PUBLIE);
        event.setDateModification(LocalDateTime.now());
        return eventRepository.save(event);
    }

    // Annulation d'un événement
    public Event cancelEvent(Long eventId, User currentUser) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement introuvable"));

        ensureOwnerOrAdmin(event, currentUser);

        event.setStatut(EventStatus.ANNULE);
        event.setDateModification(LocalDateTime.now());

        // Les règles de remboursement exactes peuvent être gérées dans ReservationService
        return eventRepository.save(event);
    }

    // Suppression d'un événement (seulement si aucune réservation)
    public void deleteEvent(Long eventId, User currentUser) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement introuvable"));

        ensureOwnerOrAdmin(event, currentUser);

        int reservationsCount = reservationRepository.findByEvenementAndStatut(event, ReservationStatus.EN_ATTENTE).size()
                + reservationRepository.findByEvenementAndStatut(event, ReservationStatus.CONFIRMEE).size();
        if (reservationsCount > 0) {
            throw new RuntimeException("Impossible de supprimer un événement avec des réservations");
        }

        eventRepository.delete(event);
    }

    // Recherche d'événements avec filtres multiples
    public List<Event> searchEvents(EventCategory category,
                                    LocalDateTime start,
                                    LocalDateTime end,
                                    String lieuVille,
                                    Double minPrice,
                                    Double maxPrice,
                                    String keyword) {

        List<Event> events = eventRepository.findAll();

        return events.stream()
                .filter(e -> category == null || e.getCategorie() == category)
                .filter(e -> start == null || (e.getDateDebut() != null && !e.getDateDebut().isBefore(start)))
                .filter(e -> end == null || (e.getDateFin() != null && !e.getDateFin().isAfter(end)))
                .filter(e -> lieuVille == null || lieuVille.isBlank()
                        || containsIgnoreCase(e.getLieu(), lieuVille)
                        || containsIgnoreCase(e.getVille(), lieuVille))
                .filter(e -> minPrice == null || (e.getPrixUnitaire() != null && e.getPrixUnitaire() >= minPrice))
                .filter(e -> maxPrice == null || (e.getPrixUnitaire() != null && e.getPrixUnitaire() <= maxPrice))
                .filter(e -> keyword == null || keyword.isBlank()
                        || containsIgnoreCase(e.getTitre(), keyword)
                        || containsIgnoreCase(e.getDescription(), keyword))
                .collect(Collectors.toList());
    }

    // Evénements disponibles (publiés et non terminés)
    public List<Event> getAvailableEvents() {
        return eventRepository.findByStatutAndDateFinAfter(EventStatus.PUBLIE, LocalDateTime.now());
    }

    // Calcul des places disponibles pour un événement
    public int calculatePlacesDisponibles(Event event) {
        int reserved = reservationRepository.countReservedPlacesByEvent(event);
        return event.getCapaciteMax() - reserved;
    }

    // Evénements populaires (les plus réservés)
    public List<Event> getPopularEvents(int limit) {
        return eventRepository.findAll().stream()
                .sorted(Comparator.comparingInt((Event e) -> reservationRepository.countReservedPlacesByEvent(e))
                        .reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Vérification automatique des événements terminés
    public void markFinishedEvents() {
        LocalDateTime now = LocalDateTime.now();
        List<Event> events = eventRepository.findAll();
        events.stream()
                .filter(e -> e.getStatut() != EventStatus.TERMINE)
                .filter(e -> e.getDateFin() != null && e.getDateFin().isBefore(now))
                .forEach(e -> {
                    e.setStatut(EventStatus.TERMINE);
                    e.setDateModification(now);
                    eventRepository.save(e);
                });
    }

    private void validateEventDates(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new RuntimeException("Les dates de début et de fin sont obligatoires");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new RuntimeException("La date de début doit être dans le futur");
        }
        if (!end.isAfter(start)) {
            throw new RuntimeException("La date de fin doit être après la date de début");
        }
    }

    private void ensureOwnerOrAdmin(Event event, User currentUser) {
        if (currentUser == null || currentUser.getRole() == null) {
            throw new RuntimeException("Utilisateur non authentifié");
        }
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");
        boolean isOwner = Objects.equals(event.getOrganisateur().getId(), currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new RuntimeException("Vous n'avez pas les droits pour modifier cet événement");
        }
    }

    private boolean isEventComplete(Event event) {
        return event.getTitre() != null
                && event.getCategorie() != null
                && event.getDateDebut() != null
                && event.getDateFin() != null
                && event.getLieu() != null
                && event.getVille() != null
                && event.getCapaciteMax() != null
                && event.getPrixUnitaire() != null;
    }

    private boolean containsIgnoreCase(String value, String search) {
        return value != null && value.toLowerCase().contains(search.toLowerCase());
    }

    // Méthodes pour les vues
    public Event getEventById(long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Événement introuvable"));
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getEventsByOrganizer(Long organizerId) {
        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organisateur introuvable"));
        return eventRepository.findByOrganisateur(organizer);
    }

    public int getAvailablePlaces(Long eventId) {
        Event event = getEventById(eventId);
        return calculatePlacesDisponibles(event);
    }

    public java.util.Map<String, Object> getOrganizerStatistics(Long organizerId) {
        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organisateur introuvable"));
        List<Event> events = eventRepository.findByOrganisateur(organizer);

        long totalEvents = events.size();
        long totalReservations = 0;
        double totalRevenue = 0.0;

        for (Event event : events) {
            List<com.asmaa.entities.Reservation> reservations = reservationRepository.findByEvenementAndStatut(
                    event, com.asmaa.entities.enums.ReservationStatus.CONFIRMEE);
            totalReservations += reservations.size();
            totalRevenue += reservations.stream()
                    .mapToDouble(r -> r.getMontantTotal() != null ? r.getMontantTotal() : 0.0)
                    .sum();
        }

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalEvents", totalEvents);
        stats.put("totalReservations", totalReservations);
        stats.put("totalRevenue", totalRevenue);
        return stats;
    }
}
