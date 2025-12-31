package com.asmaa.services;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventService eventService;

    private User organizer;
    private Event event;

    @BeforeEach
    void setUp() {
        organizer = new User();
        organizer.setId(1L);
        organizer.setEmail("organizer@test.com");
        organizer.setRole(UserRole.ORGANIZER);
        organizer.setActif(true);

        event = new Event();
        event.setId(1L);
        event.setTitre("Test Event");
        event.setCategorie(EventCategory.CONCERT);
        event.setDateDebut(LocalDateTime.now().plusDays(1));
        event.setDateFin(LocalDateTime.now().plusDays(2));
        event.setLieu("Test Location");
        event.setVille("Test City");
        event.setCapaciteMax(100);
        event.setPrixUnitaire(50.0);
        event.setStatut(EventStatus.BROUILLON);
        event.setOrganisateur(organizer);
    }

    @Test
    void testCreateEvent_Success() {
        // Given
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        // When
        Event created = eventService.createEvent(event, organizer);

        // Then
        assertNotNull(created);
        assertEquals(EventStatus.BROUILLON, created.getStatut());
        assertEquals(organizer, created.getOrganisateur());
        verify(eventRepository, times(1)).save(any(Event.class));
    }

    @Test
    void testCreateEvent_UnauthorizedUser() {
        // Given
        User client = new User();
        client.setRole(UserRole.CLIENT);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            eventService.createEvent(event, client);
        });
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testPublishEvent_Success() {
        // Given
        event.setStatut(EventStatus.BROUILLON);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        // When
        eventService.publishEvent(1L, organizer);

        // Then
        assertEquals(EventStatus.PUBLIE, event.getStatut());
        verify(eventRepository, times(1)).save(event);
    }

    @Test
    void testGetEventById_Success() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // When
        Event found = eventService.getEventById(1L);

        // Then
        assertNotNull(found);
        assertEquals(1L, found.getId());
        assertEquals("Test Event", found.getTitre());
    }

    @Test
    void testGetEventById_NotFound() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            eventService.getEventById(1L);
        });
    }
}

