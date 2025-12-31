package com.asmaa.views.admin;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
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
import com.vaadin.flow.component.html.Span;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Route(value = "admin/events", layout = MainLayout.class)
@PageTitle("Gestion de tous les Événements")
@RolesAllowed("ADMIN")
public class AllEventsManagementView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final UserService userService;
    private final ReservationRepository reservationRepository;

    private final Grid<Event> grid = new Grid<>(Event.class, false);
    private ListDataProvider<Event> dataProvider;

    private final TextField searchField = new TextField("Rechercher");
    private final ComboBox<EventCategory> categoryFilter = new ComboBox<>("Catégorie");
    private final ComboBox<EventStatus> statusFilter = new ComboBox<>("Statut");
    private final ComboBox<User> organizerFilter = new ComboBox<>("Organisateur");

    public AllEventsManagementView(EventService eventService, UserService userService,
                                   ReservationRepository reservationRepository) {
        this.eventService = eventService;
        this.userService = userService;
        this.reservationRepository = reservationRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Gestion de tous les événements");
        title.getStyle().set("margin-top", "0");

        configureFilters();
        configureGrid();
        loadEvents();

        add(title, createToolbar(), grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Restrict access to only the specific admin user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal().toString())) {
            // Not authenticated, redirect to login
            event.rerouteTo("login");
            return;
        }
        
        String email = auth.getName();
        // Only allow access for the specific admin email
        if (!"admin@event.ma".equals(email)) {
            // Not the authorized admin, redirect to home with error message
            com.vaadin.flow.component.notification.Notification.show(
                "Accès refusé : Accès réservé à l'administrateur",
                5000,
                com.vaadin.flow.component.notification.Notification.Position.TOP_CENTER
            );
            event.rerouteTo("");
            return;
        }
    }

    private void configureFilters() {
        searchField.setPlaceholder("Titre, lieu ou ville");
        searchField.setPrefixComponent(new com.vaadin.flow.component.icon.Icon(VaadinIcon.SEARCH));
        searchField.addValueChangeListener(e -> applyFilters());

        categoryFilter.setItems(EventCategory.values());
        categoryFilter.setItemLabelGenerator(EventCategory::getLabel);
        categoryFilter.setPlaceholder("Toutes catégories");
        categoryFilter.addValueChangeListener(e -> applyFilters());

        statusFilter.setItems(EventStatus.values());
        statusFilter.setPlaceholder("Tous statuts");
        statusFilter.addValueChangeListener(e -> applyFilters());

        try {
            List<User> organizers = userService.getAllUsers().stream()
                    .filter(u -> u.getRole() != null && (u.getRole().name().equals("ORGANIZER") || u.getRole().name().equals("ADMIN")))
                    .toList();
            organizerFilter.setItems(organizers);
            organizerFilter.setItemLabelGenerator(u -> u.getPrenom() + " " + u.getNom() + " (" + u.getEmail() + ")");
            organizerFilter.setPlaceholder("Tous organisateurs");
            organizerFilter.addValueChangeListener(e -> applyFilters());
        } catch (Exception e) {
            // Ignore
        }
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setSpacing(true);

        // Add "Create Event" button
        Button createButton = new Button("➕ Créer un événement", new com.vaadin.flow.component.icon.Icon(VaadinIcon.PLUS));
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(e -> UI.getCurrent().navigate("organizer/event/new"));

        toolbar.add(createButton);
        toolbar.add(searchField, categoryFilter, statusFilter, organizerFilter);
        toolbar.setFlexGrow(1, searchField);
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

        grid.addColumn(e -> e.getOrganisateur() != null ?
                e.getOrganisateur().getPrenom() + " " + e.getOrganisateur().getNom() : "")
                .setHeader("Organisateur")
                .setAutoWidth(true);

        grid.addColumn(Event::getDateDebut)
                .setHeader("Date de début")
                .setAutoWidth(true);

        // Capacité maximale
        grid.addColumn(Event::getCapaciteMax)
                .setHeader("Capacité Max")
                .setAutoWidth(true);

        // Places restantes avec indicateur de saturation
        grid.addComponentColumn(this::buildPlacesRemainingColumn)
                .setHeader("Places Restantes")
                .setAutoWidth(true);

        // Statut de saturation
        grid.addComponentColumn(this::buildSaturationStatusColumn)
                .setHeader("Statut Places")
                .setAutoWidth(true);

        grid.addColumn(e -> e.getStatut() != null ? e.getStatut().name() : "")
                .setHeader("Statut")
                .setAutoWidth(true);

        grid.addComponentColumn(this::buildActionsColumn)
                .setHeader("Actions")
                .setAutoWidth(true);
    }

    private com.vaadin.flow.component.html.Div buildPlacesRemainingColumn(Event event) {
        com.vaadin.flow.component.html.Div div = new com.vaadin.flow.component.html.Div();
        Integer placesRestantes = event.getPlacesRestantes() != null ? event.getPlacesRestantes() : 0;
        Integer capaciteMax = event.getCapaciteMax() != null ? event.getCapaciteMax() : 0;
        
        Span placesSpan = new Span(String.valueOf(placesRestantes));
        placesSpan.getStyle()
                .set("font-weight", "bold")
                .set("font-size", "1.1rem");
        
        if (placesRestantes == 0) {
            placesSpan.getStyle()
                    .set("color", "#ff4444")
                    .set("text-shadow", "0 0 10px rgba(255, 68, 68, 0.5)");
        } else if (placesRestantes <= capaciteMax * 0.1) {
            placesSpan.getStyle()
                    .set("color", "#ffaa00")
                    .set("text-shadow", "0 0 10px rgba(255, 170, 0, 0.5)");
        } else {
            placesSpan.getStyle()
                    .set("color", "#44ff44")
                    .set("text-shadow", "0 0 10px rgba(68, 255, 68, 0.5)");
        }
        
        div.add(placesSpan);
        div.getStyle()
                .set("text-align", "center")
                .set("padding", "0.5rem");
        
        return div;
    }

    private com.vaadin.flow.component.html.Div buildSaturationStatusColumn(Event event) {
        com.vaadin.flow.component.html.Div div = new com.vaadin.flow.component.html.Div();
        Integer placesRestantes = event.getPlacesRestantes() != null ? event.getPlacesRestantes() : 0;
        Integer capaciteMax = event.getCapaciteMax() != null ? event.getCapaciteMax() : 0;
        
        Span statusSpan = new Span();
        
        if (placesRestantes == 0) {
            statusSpan.setText("🔴 SATURÉ");
            statusSpan.getStyle()
                    .set("color", "#ff4444")
                    .set("font-weight", "bold")
                    .set("font-size", "0.9rem")
                    .set("padding", "0.4rem 0.8rem")
                    .set("border-radius", "12px")
                    .set("background", "rgba(255, 68, 68, 0.2)")
                    .set("border", "1px solid rgba(255, 68, 68, 0.5)")
                    .set("text-shadow", "0 0 10px rgba(255, 68, 68, 0.5)");
        } else if (placesRestantes <= capaciteMax * 0.1) {
            statusSpan.setText("🟡 Presque plein");
            statusSpan.getStyle()
                    .set("color", "#ffaa00")
                    .set("font-weight", "600")
                    .set("font-size", "0.85rem")
                    .set("padding", "0.4rem 0.8rem")
                    .set("border-radius", "12px")
                    .set("background", "rgba(255, 170, 0, 0.2)")
                    .set("border", "1px solid rgba(255, 170, 0, 0.5)");
        } else {
            statusSpan.setText("🟢 Disponible");
            statusSpan.getStyle()
                    .set("color", "#44ff44")
                    .set("font-weight", "600")
                    .set("font-size", "0.85rem")
                    .set("padding", "0.4rem 0.8rem")
                    .set("border-radius", "12px")
                    .set("background", "rgba(68, 255, 68, 0.2)")
                    .set("border", "1px solid rgba(68, 255, 68, 0.5)");
        }
        
        div.add(statusSpan);
        div.getStyle()
                .set("text-align", "center")
                .set("padding", "0.5rem");
        
        return div;
    }

    private HorizontalLayout buildActionsColumn(Event event) {
        Button view = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.EYE));
        view.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        view.getElement().setProperty("title", "Voir");
        view.addClickListener(e -> UI.getCurrent().navigate("event/" + event.getId()));

        Button edit = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.EDIT));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.getElement().setProperty("title", "Modifier");
        // Admin can modify any event except TERMINE
        edit.setEnabled(event.getStatut() != EventStatus.TERMINE);
        edit.addClickListener(e -> {
            // Admin peut modifier n'importe quel événement (sauf terminé)
            UI.getCurrent().navigate("organizer/event/edit/" + event.getId());
        });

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
        // Admin can delete events in BROUILLON status or events with no reservations
        boolean canDelete = event.getStatut() == EventStatus.BROUILLON || 
                           (reservationRepository.findByEvenement(event).isEmpty());
        delete.setEnabled(canDelete);
        delete.addClickListener(e -> {
            // Check if event has reservations
            long reservationsCount = reservationRepository.findByEvenement(event).size();
            
            if (reservationsCount > 0) {
                Notification.show("Impossible de supprimer: " + reservationsCount + 
                        " réservation(s) existante(s)", 5000, Notification.Position.TOP_CENTER);
                return;
            }
            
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

        return new HorizontalLayout(view, edit, publish, cancel, delete);
    }

    private void loadEvents() {
        try {
            List<Event> events = eventService.getAllEvents();
            dataProvider = new ListDataProvider<>(events);
            grid.setDataProvider(dataProvider);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
        }
    }

    private void applyFilters() {
        if (dataProvider == null) return;

        String search = searchField.getValue();
        EventCategory category = categoryFilter.getValue();
        EventStatus status = statusFilter.getValue();
        User organizer = organizerFilter.getValue();

        dataProvider.clearFilters();

        if (search != null && !search.isBlank()) {
            dataProvider.addFilter(event -> {
                String searchLower = search.toLowerCase();
                String titre = event.getTitre() != null ? event.getTitre().toLowerCase() : "";
                String lieu = event.getLieu() != null ? event.getLieu().toLowerCase() : "";
                String ville = event.getVille() != null ? event.getVille().toLowerCase() : "";
                return titre.contains(searchLower) || lieu.contains(searchLower) || ville.contains(searchLower);
            });
        }

        if (category != null) {
            dataProvider.addFilter(event -> event.getCategorie() == category);
        }

        if (status != null) {
            dataProvider.addFilter(event -> event.getStatut() == status);
        }

        if (organizer != null) {
            dataProvider.addFilter(event -> event.getOrganisateur() != null &&
                    event.getOrganisateur().getId().equals(organizer.getId()));
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
