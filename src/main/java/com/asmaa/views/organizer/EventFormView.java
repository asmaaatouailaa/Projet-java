package com.asmaa.views.organizer;

import com.asmaa.entities.Event;
import com.asmaa.entities.User;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import com.asmaa.services.EventService;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;

@Route(value = "organizer/event/:action/:id?", layout = MainLayout.class)
@PageTitle("Formulaire Événement")
@RolesAllowed({"ORGANIZER", "ADMIN"})
public class EventFormView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final UserService userService;

    private final TextField titreField = new TextField("Titre");
    private final TextArea descriptionField = new TextArea("Description");
    private final ComboBox<EventCategory> categorieField = new ComboBox<>("Catégorie");
    private final DateTimePicker dateDebutField = new DateTimePicker("Date de début");
    private final DateTimePicker dateFinField = new DateTimePicker("Date de fin");
    private final TextField lieuField = new TextField("Lieu");
    private final TextField villeField = new TextField("Ville");
    private final IntegerField capaciteMaxField = new IntegerField("Capacité maximale");
    private final NumberField prixUnitaireField = new NumberField("Prix unitaire (DH)");
    private final TextField imageUrlField = new TextField("URL de l'image");

    private final Button saveDraftButton = new Button("Sauvegarder en brouillon");
    private final Button publishButton = new Button("Publier");
    private final Button cancelButton = new Button("Annuler");

    private final Binder<Event> binder = new Binder<>(Event.class);
    private Event event;
    private boolean isEditMode = false;
    private H2 title;

    public EventFormView(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        title = new H2("Créer un événement");
        title.getStyle().set("margin-top", "0");

        configureForm();
        configureButtons();

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        form.add(titreField, 2);
        form.add(descriptionField, 2);
        form.add(categorieField, 1);
        form.add(dateDebutField, 1);
        form.add(dateFinField, 1);
        form.add(lieuField, 1);
        form.add(villeField, 1);
        form.add(capaciteMaxField, 1);
        form.add(prixUnitaireField, 1);
        form.add(imageUrlField, 2);

        HorizontalLayout buttons = new HorizontalLayout(saveDraftButton, publishButton, cancelButton);

        add(title, form, buttons);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String action = event.getRouteParameters().get("action").orElse("new");
        String idParam = event.getRouteParameters().get("id").orElse(null);

        if ("edit".equals(action) && idParam != null) {
            isEditMode = true;
            long id = Long.parseLong(idParam);
            try {
                this.event = eventService.getEventById(id);
                if (this.event == null) {
                    UI.getCurrent().navigate("organizer/events");
                    return;
                }
                binder.readBean(this.event);
                title.setText("Modifier l'événement");
                addCapacityInfo();
            } catch (Exception e) {
                Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate("organizer/events");
            }
        } else {
            this.event = new Event();
            this.event.setStatut(EventStatus.BROUILLON);
        }
    }

    private void configureForm() {
        titreField.setRequired(true);
        titreField.setMinLength(5);
        titreField.setMaxLength(100);

        descriptionField.setMaxLength(1000);
        descriptionField.setHeight("100px");

        categorieField.setItems(EventCategory.values());
        categorieField.setItemLabelGenerator(EventCategory::getLabel);
        categorieField.setRequired(true);

        dateDebutField.setRequiredIndicatorVisible(true);
        dateDebutField.setMin(LocalDateTime.now());

        dateFinField.setRequiredIndicatorVisible(true);

        lieuField.setRequired(true);
        villeField.setRequired(true);
        capaciteMaxField.setRequired(true);
        capaciteMaxField.setMin(1);
        prixUnitaireField.setRequired(true);
        prixUnitaireField.setMin(0);

        imageUrlField.setPlaceholder("https://example.com/image.jpg");

        binder.forField(titreField)
                .asRequired("Le titre est requis (5-100 caractères)")
                .withValidator(t -> t.length() >= 5 && t.length() <= 100,
                        "Le titre doit contenir entre 5 et 100 caractères")
                .bind(Event::getTitre, Event::setTitre);

        binder.forField(descriptionField)
                .withValidator(d -> d == null || d.length() <= 1000,
                        "La description ne peut pas dépasser 1000 caractères")
                .bind(Event::getDescription, Event::setDescription);

        binder.forField(categorieField)
                .asRequired("La catégorie est requise")
                .bind(Event::getCategorie, Event::setCategorie);

        binder.forField(dateDebutField)
                .asRequired("La date de début est requise")
                .withValidator(d -> d != null && d.isAfter(LocalDateTime.now()),
                        "La date de début doit être dans le futur")
                .bind(Event::getDateDebut, Event::setDateDebut);

        binder.forField(dateFinField)
                .asRequired("La date de fin est requise")
                .withValidator(d -> {
                    LocalDateTime debut = dateDebutField.getValue();
                    return debut == null || d == null || d.isAfter(debut);
                }, "La date de fin doit être après la date de début")
                .bind(Event::getDateFin, Event::setDateFin);

        binder.forField(lieuField)
                .asRequired("Le lieu est requis")
                .bind(Event::getLieu, Event::setLieu);

        binder.forField(villeField)
                .asRequired("La ville est requise")
                .bind(Event::getVille, Event::setVille);

        binder.forField(capaciteMaxField)
                .asRequired("La capacité maximale est requise")
                .withValidator(c -> c != null && c > 0, "La capacité doit être supérieure à 0")
                .bind(Event::getCapaciteMax, Event::setCapaciteMax);

        binder.forField(prixUnitaireField)
                .asRequired("Le prix unitaire est requis")
                .withValidator(p -> p != null && p >= 0, "Le prix doit être supérieur ou égal à 0")
                .bind(Event::getPrixUnitaire, Event::setPrixUnitaire);

        binder.forField(imageUrlField)
                .bind(Event::getImageUrl, Event::setImageUrl);

        // Prévisualisation de l'image
        imageUrlField.addValueChangeListener(e -> {
            String url = e.getValue();
            if (url != null && !url.isBlank()) {
                // Optionnel: afficher une prévisualisation
            }
        });
    }

    private void configureButtons() {
        saveDraftButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        saveDraftButton.addClickListener(e -> saveAsDraft());

        publishButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        publishButton.addClickListener(e -> publishEvent());

        cancelButton.addClickListener(e -> UI.getCurrent().navigate("organizer/events"));
    }

    private void saveAsDraft() {
        if (binder.validate().isOk()) {
            try {
                binder.writeBean(event);
                event.setStatut(EventStatus.BROUILLON);
                event.setOrganisateur(getCurrentUser());
                event.setDateModification(LocalDateTime.now());

                if (isEditMode) {
                    eventService.updateEvent(event.getId(), event, getCurrentUser());
                } else {
                    event.setDateCreation(LocalDateTime.now());
                    eventService.createEvent(event, getCurrentUser());
                }

                Notification.show("Événement sauvegardé en brouillon", 3000,
                        Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate("organizer/events");
            } catch (ValidationException e) {
                Notification.show("Veuillez corriger les erreurs", 3000,
                        Notification.Position.TOP_CENTER);
            } catch (RuntimeException e) {
                Notification.show(e.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        }
    }

    private void publishEvent() {
        if (binder.validate().isOk()) {
            try {
                binder.writeBean(event);
                event.setOrganisateur(getCurrentUser());
                event.setDateModification(LocalDateTime.now());

                if (isEditMode) {
                    eventService.updateEvent(event.getId(), event, getCurrentUser());
                    eventService.publishEvent(event.getId(), getCurrentUser());
                } else {
                    event.setDateCreation(LocalDateTime.now());
                    Event created = eventService.createEvent(event, getCurrentUser());
                    eventService.publishEvent(created.getId(), getCurrentUser());
                }

                Notification.show("Événement publié avec succès", 3000,
                        Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate("organizer/events");
            } catch (ValidationException e) {
                Notification.show("Veuillez corriger les erreurs", 3000,
                        Notification.Position.TOP_CENTER);
            } catch (RuntimeException e) {
                Notification.show(e.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        }
    }

    private void addCapacityInfo() {
        if (event == null || event.getId() == null) return;
        
        com.vaadin.flow.component.html.Div placesInfo = new com.vaadin.flow.component.html.Div();
        placesInfo.getStyle()
                .set("padding", "1rem")
                .set("background", "rgba(100, 200, 255, 0.1)")
                .set("border-radius", "8px")
                .set("margin", "1rem 0")
                .set("border", "2px solid rgba(100, 200, 255, 0.3)");
        
        Integer placesRestantes = event.getPlacesRestantes() != null ? event.getPlacesRestantes() : 0;
        Integer capaciteMax = event.getCapaciteMax() != null ? event.getCapaciteMax() : 0;
        Integer reservedPlaces = capaciteMax - placesRestantes;
        
        com.vaadin.flow.component.html.Span infoText = new com.vaadin.flow.component.html.Span();
        if (placesRestantes == 0) {
            infoText.setText("⚠️ ATTENTION: Cet événement est SATURÉ (0 places restantes). " +
                    "Vous pouvez augmenter la capacité maximale pour libérer plus de places.");
            infoText.getStyle()
                    .set("color", "#ff4444")
                    .set("font-weight", "bold")
                    .set("font-size", "1rem");
        } else {
            infoText.setText("ℹ️ Places réservées: " + reservedPlaces + " / " + capaciteMax + 
                    " | Places restantes: " + placesRestantes);
            infoText.getStyle()
                    .set("color", "#a8d5ff")
                    .set("font-size", "0.95rem");
        }
        
        placesInfo.add(infoText);
        
        // Insert after form but before buttons
        int index = getComponentCount() - 1; // Before buttons
        addComponentAtIndex(index, placesInfo);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByEmail(email);
    }
}
