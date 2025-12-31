package com.asmaa.views.organizer;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.services.EventService;
import com.asmaa.services.ReservationService;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;

@Route(value = "organizer/dashboard", layout = MainLayout.class)
@PageTitle("Tableau de bord Organisateur")
@RolesAllowed({"ORGANIZER", "ADMIN"})
public class OrganizerDashboardView extends VerticalLayout {

    private final EventService eventService;
    private final ReservationService reservationService;
    private final UserService userService;

    public OrganizerDashboardView(EventService eventService, ReservationService reservationService,
                                  UserService userService) {
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Tableau de bord Organisateur");
        title.getStyle().set("margin-top", "0");

        try {
            User currentUser = getCurrentUser();
            Map<String, Object> stats = eventService.getOrganizerStatistics(currentUser.getId());

            // Statistiques
            VerticalLayout statsLayout = createStatsCards(stats, currentUser);

            // Événements récents
            VerticalLayout recentEvents = createRecentEvents(currentUser);

            // Raccourcis
            HorizontalLayout shortcuts = createShortcuts();

            add(title, statsLayout, recentEvents, shortcuts);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement: " + e.getMessage(),
                    4000, Notification.Position.TOP_CENTER);
        }
    }

    private VerticalLayout createStatsCards(Map<String, Object> stats, User organizer) {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);

        HorizontalLayout cards = new HorizontalLayout();
        cards.setWidthFull();
        cards.setSpacing(true);

        // Card: Événements créés
        long totalEvents = ((Number) stats.getOrDefault("totalEvents", 0)).longValue();
        VerticalLayout eventsCard = createStatCard(
                "Événements créés",
                String.valueOf(totalEvents),
                VaadinIcon.CALENDAR,
                "var(--lumo-primary-color)"
        );

        // Card: Réservations totales
        long totalReservations = ((Number) stats.getOrDefault("totalReservations", 0)).longValue();
        VerticalLayout reservationsCard = createStatCard(
                "Réservations totales",
                String.valueOf(totalReservations),
                VaadinIcon.TICKET,
                "var(--lumo-success-color)"
        );

        // Card: Revenu total
        Double totalRevenue = (Double) stats.getOrDefault("totalRevenue", 0.0);
        VerticalLayout revenueCard = createStatCard(
                "Revenu total généré",
                String.format("%.2f DH", totalRevenue),
                VaadinIcon.MONEY,
                "var(--lumo-error-color)"
        );

        cards.add(eventsCard, reservationsCard, revenueCard);
        layout.add(cards);

        // Détail par statut
        try {
            List<Event> events = eventService.getEventsByOrganizer(organizer.getId());
            long brouillon = events.stream().filter(e -> e.getStatut() == EventStatus.BROUILLON).count();
            long publie = events.stream().filter(e -> e.getStatut() == EventStatus.PUBLIE).count();
            long annule = events.stream().filter(e -> e.getStatut() == EventStatus.ANNULE).count();
            long termine = events.stream().filter(e -> e.getStatut() == EventStatus.TERMINE).count();

            com.vaadin.flow.component.html.Span detail = new com.vaadin.flow.component.html.Span(
                    String.format("Brouillon: %d | Publié: %d | Annulé: %d | Terminé: %d",
                            brouillon, publie, annule, termine)
            );
            detail.getStyle().set("font-size", "var(--lumo-font-size-s)");
            layout.add(detail);
        } catch (Exception e) {
            // Ignore
        }

        return layout;
    }

    private VerticalLayout createStatCard(String title, String value, VaadinIcon icon, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("min-width", "200px");

        H3 titleH3 = new H3(title);
        titleH3.getStyle().set("margin", "0");

        com.vaadin.flow.component.html.Span valueSpan = new com.vaadin.flow.component.html.Span(value);
        valueSpan.getStyle()
                .set("font-size", "2em")
                .set("font-weight", "bold")
                .set("color", color);

        card.add(titleH3, valueSpan);
        return card;
    }

    private VerticalLayout createRecentEvents(User organizer) {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("margin-top", "var(--lumo-space-m)");

        H3 sectionTitle = new H3("Événements récents");
        sectionTitle.getStyle().set("margin-top", "0");

        try {
            List<Event> events = eventService.getEventsByOrganizer(organizer.getId());
            events = events.stream()
                    .sorted((e1, e2) -> e2.getDateCreation().compareTo(e1.getDateCreation()))
                    .limit(5)
                    .toList();

            if (events.isEmpty()) {
                com.vaadin.flow.component.html.Span info = new com.vaadin.flow.component.html.Span(
                        "Aucun événement créé"
                );
                section.add(sectionTitle, info);
            } else {
                events.forEach(event -> {
                    HorizontalLayout eventRow = new HorizontalLayout();
                    eventRow.setWidthFull();
                    eventRow.setAlignItems(Alignment.CENTER);

                    com.vaadin.flow.component.html.Span eventInfo = new com.vaadin.flow.component.html.Span(
                            event.getTitre() + " (" + event.getStatut().name() + ")"
                    );
                    eventRow.add(eventInfo);
                    eventRow.expand(eventInfo);

                    Button viewBtn = new Button("Voir", e -> UI.getCurrent().navigate("organizer/events"));
                    viewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
                    eventRow.add(viewBtn);

                    section.add(eventRow);
                });

                Button allEventsBtn = new Button("Voir tous mes événements",
                        e -> UI.getCurrent().navigate("organizer/events"));
                allEventsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
                section.add(allEventsBtn);
            }
        } catch (Exception e) {
            section.add(sectionTitle, new com.vaadin.flow.component.html.Span("Erreur lors du chargement"));
        }

        return section;
    }

    private HorizontalLayout createShortcuts() {
        HorizontalLayout shortcuts = new HorizontalLayout();
        shortcuts.setSpacing(true);
        shortcuts.setWidthFull();

        Button eventsBtn = new Button("Mes événements", VaadinIcon.CALENDAR.create(),
                e -> UI.getCurrent().navigate("organizer/events"));
        eventsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button newEventBtn = new Button("Créer un événement", VaadinIcon.PLUS.create(),
                e -> UI.getCurrent().navigate("organizer/event/new"));
        newEventBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        shortcuts.add(eventsBtn, newEventBtn);
        return shortcuts;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
