package com.asmaa.views.client;

import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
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

@Route(value = "dashboard", layout = MainLayout.class)
@PageTitle("Tableau de bord")
@RolesAllowed({"CLIENT", "ORGANIZER", "ADMIN"})
public class DashboardView extends VerticalLayout {

    private final ReservationService reservationService;
    private final UserService userService;

    public DashboardView(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Tableau de bord");
        title.getStyle().set("margin-top", "0");

        try {
            User currentUser = getCurrentUser();
            Map<String, Object> stats = userService.getUserStatistics(currentUser.getId());

            // Statistiques
            VerticalLayout statsLayout = createStatsCards(stats);

            // Raccourcis
            HorizontalLayout shortcuts = createShortcuts();

            // Notifications / Réservations à venir
            VerticalLayout upcomingSection = createUpcomingReservations(currentUser);

            add(title, statsLayout, shortcuts, upcomingSection);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement du tableau de bord: " + e.getMessage(),
                    4000, Notification.Position.TOP_CENTER);
        }
    }

    private VerticalLayout createStatsCards(Map<String, Object> stats) {
        VerticalLayout layout = new VerticalLayout();
        layout.setSpacing(true);

        HorizontalLayout cards = new HorizontalLayout();
        cards.setWidthFull();
        cards.setSpacing(true);

        // Card: Nombre de réservations
        VerticalLayout reservationsCard = createStatCard(
                "Mes réservations",
                String.valueOf(stats.getOrDefault("totalReservations", 0)),
                VaadinIcon.TICKET,
                "var(--lumo-primary-color)"
        );

        // Card: Événements à venir
        VerticalLayout upcomingCard = createStatCard(
                "Événements à venir",
                String.valueOf(stats.getOrDefault("upcomingEvents", 0)),
                VaadinIcon.CALENDAR,
                "var(--lumo-success-color)"
        );

        // Card: Montant total dépensé
        Double totalSpent = (Double) stats.getOrDefault("totalSpent", 0.0);
        VerticalLayout spentCard = createStatCard(
                "Montant total dépensé",
                String.format("%.2f DH", totalSpent),
                VaadinIcon.MONEY,
                "var(--lumo-error-color)"
        );

        cards.add(reservationsCard, upcomingCard, spentCard);
        layout.add(cards);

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

    private HorizontalLayout createShortcuts() {
        HorizontalLayout shortcuts = new HorizontalLayout();
        shortcuts.setSpacing(true);
        shortcuts.setWidthFull();

        Button eventsBtn = new Button("Voir les événements", VaadinIcon.EYE.create(),
                e -> UI.getCurrent().navigate("events"));
        eventsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button reservationsBtn = new Button("Mes réservations", VaadinIcon.TICKET.create(),
                e -> UI.getCurrent().navigate("my-reservations"));
        reservationsBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        Button profileBtn = new Button("Mon profil", VaadinIcon.USER.create(),
                e -> UI.getCurrent().navigate("profile"));
        profileBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        shortcuts.add(eventsBtn, reservationsBtn, profileBtn);
        return shortcuts;
    }

    private VerticalLayout createUpcomingReservations(User user) {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");

        H3 sectionTitle = new H3("Réservations à venir");
        sectionTitle.getStyle().set("margin-top", "0");

        try {
            List<Reservation> reservations = reservationService.getReservationsForUser(user);
            long upcomingCount = reservations.stream()
                    .filter(r -> r.getEvenement() != null &&
                            r.getEvenement().getDateDebut() != null &&
                            r.getEvenement().getDateDebut().isAfter(java.time.LocalDateTime.now()) &&
                            (r.getStatut().name().equals("CONFIRMEE") || r.getStatut().name().equals("EN_ATTENTE")))
                    .count();

            if (upcomingCount > 0) {
                com.vaadin.flow.component.html.Span info = new com.vaadin.flow.component.html.Span(
                        "Vous avez " + upcomingCount + " réservation(s) à venir"
                );
                Button viewBtn = new Button("Voir mes réservations",
                        e -> UI.getCurrent().navigate("my-reservations"));
                viewBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

                section.add(sectionTitle, info, viewBtn);
            } else {
                com.vaadin.flow.component.html.Span info = new com.vaadin.flow.component.html.Span(
                        "Aucune réservation à venir"
                );
                section.add(sectionTitle, info);
            }
        } catch (Exception e) {
            section.add(sectionTitle, new com.vaadin.flow.component.html.Span("Erreur lors du chargement"));
        }

        return section;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
