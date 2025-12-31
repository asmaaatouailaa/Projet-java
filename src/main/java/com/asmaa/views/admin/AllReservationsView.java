package com.asmaa.views.admin;

import com.asmaa.entities.Event;
import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.services.ReservationService;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

@Route(value = "admin/reservations", layout = MainLayout.class)
@PageTitle("Toutes les Réservations")
@RolesAllowed("ADMIN")
public class AllReservationsView extends VerticalLayout {

    private final ReservationService reservationService;
    private final UserService userService;

    private final Grid<Reservation> grid = new Grid<>(Reservation.class, false);
    private ListDataProvider<Reservation> dataProvider;

    private final TextField codeSearchField = new TextField("Code de réservation");
    private final TextField userSearchField = new TextField("Utilisateur");
    private final TextField eventSearchField = new TextField("Événement");
    private final ComboBox<ReservationStatus> statusFilter = new ComboBox<>("Statut");

    public AllReservationsView(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Toutes les réservations");
        title.getStyle().set("margin-top", "0");

        configureFilters();
        configureGrid();
        loadReservations();

        // Statistiques globales
        VerticalLayout statsSection = createStatsSection();

        add(title, statsSection, createToolbar(), grid);
    }

    private VerticalLayout createStatsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");

        try {
            List<Reservation> allReservations = reservationService.getAllReservations();
            var statsByStatus = allReservations.stream()
                    .collect(Collectors.groupingBy(Reservation::getStatut, Collectors.counting()));

            long enAttente = statsByStatus.getOrDefault(ReservationStatus.EN_ATTENTE, 0L);
            long confirmee = statsByStatus.getOrDefault(ReservationStatus.CONFIRMEE, 0L);
            long annulee = statsByStatus.getOrDefault(ReservationStatus.ANNULEE, 0L);

            double totalRevenue = allReservations.stream()
                    .filter(r -> r.getStatut() == ReservationStatus.CONFIRMEE)
                    .mapToDouble(r -> r.getMontantTotal() != null ? r.getMontantTotal() : 0.0)
                    .sum();

            HorizontalLayout stats = new HorizontalLayout();
            stats.setSpacing(true);
            stats.setWidthFull();

            VerticalLayout enAttenteCard = createStatCard("En attente", String.valueOf(enAttente),
                    "var(--lumo-contrast-color)");
            VerticalLayout confirmeeCard = createStatCard("Confirmées", String.valueOf(confirmee),
                    "var(--lumo-success-color)");
            VerticalLayout annuleeCard = createStatCard("Annulées", String.valueOf(annulee),
                    "var(--lumo-error-color)");
            VerticalLayout revenueCard = createStatCard("Revenus totaux", String.format("%.2f DH", totalRevenue),
                    "var(--lumo-primary-color)");

            stats.add(enAttenteCard, confirmeeCard, annuleeCard, revenueCard);
            section.add(new H3("Statistiques globales"), stats);
        } catch (Exception e) {
            section.add(new H3("Statistiques globales"), new com.vaadin.flow.component.html.Span("Erreur"));
        }

        return section;
    }

    private VerticalLayout createStatCard(String title, String value, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-s)")
                .set("min-width", "150px");

        com.vaadin.flow.component.html.Span titleSpan = new com.vaadin.flow.component.html.Span(title);
        titleSpan.getStyle().set("font-size", "var(--lumo-font-size-s)");

        com.vaadin.flow.component.html.Span valueSpan = new com.vaadin.flow.component.html.Span(value);
        valueSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("font-weight", "bold")
                .set("color", color);

        card.add(titleSpan, valueSpan);
        return card;
    }

    private void configureFilters() {
        codeSearchField.setPlaceholder("EVT-00001");
        codeSearchField.setPrefixComponent(new com.vaadin.flow.component.icon.Icon(VaadinIcon.SEARCH));
        codeSearchField.addValueChangeListener(e -> applyFilters());

        userSearchField.setPlaceholder("Nom ou email");
        userSearchField.addValueChangeListener(e -> applyFilters());

        eventSearchField.setPlaceholder("Titre de l'événement");
        eventSearchField.addValueChangeListener(e -> applyFilters());

        statusFilter.setItems(ReservationStatus.values());
        statusFilter.setPlaceholder("Tous les statuts");
        statusFilter.addValueChangeListener(e -> applyFilters());
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setSpacing(true);

        toolbar.add(codeSearchField, userSearchField, eventSearchField, statusFilter);
        return toolbar;
    }

    private void configureGrid() {
        grid.setSizeFull();

        grid.addColumn(Reservation::getCodeReservation)
                .setHeader("Code")
                .setAutoWidth(true);

        grid.addColumn(r -> r.getUtilisateur() != null ?
                r.getUtilisateur().getPrenom() + " " + r.getUtilisateur().getNom() : "")
                .setHeader("Utilisateur")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(r -> r.getEvenement() != null ? r.getEvenement().getTitre() : "")
                .setHeader("Événement")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(Reservation::getDateReservation)
                .setHeader("Date de réservation")
                .setAutoWidth(true);

        grid.addColumn(Reservation::getNombrePlaces)
                .setHeader("Places")
                .setAutoWidth(true);

        grid.addColumn(Reservation::getMontantTotal)
                .setHeader("Montant (DH)")
                .setAutoWidth(true);

        grid.addColumn(r -> r.getStatut() != null ? r.getStatut().name() : "")
                .setHeader("Statut")
                .setAutoWidth(true);

        grid.addComponentColumn(this::buildActionsColumn)
                .setHeader("Actions")
                .setAutoWidth(true);
    }

    private HorizontalLayout buildActionsColumn(Reservation reservation) {
        Button details = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.EYE));
        details.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        details.getElement().setProperty("title", "Voir les détails");
        details.addClickListener(e ->
                Notification.show(
                        reservationService.buildRecap(reservation),
                        5000, Notification.Position.TOP_CENTER));

        return new HorizontalLayout(details);
    }

    private void loadReservations() {
        try {
            List<Reservation> reservations = reservationService.getAllReservations();
            dataProvider = new ListDataProvider<>(reservations);
            grid.setDataProvider(dataProvider);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
        }
    }

    private void applyFilters() {
        if (dataProvider == null) return;

        String code = codeSearchField.getValue();
        String user = userSearchField.getValue();
        String event = eventSearchField.getValue();
        ReservationStatus status = statusFilter.getValue();

        dataProvider.clearFilters();

        if (code != null && !code.isBlank()) {
            dataProvider.addFilter(r -> r.getCodeReservation() != null &&
                    r.getCodeReservation().toLowerCase().contains(code.toLowerCase()));
        }

        if (user != null && !user.isBlank()) {
            dataProvider.addFilter(r -> {
                if (r.getUtilisateur() == null) return false;
                String userLower = user.toLowerCase();
                String nom = r.getUtilisateur().getNom() != null ? r.getUtilisateur().getNom().toLowerCase() : "";
                String prenom = r.getUtilisateur().getPrenom() != null ? r.getUtilisateur().getPrenom().toLowerCase() : "";
                String email = r.getUtilisateur().getEmail() != null ? r.getUtilisateur().getEmail().toLowerCase() : "";
                return nom.contains(userLower) || prenom.contains(userLower) || email.contains(userLower);
            });
        }

        if (event != null && !event.isBlank()) {
            dataProvider.addFilter(r -> {
                if (r.getEvenement() == null) return false;
                String eventLower = event.toLowerCase();
                String titre = r.getEvenement().getTitre() != null ? r.getEvenement().getTitre().toLowerCase() : "";
                return titre.contains(eventLower);
            });
        }

        if (status != null) {
            dataProvider.addFilter(r -> r.getStatut() == status);
        }
    }
}
