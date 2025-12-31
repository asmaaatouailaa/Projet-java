package com.asmaa.views.organizer;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.services.EventService;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route(value = "organizer/events", layout = MainLayout.class)
@PageTitle("Mes Événements")
@RolesAllowed({"ORGANIZER", "ADMIN"})
public class MyEventsView extends VerticalLayout {

    private final EventService eventService;
    private final UserService userService;
    private final ReservationRepository reservationRepository;

    private final Grid<Event> grid = new Grid<>(Event.class, false);
    private ListDataProvider<Event> dataProvider;
    private final ComboBox<EventStatus> statusFilter = new ComboBox<>("Filtrer par statut");
    private final Button createButton = new Button("Créer un événement");

    public MyEventsView(EventService eventService, UserService userService,
                       ReservationRepository reservationRepository) {
        this.eventService = eventService;
        this.userService = userService;
        this.reservationRepository = reservationRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Mes événements");
        title.getStyle().set("margin-top", "0");

        configureFilters();
        configureGrid();
        loadEvents();

        add(title, createToolbar(), grid);
    }

    private void configureFilters() {
        statusFilter.setItems(EventStatus.values());
        statusFilter.setPlaceholder("Tous les statuts");
        statusFilter.addValueChangeListener(e -> applyFilters());

        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.setIcon(VaadinIcon.PLUS.create());
        createButton.addClickListener(e -> UI.getCurrent().navigate("organizer/event/new"));
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);

        toolbar.add(statusFilter, createButton);
        return toolbar;
    }

    private void configureGrid() {
        grid.setSizeFull();

        grid.addColumn(Event::getTitre)
                .setHeader("Titre")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(e -> e.getCategorie() != null ? e.getCategorie().getLabel() : "")
                .setHeader("Catégorie")
                .setAutoWidth(true);

        grid.addColumn(Event::getDateDebut)
                .setHeader("Date de début")
                .setAutoWidth(true);

        grid.addColumn(e -> e.getStatut() != null ? e.getStatut().name() : "")
                .setHeader("Statut")
                .setAutoWidth(true);

        grid.addColumn(e -> {
            int reserved = reservationRepository.countReservedPlacesByEvent(e) != null ?
                    reservationRepository.countReservedPlacesByEvent(e) : 0;
            return reserved + " / " + e.getCapaciteMax();
        }).setHeader("Places réservées/totales")
                .setAutoWidth(true);

        grid.addComponentColumn(e -> {
            int reserved = reservationRepository.countReservedPlacesByEvent(e) != null ?
                    reservationRepository.countReservedPlacesByEvent(e) : 0;
            double percentage = e.getCapaciteMax() > 0 ? (double) reserved / e.getCapaciteMax() : 0;
            ProgressBar progressBar = new ProgressBar();
            progressBar.setValue(percentage);
            progressBar.getStyle().set("width", "100px");
            return progressBar;
        }).setHeader("Taux de remplissage")
                .setAutoWidth(true);

        grid.addComponentColumn(this::buildActionsColumn)
                .setHeader("Actions")
                .setAutoWidth(true);
    }

    private HorizontalLayout buildActionsColumn(Event event) {
        Button view = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.EYE));
        view.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        view.getElement().setProperty("title", "Voir");
        view.addClickListener(e -> UI.getCurrent().navigate("event/" + event.getId()));

        Button edit = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.EDIT));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.getElement().setProperty("title", "Modifier");
        edit.addClickListener(e -> UI.getCurrent().navigate("organizer/event/edit/" + event.getId()));

        Button publish = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.CHECK));
        publish.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_TERTIARY);
        publish.getElement().setProperty("title", "Publier");
        publish.setEnabled(event.getStatut() == EventStatus.BROUILLON);
        publish.addClickListener(e -> {
            try {
                eventService.publishEvent(event.getId(), getCurrentUser());
                Notification.show("Événement publié", 3000, Notification.Position.TOP_CENTER);
                loadEvents();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        });

        Button cancel = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.CLOSE_SMALL));
        cancel.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        cancel.getElement().setProperty("title", "Annuler");
        cancel.setEnabled(event.getStatut() == EventStatus.PUBLIE || event.getStatut() == EventStatus.BROUILLON);
        cancel.addClickListener(e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("Annuler l'événement");
            dialog.setText("Êtes-vous sûr de vouloir annuler cet événement ?");
            dialog.setConfirmText("Annuler");
            dialog.setCancelText("Non");
            dialog.addConfirmListener(ev -> {
                try {
                    eventService.cancelEvent(event.getId(), getCurrentUser());
                    Notification.show("Événement annulé", 3000, Notification.Position.TOP_CENTER);
                    loadEvents();
                } catch (RuntimeException ex) {
                    Notification.show(ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
                }
            });
            dialog.open();
        });

        Button delete = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.TRASH));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        delete.getElement().setProperty("title", "Supprimer");
        delete.setEnabled(event.getStatut() == EventStatus.BROUILLON);
        delete.addClickListener(e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("Supprimer l'événement");
            dialog.setText("Êtes-vous sûr ? Cette action est irréversible.");
            dialog.setConfirmText("Supprimer");
            dialog.setCancelText("Annuler");
            dialog.setConfirmButtonTheme("error primary");
            dialog.addConfirmListener(ev -> {
                try {
                    eventService.deleteEvent(event.getId(), getCurrentUser());
                    Notification.show("Événement supprimé", 3000, Notification.Position.TOP_CENTER);
                    loadEvents();
                } catch (RuntimeException ex) {
                    Notification.show(ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
                }
            });
            dialog.open();
        });

        Button reservations = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.TICKET));
        reservations.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        reservations.getElement().setProperty("title", "Voir les réservations");
        reservations.addClickListener(e -> UI.getCurrent().navigate("organizer/event/" + event.getId() + "/reservations"));

        return new HorizontalLayout(view, edit, publish, cancel, delete, reservations);
    }

    private void loadEvents() {
        try {
            User currentUser = getCurrentUser();
            List<Event> events = eventService.getEventsByOrganizer(currentUser.getId());
            dataProvider = new ListDataProvider<>(events);
            grid.setDataProvider(dataProvider);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
        }
    }

    private void applyFilters() {
        if (dataProvider == null) return;

        EventStatus status = statusFilter.getValue();
        dataProvider.clearFilters();

        if (status != null) {
            dataProvider.addFilter(event -> event.getStatut() == status);
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
