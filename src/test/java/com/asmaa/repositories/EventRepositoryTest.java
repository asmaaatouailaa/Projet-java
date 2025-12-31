package com.asmaa.repositories;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class EventRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EventRepository eventRepository;

    private User organizer;
    private Event event;

    @BeforeEach
    void setUp() {
        organizer = new User();
        organizer.setEmail("organizer@test.com");
        organizer.setNom("Organizer");
        organizer.setPrenom("Test");
        organizer.setPassword("password");
        organizer.setRole(UserRole.ORGANIZER);
        organizer.setActif(true);
        organizer = entityManager.persistAndFlush(organizer);

        event = new Event();
        event.setTitre("Test Event");
        event.setCategorie(EventCategory.CONCERT);
        event.setDateDebut(LocalDateTime.now().plusDays(1));
        event.setDateFin(LocalDateTime.now().plusDays(2));
        event.setLieu("Test Location");
        event.setVille("Test City");
        event.setCapaciteMax(100);
        event.setPrixUnitaire(50.0);
        event.setStatut(EventStatus.PUBLIE);
        event.setPlacesRestantes(100); // Requis - colonne NOT NULL
        event.setDateCreation(LocalDateTime.now());
        event.setDateModification(LocalDateTime.now());
        event.setOrganisateur(organizer);
        event = entityManager.persistAndFlush(event);
    }

    @Test
    void testFindByStatut() {
        // When
        List<Event> events = eventRepository.findByStatut(EventStatus.PUBLIE);

        // Then
        assertNotNull(events);
        assertTrue(events.size() > 0);
        assertEquals(EventStatus.PUBLIE, events.get(0).getStatut());
    }

    @Test
    void testFindByOrganisateur() {
        // When
        List<Event> events = eventRepository.findByOrganisateur(organizer);

        // Then
        assertNotNull(events);
        assertTrue(events.size() > 0);
        assertEquals(organizer.getId(), events.get(0).getOrganisateur().getId());
    }

    @Test
    void testFindByCategorie() {
        // When
        List<Event> events = eventRepository.findByCategorie(EventCategory.CONCERT);

        // Then
        assertNotNull(events);
        assertTrue(events.size() > 0);
        assertEquals(EventCategory.CONCERT, events.get(0).getCategorie());
    }
}

