package com.asmaa.services;

import com.asmaa.entities.Event;
import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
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
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private ReservationService reservationService;

    private User user;
    private Event event;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("client@test.com");
        user.setRole(UserRole.CLIENT);

        event = new Event();
        event.setId(1L);
        event.setTitre("Test Event");
        event.setStatut(EventStatus.PUBLIE);
        event.setDateDebut(LocalDateTime.now().plusDays(1));
        event.setDateFin(LocalDateTime.now().plusDays(2));
        event.setCapaciteMax(100);
        event.setPrixUnitaire(50.0);

        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUtilisateur(user);
        reservation.setEvenement(event);
        reservation.setNombrePlaces(2);
        reservation.setMontantTotal(100.0);
        reservation.setStatut(ReservationStatus.EN_ATTENTE);
    }

    @Test
    void testCreateReservation_Success() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(reservationRepository.countReservedPlacesByEvent(event)).thenReturn(0);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        Reservation created = reservationService.createReservation(user, 1L, 2, "Test comment");

        // Then
        assertNotNull(created);
        assertEquals(2, created.getNombrePlaces());
        assertEquals(100.0, created.getMontantTotal());
        assertEquals(ReservationStatus.EN_ATTENTE, created.getStatut());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_EventNotFound() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(user, 1L, 2, "Test comment");
        });
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_EventNotPublished() {
        // Given
        event.setStatut(EventStatus.BROUILLON);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(user, 1L, 2, "Test comment");
        });
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testCreateReservation_CapacityExceeded() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(reservationRepository.countReservedPlacesByEvent(event)).thenReturn(99);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(user, 1L, 2, "Test comment");
        });
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testConfirmReservation_Success() {
        // Given
        reservation.setStatut(ReservationStatus.EN_ATTENTE);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.countReservedPlacesByEvent(event)).thenReturn(0);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        // When
        Reservation confirmed = reservationService.confirmReservation(1L);

        // Then
        assertEquals(ReservationStatus.CONFIRMEE, confirmed.getStatut());
        verify(reservationRepository, times(1)).save(reservation);
    }
}

