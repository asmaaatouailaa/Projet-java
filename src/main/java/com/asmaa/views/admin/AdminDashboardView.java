package com.asmaa.views.admin;

import com.asmaa.entities.enums.EventStatus;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.repositories.UserRepository;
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

import java.util.stream.Collectors;

@Route(value = "admin/dashboard", layout = MainLayout.class)
@PageTitle("Tableau de bord Administrateur")
@RolesAllowed("ADMIN")
public class AdminDashboardView extends VerticalLayout {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    public AdminDashboardView(UserRepository userRepository, EventRepository eventRepository,
                             ReservationRepository reservationRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Tableau de bord Administrateur");
        title.getStyle().set("margin-top", "0");

        try {
            // Statistiques globales
            VerticalLayout globalStats = createGlobalStats();

            // Statistiques par rôle
            VerticalLayout roleStats = createRoleStats();

            // Statistiques par statut d'événement
            VerticalLayout eventStats = createEventStats();

            // Raccourcis
            HorizontalLayout shortcuts = createShortcuts();

            add(title, globalStats, roleStats, eventStats, shortcuts);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement: " + e.getMessage(),
                    4000, Notification.Position.TOP_CENTER);
        }
    }

    private VerticalLayout createGlobalStats() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");

        H3 sectionTitle = new H3("Statistiques globales");
        sectionTitle.getStyle().set("margin-top", "0");

        HorizontalLayout cards = new HorizontalLayout();
        cards.setWidthFull();
        cards.setSpacing(true);

        long totalUsers = userRepository.count();
        long totalEvents = eventRepository.count();
        long totalReservations = reservationRepository.count();

        double totalRevenue = reservationRepository.findAll().stream()
                .filter(r -> r.getStatut().name().equals("CONFIRMEE"))
                .mapToDouble(r -> r.getMontantTotal() != null ? r.getMontantTotal() : 0.0)
                .sum();

        VerticalLayout usersCard = createStatCard("Utilisateurs totaux", String.valueOf(totalUsers),
                VaadinIcon.USERS, "var(--lumo-primary-color)");
        VerticalLayout eventsCard = createStatCard("Événements totaux", String.valueOf(totalEvents),
                VaadinIcon.CALENDAR, "var(--lumo-success-color)");
        VerticalLayout reservationsCard = createStatCard("Réservations totales", String.valueOf(totalReservations),
                VaadinIcon.TICKET, "var(--lumo-contrast-color)");
        VerticalLayout revenueCard = createStatCard("Revenus totaux", String.format("%.2f DH", totalRevenue),
                VaadinIcon.MONEY, "var(--lumo-error-color)");

        cards.add(usersCard, eventsCard, reservationsCard, revenueCard);
        section.add(sectionTitle, cards);

        return section;
    }

    private VerticalLayout createRoleStats() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("margin-top", "var(--lumo-space-m)");

        H3 sectionTitle = new H3("Utilisateurs par rôle");
        sectionTitle.getStyle().set("margin-top", "0");

        HorizontalLayout stats = new HorizontalLayout();
        stats.setSpacing(true);
        stats.setWidthFull();

        long adminCount = userRepository.countByRole(UserRole.ADMIN);
        long organizerCount = userRepository.countByRole(UserRole.ORGANIZER);
        long clientCount = userRepository.countByRole(UserRole.CLIENT);

        VerticalLayout adminCard = createStatCard("Administrateurs", String.valueOf(adminCount),
                VaadinIcon.SHIELD, "var(--lumo-error-color)");
        VerticalLayout organizerCard = createStatCard("Organisateurs", String.valueOf(organizerCount),
                VaadinIcon.USER_STAR, "var(--lumo-primary-color)");
        VerticalLayout clientCard = createStatCard("Clients", String.valueOf(clientCount),
                VaadinIcon.USER, "var(--lumo-success-color)");

        stats.add(adminCard, organizerCard, clientCard);
        section.add(sectionTitle, stats);

        return section;
    }

    private VerticalLayout createEventStats() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("margin-top", "var(--lumo-space-m)");

        H3 sectionTitle = new H3("Événements par statut");
        sectionTitle.getStyle().set("margin-top", "0");

        HorizontalLayout stats = new HorizontalLayout();
        stats.setSpacing(true);
        stats.setWidthFull();

        var eventStats = eventRepository.findAll().stream()
                .collect(Collectors.groupingBy(com.asmaa.entities.Event::getStatut, Collectors.counting()));

        long brouillon = eventStats.getOrDefault(EventStatus.BROUILLON, 0L);
        long publie = eventStats.getOrDefault(EventStatus.PUBLIE, 0L);
        long annule = eventStats.getOrDefault(EventStatus.ANNULE, 0L);
        long termine = eventStats.getOrDefault(EventStatus.TERMINE, 0L);

        VerticalLayout brouillonCard = createStatCard("Brouillon", String.valueOf(brouillon),
                VaadinIcon.FILE, "var(--lumo-contrast-color)");
        VerticalLayout publieCard = createStatCard("Publié", String.valueOf(publie),
                VaadinIcon.CHECK, "var(--lumo-success-color)");
        VerticalLayout annuleCard = createStatCard("Annulé", String.valueOf(annule),
                VaadinIcon.CLOSE, "var(--lumo-error-color)");
        VerticalLayout termineCard = createStatCard("Terminé", String.valueOf(termine),
                VaadinIcon.CLOCK, "var(--lumo-secondary-text-color)");

        stats.add(brouillonCard, publieCard, annuleCard, termineCard);
        section.add(sectionTitle, stats);

        return section;
    }

    private VerticalLayout createStatCard(String title, String value, VaadinIcon icon, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("min-width", "150px");

        H3 titleH3 = new H3(title);
        titleH3.getStyle().set("margin", "0");

        com.vaadin.flow.component.html.Span valueSpan = new com.vaadin.flow.component.html.Span(value);
        valueSpan.getStyle()
                .set("font-size", "1.5em")
                .set("font-weight", "bold")
                .set("color", color);

        card.add(titleH3, valueSpan);
        return card;
    }

    private HorizontalLayout createShortcuts() {
        HorizontalLayout shortcuts = new HorizontalLayout();
        shortcuts.setSpacing(true);
        shortcuts.setWidthFull();

        Button usersBtn = new Button("Gérer les utilisateurs", VaadinIcon.USERS.create(),
                e -> UI.getCurrent().navigate("admin/users"));
        usersBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button eventsBtn = new Button("Gérer les événements", VaadinIcon.CALENDAR.create(),
                e -> UI.getCurrent().navigate("admin/events"));
        eventsBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        Button reservationsBtn = new Button("Voir toutes les réservations", VaadinIcon.TICKET.create(),
                e -> UI.getCurrent().navigate("admin/reservations"));
        reservationsBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        shortcuts.add(usersBtn, eventsBtn, reservationsBtn);
        return shortcuts;
    }
}
