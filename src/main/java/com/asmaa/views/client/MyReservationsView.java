package com.asmaa.views.client;

import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.ReservationStatus;
import com.asmaa.services.ReservationService;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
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

@Route(value = "my-reservations", layout = MainLayout.class)
@PageTitle("Mes Réservations")
@RolesAllowed({"CLIENT", "ORGANIZER", "ADMIN"})
public class MyReservationsView extends VerticalLayout {

    private final ReservationService reservationService;
    private final UserService userService;

    private final Grid<Reservation> grid = new Grid<>(Reservation.class, false);
    private ListDataProvider<Reservation> dataProvider;

    private final TextField codeFilter = new TextField("Rechercher par code");

    public MyReservationsView(ReservationService reservationService,
                              UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Mes réservations");

        configureFilters();
        configureGrid();
        loadReservations();

        add(title, createToolbar(), grid);
    }

    private void configureFilters() {
        codeFilter.setPlaceholder("EVT-00001");
        codeFilter.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        codeFilter.addValueChangeListener(e -> applyFilters());
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);

        Button clear = new Button("Effacer", e -> {
            codeFilter.clear();
            if (dataProvider != null) {
                dataProvider.clearFilters();
            }
        });

        toolbar.add(codeFilter, clear);
        return toolbar;
    }

    private void configureGrid() {
        grid.setSizeFull();

        grid.addColumn(Reservation::getCodeReservation)
                .setHeader("Code")
                .setAutoWidth(true);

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

    private void loadReservations() {
        try {
            User currentUser = getCurrentUser();
            List<Reservation> reservations = reservationService.getReservationsForUser(currentUser);
            dataProvider = new ListDataProvider<>(reservations);
            grid.setDataProvider(dataProvider);
        } catch (Exception e) {
            Notification.show("Impossible de charger vos réservations", 3000,
                    Notification.Position.TOP_CENTER);
        }
    }

    private void applyFilters() {
        if (dataProvider == null) return;

        String code = codeFilter.getValue();
        dataProvider.clearFilters();

        if (code != null && !code.isBlank()) {
            dataProvider.addFilter(reservation ->
                    reservation.getCodeReservation() != null &&
                            reservation.getCodeReservation().toLowerCase()
                                    .contains(code.toLowerCase()));
        }
    }

    private HorizontalLayout buildActionsColumn(Reservation reservation) {
        Button details = new Button(new Icon(VaadinIcon.EYE));
        details.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        details.getElement().setProperty("title", "Voir les détails");
        details.addClickListener(e ->
                Notification.show(
                        reservationService.buildRecap(reservation),
                        4000, Notification.Position.TOP_CENTER));

        Button cancel = new Button(new Icon(VaadinIcon.CLOSE_SMALL));
        cancel.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
        cancel.getElement().setProperty("title", "Annuler la réservation");

        cancel.setEnabled(reservation.getStatut() == ReservationStatus.EN_ATTENTE
                || reservation.getStatut() == ReservationStatus.CONFIRMEE);

        cancel.addClickListener(e -> {
            try {
                Reservation updated = reservationService.cancelReservation(reservation.getId(), getCurrentUser());
                reservation.setStatut(updated.getStatut());
                dataProvider.refreshItem(reservation);
                Notification.show("Réservation annulée", 3000,
                        Notification.Position.TOP_CENTER);
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 4000,
                        Notification.Position.TOP_CENTER);
            }
        });

        return new HorizontalLayout(details, cancel);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
