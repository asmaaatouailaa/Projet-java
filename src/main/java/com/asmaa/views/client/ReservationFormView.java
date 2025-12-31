package com.asmaa.views.client;

import com.asmaa.entities.Event;
import com.asmaa.entities.Reservation;
import com.asmaa.entities.User;
import com.asmaa.services.EventService;
import com.asmaa.services.ReservationService;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "event/:id/reserve", layout = MainLayout.class)
@PageTitle("Réserver")
@RolesAllowed({"CLIENT", "ORGANIZER", "ADMIN"})
public class ReservationFormView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final ReservationService reservationService;
    private final UserService userService;

    private Event event;

    private final IntegerField placesField = new IntegerField("Nombre de places");
    private final TextArea commentField = new TextArea("Commentaire (optionnel)");
    private final H2 priceSummary = new H2();

    private final Button validateButton = new Button("Valider la réservation");
    private final Button cancelButton = new Button("Annuler");

    private final Binder<Reservation> binder = new Binder<>(Reservation.class);

    public ReservationFormView(EventService eventService,
                               ReservationService reservationService,
                               UserService userService) {
        this.eventService = eventService;
        this.reservationService = reservationService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Réserver un événement");

        configureForm();

        FormLayout form = new FormLayout();
        form.add(placesField, commentField);

        validateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        validateButton.addClickListener(e -> submitReservation());

        cancelButton.addClickListener(e -> UI.getCurrent().navigate("events"));

        add(title, priceSummary, form, validateButton, cancelButton);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String idParam = event.getRouteParameters().get("id").orElse(null);
        if (idParam == null) {
            UI.getCurrent().navigate("events");
            return;
        }
        long id = Long.parseLong(idParam);
        this.event = eventService.getAvailableEvents().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (this.event == null) {
            UI.getCurrent().navigate("events");
            return;
        }

        updatePriceSummary();
    }

    private void configureForm() {
        placesField.setMin(1);
        placesField.setMax(10);
        placesField.setValue(1);
        placesField.setStepButtonsVisible(true);
        placesField.addValueChangeListener(e -> updatePriceSummary());

        binder.forField(placesField)
                .asRequired("Le nombre de places est obligatoire")
                .withValidator(v -> v != null && v >= 1 && v <= 10,
                        "Le nombre de places doit être compris entre 1 et 10")
                .bind(Reservation::getNombrePlaces, Reservation::setNombrePlaces);

        binder.forField(commentField)
                .bind(Reservation::getCommentaire, Reservation::setCommentaire);
    }

    private void updatePriceSummary() {
        if (event == null) return;
        int places = placesField.getValue() != null ? placesField.getValue() : 0;
        double total = places * event.getPrixUnitaire();
        priceSummary.setText("Prix unitaire: " + event.getPrixUnitaire() + " DH - Montant total: " + total + " DH");
    }

    private void submitReservation() {
        if (event == null) {
            Notification.show("Événement introuvable", 3000, Notification.Position.TOP_CENTER);
            UI.getCurrent().navigate("events");
            return;
        }

        // Validate fields before proceeding
        if (!binder.validate().isOk()) {
            Notification.show("Veuillez corriger les erreurs du formulaire",
                    3000, Notification.Position.TOP_CENTER);
            return;
        }

        try {
            // Get values directly from fields instead of using writeBean to avoid entity validation issues
            Integer nombrePlaces = placesField.getValue();
            String commentaire = commentField.getValue();
            
            if (nombrePlaces == null || nombrePlaces < 1 || nombrePlaces > 10) {
                Notification.show("Le nombre de places doit être compris entre 1 et 10",
                        3000, Notification.Position.TOP_CENTER);
                return;
            }

            User user = getCurrentUser();
            Reservation created = reservationService.createReservation(
                    user,
                    event.getId(),
                    nombrePlaces,
                    commentaire != null ? commentaire : ""
            );

            Notification.show("Réservation réussie, code: " + created.getCodeReservation(),
                    5000, Notification.Position.TOP_CENTER);
            UI.getCurrent().navigate("my-reservations");
        } catch (RuntimeException ex) {
            Notification.show(ex.getMessage(),
                    4000, Notification.Position.TOP_CENTER);
        } catch (Exception ex) {
            Notification.show("Une erreur est survenue: " + ex.getMessage(),
                    4000, Notification.Position.TOP_CENTER);
            ex.printStackTrace();
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
