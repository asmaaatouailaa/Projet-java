package com.asmaa.views.organizer;

import com.asmaa.entities.Event;
import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.services.EventService;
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
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route(value = "organizer/event/:id/reservations", layout = MainLayout.class)
@PageTitle("Réservations de l'Événement")
@RolesAllowed({"ORGANIZER", "ADMIN"})
public class EventReservationsView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final ReservationService reservationService;
    private final UserService userService;
    private final ReservationRepository reservationRepository;

    private Event event;
    private final Grid<Reservation> grid = new Grid<>(Reservation.class, false);
    private ListDataProvider<Reservation> dataProvider;

    private final ComboBox<ReservationStatus> statusFilter = new ComboBox<>("Filtrer par statut");
    private final TextField searchField = new TextField("Rechercher");

    public EventReservationsView(EventService eventService, ReservationService reservationService,
                                 UserService userService, ReservationRepository reservationRepository) {
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.userService = userService;
        this.reservationRepository = reservationRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent e) {
        String idParam = e.getRouteParameters().get("id").orElse(null);
        if (idParam == null) {
            UI.getCurrent().navigate("organizer/events");
            return;
        }

        long id = Long.parseLong(idParam);
        try {
            this.event = eventService.getEventById(id);
            if (this.event == null) {
                UI.getCurrent().navigate("organizer/events");
                return;
            }

            buildContent();
        } catch (Exception ex) {
            Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
            UI.getCurrent().navigate("organizer/events");
        }
    }

    private void buildContent() {
        removeAll();

        H2 title = new H2("Réservations - " + event.getTitre());
        title.getStyle().set("margin-top", "0");

        // Statistiques
        VerticalLayout statsSection = createStatsSection();

        // Filtres
        configureFilters();

        // Grid
        configureGrid();
        loadReservations();

        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.add(statusFilter, searchField);

        Button backButton = new Button("Retour", e -> UI.getCurrent().navigate("organizer/events"));
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        add(title, statsSection, toolbar, grid, backButton);
    }

    private VerticalLayout createStatsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");

        try {
            List<Reservation> reservations = reservationRepository.findByEvenement(event);
            int totalReservations = reservations.size();
            int placesReservees = reservations.stream()
                    .filter(r -> r.getStatut() == ReservationStatus.CONFIRMEE)
                    .mapToInt(Reservation::getNombrePlaces)
                    .sum();
            double revenus = reservations.stream()
                    .filter(r -> r.getStatut() == ReservationStatus.CONFIRMEE)
                    .mapToDouble(Reservation::getMontantTotal)
                    .sum();

            HorizontalLayout stats = new HorizontalLayout();
            stats.setSpacing(true);
            stats.setWidthFull();

            VerticalLayout totalCard = createStatCard("Total réservations", String.valueOf(totalReservations));
            VerticalLayout placesCard = createStatCard("Places réservées", String.valueOf(placesReservees));
            VerticalLayout revenusCard = createStatCard("Revenus", String.format("%.2f DH", revenus));

            stats.add(totalCard, placesCard, revenusCard);
            section.add(new H3("Statistiques"), stats);
        } catch (Exception e) {
            section.add(new H3("Statistiques"), new com.vaadin.flow.component.html.Span("Erreur"));
        }

        return section;
    }

    private VerticalLayout createStatCard(String title, String value) {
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
                .set("font-weight", "bold");

        card.add(titleSpan, valueSpan);
        return card;
    }

    private void configureFilters() {
        statusFilter.setItems(ReservationStatus.values());
        statusFilter.setPlaceholder("Tous les statuts");
        statusFilter.addValueChangeListener(e -> applyFilters());

        searchField.setPlaceholder("Nom d'utilisateur ou code");
        searchField.setPrefixComponent(new com.vaadin.flow.component.icon.Icon(VaadinIcon.SEARCH));
        searchField.addValueChangeListener(e -> applyFilters());
    }

    private void configureGrid() {
        grid.setSizeFull();

        grid.addColumn(r -> r.getUtilisateur() != null ?
                r.getUtilisateur().getPrenom() + " " + r.getUtilisateur().getNom() : "")
                .setHeader("Utilisateur")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(Reservation::getCodeReservation)
                .setHeader("Code")
                .setAutoWidth(true);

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
        Button confirm = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.CHECK));
        confirm.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_TERTIARY);
        confirm.getElement().setProperty("title", "Confirmer");
        confirm.setEnabled(reservation.getStatut() == ReservationStatus.EN_ATTENTE);
        confirm.addClickListener(e -> {
            try {
                reservationService.confirmReservation(reservation.getId(), getCurrentUser());
                Notification.show("Réservation confirmée", 3000, Notification.Position.TOP_CENTER);
                loadReservations();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        });

        Button details = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.EYE));
        details.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        details.getElement().setProperty("title", "Voir les détails");
        details.addClickListener(e ->
                Notification.show(
                        reservationService.buildRecap(reservation),
                        5000, Notification.Position.TOP_CENTER));

        return new HorizontalLayout(confirm, details);
    }

    private void loadReservations() {
        try {
            List<Reservation> reservations = reservationRepository.findByEvenement(event);
            dataProvider = new ListDataProvider<>(reservations);
            grid.setDataProvider(dataProvider);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
        }
    }

    private void applyFilters() {
        if (dataProvider == null) return;

        ReservationStatus status = statusFilter.getValue();
        String search = searchField.getValue();

        dataProvider.clearFilters();

        if (status != null) {
            dataProvider.addFilter(r -> r.getStatut() == status);
        }

        if (search != null && !search.isBlank()) {
            dataProvider.addFilter(r -> {
                String code = r.getCodeReservation() != null ? r.getCodeReservation().toLowerCase() : "";
                String userName = r.getUtilisateur() != null ?
                        (r.getUtilisateur().getNom() + " " + r.getUtilisateur().getPrenom()).toLowerCase() : "";
                String searchLower = search.toLowerCase();
                return code.contains(searchLower) || userName.contains(searchLower);
            });
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
