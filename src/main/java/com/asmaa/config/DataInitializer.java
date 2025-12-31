package com.asmaa.config;

import com.asmaa.entities.Event;
import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.repositories.UserRepository;
import com.asmaa.services.EventService;
import com.asmaa.services.ReservationService;
import com.asmaa.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final UserService userService;
    private final EventService eventService;
    private final ReservationService reservationService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Données déjà initialisées, skip...");
                return;
            }

            log.info("Initialisation des données de test...");

            // 1. Créer les utilisateurs (5 minimum)
            User admin = createUser("Admin", "System", "admin@event.ma", "admin123", UserRole.ADMIN, "0612345678");
            User organizer1 = createUser("Organizer", "One", "organizer1@event.ma", "org123", UserRole.ORGANIZER, "0623456789");
            User organizer2 = createUser("Organizer", "Two", "organizer2@event.ma", "org123", UserRole.ORGANIZER, "0634567890");
            User client1 = createUser("Client", "One", "client1@event.ma", "client123", UserRole.CLIENT, "0645678901");
            User client2 = createUser("Client", "Two", "client2@event.ma", "client123", UserRole.CLIENT, "0656789012");

            log.info("✅ {} utilisateurs créés", userRepository.count());

            // 2. Créer les événements (15 minimum) avec images marocaines authentiques
            List<Event> events = Arrays.asList(
                    // 3 CONCERT - Images de festivals et concerts marocains
                    createEvent("Festival Mawazine", "Le plus grand festival de musique au Maroc avec des artistes internationaux", 
                            EventCategory.CONCERT, organizer1, "Rabat", "Complexe OLM Souissi", 
                            LocalDateTime.now().plusDays(10), LocalDateTime.now().plusDays(10).plusHours(3),
                            500, 150.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=800&h=400&fit=crop"),
                    
                    createEvent("Festival Gnaoua", "Festival de musique Gnaoua et musiques du monde à Essaouira", 
                            EventCategory.CONCERT, organizer2, "Essaouira", "Place Moulay Hassan", 
                            LocalDateTime.now().plusDays(15), LocalDateTime.now().plusDays(15).plusHours(4),
                            1000, 200.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=800&h=400&fit=crop"),
                    
                    createEvent("Concert de Musique Andalouse", "Concert de musique classique andalouse marocaine", 
                            EventCategory.CONCERT, organizer1, "Fès", "Palais des Congrès", 
                            LocalDateTime.now().plusDays(20), LocalDateTime.now().plusDays(20).plusHours(2),
                            300, 250.0, EventStatus.BROUILLON, "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=800&h=400&fit=crop"),

                    // 3 THEATRE - Images de théâtre et culture marocaine
                    createEvent("Théâtre National Mohammed V", "Spectacle de théâtre traditionnel marocain", 
                            EventCategory.THEATRE, organizer2, "Rabat", "Théâtre National Mohammed V", 
                            LocalDateTime.now().plusDays(12), LocalDateTime.now().plusDays(12).plusHours(2),
                            200, 100.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1503095396549-807759245b35?w=800&h=400&fit=crop"),
                    
                    createEvent("Festival de Théâtre de Casablanca", "Festival international de théâtre", 
                            EventCategory.THEATRE, organizer1, "Casablanca", "Théâtre Mohammed VI", 
                            LocalDateTime.now().plusDays(18), LocalDateTime.now().plusDays(18).plusHours(2),
                            250, 120.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1514306191717-452ec28c7814?w=800&h=400&fit=crop"),
                    
                    createEvent("Spectacle de Danse Traditionnelle", "Danse folklorique marocaine", 
                            EventCategory.THEATRE, organizer2, "Marrakech", "Palais des Congrès", 
                            LocalDateTime.now().minusDays(5), LocalDateTime.now().minusDays(5).plusHours(2),
                            150, 80.0, EventStatus.TERMINE, "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800&h=400&fit=crop"),

                    // 3 CONFERENCE - Images de conférences et business au Maroc
                    createEvent("Tech Summit Maroc", "Sommet technologique et innovation au Maroc", 
                            EventCategory.CONFERENCE, organizer1, "Casablanca", "Casablanca Technopark", 
                            LocalDateTime.now().plusDays(8), LocalDateTime.now().plusDays(8).plusHours(4),
                            400, 50.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800&h=400&fit=crop"),
                    
                    createEvent("Forum Economique Maroc", "Stratégies d'entreprise et développement économique", 
                            EventCategory.CONFERENCE, organizer2, "Marrakech", "Palais des Congrès", 
                            LocalDateTime.now().plusDays(14), LocalDateTime.now().plusDays(14).plusHours(5),
                            300, 300.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1543269664-7eef42226a21?w=800&h=400&fit=crop"),
                    
                    createEvent("Conférence Santé et Bien-être", "Santé publique et bien-être au Maroc", 
                            EventCategory.CONFERENCE, organizer1, "Rabat", "Centre de conférences", 
                            LocalDateTime.now().plusDays(25), LocalDateTime.now().plusDays(25).plusHours(3),
                            200, 75.0, EventStatus.ANNULE, "https://images.unsplash.com/photo-1551601651-2a8555f1a136?w=800&h=400&fit=crop"),

                    // 3 SPORT - Images de stades et événements sportifs marocains
                    createEvent("Match Wydad vs Raja", "Derby de Casablanca - Championnat Botola", 
                            EventCategory.SPORT, organizer2, "Casablanca", "Stade Mohammed V", 
                            LocalDateTime.now().plusDays(7), LocalDateTime.now().plusDays(7).plusHours(2),
                            5000, 100.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=800&h=400&fit=crop"),
                    
                    createEvent("Tournoi de Tennis Hassan II", "Compétition internationale de tennis", 
                            EventCategory.SPORT, organizer1, "Marrakech", "Royal Tennis Club", 
                            LocalDateTime.now().plusDays(22), LocalDateTime.now().plusDays(22).plusHours(6),
                            500, 350.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1534158914592-062992fbe900?w=800&h=400&fit=crop"),
                    
                    createEvent("Marathon International de Marrakech", "Course à pied 42km dans les rues de Marrakech", 
                            EventCategory.SPORT, organizer2, "Marrakech", "Place Jemaa el-Fnaa", 
                            LocalDateTime.now().plusDays(30), LocalDateTime.now().plusDays(30).plusHours(4),
                            2000, 150.0, EventStatus.BROUILLON, "https://images.unsplash.com/photo-1571008887538-b36bb32f4571?w=800&h=400&fit=crop"),

                    // 3 AUTRE - Images d'événements culturels marocains
                    createEvent("Exposition d'Art Contemporain", "Artistes marocains contemporains", 
                            EventCategory.AUTRE, organizer1, "Casablanca", "Villa des Arts", 
                            LocalDateTime.now().plusDays(5), LocalDateTime.now().plusDays(10),
                            100, 60.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1541961017774-22349e4a1262?w=800&h=400&fit=crop"),
                    
                    createEvent("Festival des Saveurs du Maroc", "Découverte de la gastronomie marocaine", 
                            EventCategory.AUTRE, organizer2, "Fès", "Place R'cif", 
                            LocalDateTime.now().plusDays(16), LocalDateTime.now().plusDays(16).plusHours(6),
                            600, 180.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800&h=400&fit=crop"),
                    
                    createEvent("Salon International du Livre", "Rencontres littéraires et auteurs marocains", 
                            EventCategory.AUTRE, organizer1, "Casablanca", "Palais des Expositions", 
                            LocalDateTime.now().plusDays(28), LocalDateTime.now().plusDays(30),
                            800, 90.0, EventStatus.PUBLIE, "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=800&h=400&fit=crop")
            );

            events.forEach(event -> {
                try {
                    eventRepository.save(event);
                } catch (Exception e) {
                    log.error("Erreur lors de la création de l'événement: {}", event.getTitre(), e);
                }
            });

            log.info("✅ {} événements créés", eventRepository.count());

            // 3. Créer les réservations (20 minimum)
            List<Event> publishedEvents = eventRepository.findByStatut(EventStatus.PUBLIE);
            
            if (!publishedEvents.isEmpty()) {
                createReservations(publishedEvents, Arrays.asList(client1, client2), organizer1, organizer2);
            }

            log.info("✅ {} réservations créées", reservationRepository.count());
            log.info("🎉 Initialisation des données terminée !");
        };
    }

    private User createUser(String nom, String prenom, String email, String password, 
                            UserRole role, String telephone) {
        try {
            return userService.registerUser(nom, prenom, email, password, role, telephone);
        } catch (Exception e) {
            log.error("Erreur lors de la création de l'utilisateur: {}", email, e);
            // Si l'utilisateur existe déjà, le récupérer
            return userRepository.findByEmail(email).orElse(null);
        }
    }

    private Event createEvent(String titre, String description, EventCategory categorie, 
                             User organisateur, String ville, String lieu,
                             LocalDateTime dateDebut, LocalDateTime dateFin,
                             Integer capaciteMax, Double prixUnitaire, EventStatus statut, String imageUrl) {
        Event event = new Event();
        event.setTitre(titre);
        event.setDescription(description);
        event.setCategorie(categorie);
        event.setOrganisateur(organisateur);
        event.setVille(ville);
        event.setLieu(lieu);
        event.setDateDebut(dateDebut);
        event.setDateFin(dateFin);
        event.setCapaciteMax(capaciteMax);
        event.setPlacesRestantes(capaciteMax); // Initialiser avec la capacité maximale
        event.setPrixUnitaire(prixUnitaire);
        event.setStatut(statut);
        event.setImageUrl(imageUrl);
        event.setDateCreation(LocalDateTime.now());
        event.setDateModification(LocalDateTime.now());
        return event;
    }

    private void createReservations(List<Event> events, List<User> clients, User organizer1, User organizer2) {
        int reservationCount = 0;
        int[] placesCounts = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 2, 3, 4, 5, 1, 2, 3, 4, 5, 6};
        ReservationStatus[] statuses = {
                ReservationStatus.CONFIRMEE, ReservationStatus.CONFIRMEE, ReservationStatus.EN_ATTENTE,
                ReservationStatus.CONFIRMEE, ReservationStatus.ANNULEE, ReservationStatus.CONFIRMEE,
                ReservationStatus.EN_ATTENTE, ReservationStatus.CONFIRMEE, ReservationStatus.CONFIRMEE,
                ReservationStatus.EN_ATTENTE, ReservationStatus.CONFIRMEE, ReservationStatus.CONFIRMEE,
                ReservationStatus.ANNULEE, ReservationStatus.EN_ATTENTE, ReservationStatus.CONFIRMEE,
                ReservationStatus.CONFIRMEE, ReservationStatus.EN_ATTENTE, ReservationStatus.CONFIRMEE,
                ReservationStatus.CONFIRMEE, ReservationStatus.CONFIRMEE, ReservationStatus.EN_ATTENTE
        };

        for (int i = 0; i < 20 && reservationCount < 20; i++) {
            Event event = events.get(i % events.size());
            User client = clients.get(i % clients.size());
            int places = placesCounts[i % placesCounts.length];
            ReservationStatus status = statuses[i % statuses.length];

            try {
                // Vérifier la disponibilité
                int placesDispo = eventService.getAvailablePlaces(event.getId());
                if (placesDispo >= places) {
                    Reservation reservation = reservationService.createReservation(
                            client, event.getId(), places, "Réservation de test #" + (i + 1)
                    );
                    
                    // Si le statut n'est pas EN_ATTENTE, le mettre à jour
                    if (status != ReservationStatus.EN_ATTENTE) {
                        reservation.setStatut(status);
                        if (status == ReservationStatus.CONFIRMEE) {
                            reservationService.confirmReservation(reservation.getId(), event.getOrganisateur());
                        } else if (status == ReservationStatus.ANNULEE) {
                            reservationService.cancelReservation(reservation.getId(), client);
                        }
                        reservationRepository.save(reservation);
                    }
                    
                    reservationCount++;
                }
            } catch (Exception e) {
                log.warn("Impossible de créer la réservation {} pour l'événement {}: {}", 
                        i + 1, event.getTitre(), e.getMessage());
            }
        }
    }
}
