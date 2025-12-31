package com.asmaa.repositories;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    // Trouver les événements par catégorie
    List<Event> findByCategorie(EventCategory categorie);

    // Evénements publiés entre deux dates
    List<Event> findByStatutAndDateDebutBetween(EventStatus statut,
                                                LocalDateTime start,
                                                LocalDateTime end);

    // Evénements d'un organisateur avec un statut donné
    List<Event> findByOrganisateurAndStatut(User organisateur, EventStatus statut);

    // Evénements disponibles (publiés et non terminés)
    List<Event> findByStatutAndDateFinAfter(EventStatus statut, LocalDateTime date);

    // Rechercher par titre contenant un mot-clé
    List<Event> findByTitreContainingIgnoreCase(String keyword);

    // Par lieu ou ville
    List<Event> findByLieuContainingIgnoreCaseOrVilleContainingIgnoreCase(String lieu, String ville);

    // Par statut
    List<Event> findByStatut(EventStatus statut);

    // Par plage de prix
    List<Event> findByPrixUnitaireBetween(Double min, Double max);

    // Événements d'un organisateur (tous statuts)
    List<Event> findByOrganisateur(User organisateur);
}