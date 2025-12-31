package com.asmaa.views;

import com.asmaa.entities.Event;
import com.asmaa.services.EventService;
import com.asmaa.utils.ImageUtils;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Route(value = "event/:id", layout = MainLayout.class)
@PageTitle("Détail Événement")
@AnonymousAllowed
public class EventDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;

    private Event event;

    public EventDetailView(EventService eventService) {
        this.eventService = eventService;
        setWidthFull();
        setPadding(false);
        setSpacing(false);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String idParam = event.getRouteParameters().get("id").orElse(null);
        if (idParam == null) {
            UI.getCurrent().navigate("events");
            return;
        }
        long id = Long.parseLong(idParam);
        
        // Try to find event in available events first
        this.event = eventService.getAvailableEvents().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElse(null);

        // If not found in available events, try to get it directly from repository
        // This allows viewing events even if they're not published yet
        if (this.event == null) {
            try {
                this.event = eventService.getEventById(id);
            } catch (Exception e) {
                // Event not found
                UI.getCurrent().navigate("events");
                return;
            }
        }

        if (this.event == null) {
            UI.getCurrent().navigate("events");
            return;
        }

        buildContent();
    }

    private void buildContent() {
        removeAll();
        addClassName("fade-in");
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        getStyle()
                .set("background", "#000000")
                .set("background-image", "radial-gradient(circle at 20% 50%, rgba(102, 126, 234, 0.15) 0%, transparent 50%), radial-gradient(circle at 80% 80%, rgba(118, 75, 162, 0.15) 0%, transparent 50%)")
                .set("min-height", "100vh") // Changed from height: 100vh
                .set("padding", "2rem 1rem")
                .set("box-sizing", "border-box")
                .set("color", "#ffffff")
                .set("overflow-y", "auto") // Changed from hidden to allow scrolling
                .set("overflow-x", "hidden");

        // Main content card
        VerticalLayout mainCard = new VerticalLayout();
        mainCard.setWidth("1000px");
        mainCard.setMaxWidth("95%");
        mainCard.setPadding(false);
        mainCard.setSpacing(false);
        mainCard.getStyle()
                .set("background", "white")
                .set("border-radius", "1.5rem")
                .set("box-shadow", "0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)")
                .set("margin", "0 auto")
                .set("overflow", "visible")
                .set("min-height", "auto"); // Ensure card can expand

        // Image section - Reduced height to show more content immediately
        Div imageContainer = new Div();
        imageContainer.setWidthFull();
        imageContainer.getStyle()
                .set("width", "100%")
                .set("height", "250px") // Further reduced to show content immediately
                .set("overflow", "hidden")
                .set("position", "relative")
                .set("flex-shrink", "0"); // Prevent shrinking

        String imageUrl = ImageUtils.getEventImageUrlLarge(event);
        
        if (imageUrl != null && !imageUrl.isBlank()) {
            Image image = new Image(imageUrl, event.getTitre());
            image.setWidth("100%");
            image.setHeight("100%");
            image.getStyle()
                    .set("image-rendering", "high-quality")
                    .set("image-rendering", "-webkit-optimize-contrast")
                    .set("object-fit", "cover")
                    .set("display", "block");
            imageContainer.add(image);
        } else {
            imageContainer.getStyle()
                    .set("background", "linear-gradient(45deg, #405de6, #5851db, #833ab4, #c13584, #e1306c, #fd1d1d)")
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("justify-content", "center");
            
            Div placeholderText = new Div();
            placeholderText.setText("📅 " + event.getTitre());
            placeholderText.getStyle()
                    .set("color", "white")
                    .set("font-size", "2.5rem")
                    .set("font-weight", "800")
                    .set("font-family", "'Poppins', sans-serif")
                    .set("text-shadow", "0 4px 20px rgba(0,0,0,0.4)");
            imageContainer.add(placeholderText);
        }
        mainCard.add(imageContainer);

        // Content section - ensure it's visible and properly positioned
        VerticalLayout contentSection = new VerticalLayout();
        contentSection.setPadding(true);
        contentSection.setSpacing(true);
        contentSection.setWidthFull();
        contentSection.getStyle()
                .set("padding", "2rem") // Reduced padding
                .set("width", "100%")
                .set("box-sizing", "border-box")
                .set("min-height", "200px") // Ensure minimum height
                .set("background", "white") // Ensure white background
                .set("position", "relative") // Ensure proper positioning
                .set("z-index", "1"); // Ensure it's above other elements

        // Title with visible gradient text
        H1 title = new H1(event.getTitre() != null ? event.getTitre() : "Événement");
        title.getStyle()
                .set("font-size", "clamp(2rem, 4vw, 3rem)")
                .set("font-weight", "800")
                .set("margin", "0 0 1.5rem 0")
                .set("line-height", "1.2")
                .set("display", "block")
                .set("width", "100%")
                .set("color", "#667eea"); // Primary color as fallback
        
        // Try to apply gradient, but ensure text is always visible
        title.getElement().getStyle().set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)");
        title.getElement().getStyle().set("-webkit-background-clip", "text");
        title.getElement().getStyle().set("-webkit-text-fill-color", "transparent");
        title.getElement().getStyle().set("background-clip", "text");

        // Main info cards row
        HorizontalLayout mainInfoCards = new HorizontalLayout();
        mainInfoCards.setSpacing(true);
        mainInfoCards.setWidthFull();
        mainInfoCards.getStyle()
                .set("flex-wrap", "wrap")
                .set("margin-top", "1rem")
                .set("margin-bottom", "1rem");

        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("fr", "MA"));
        String price = nf.format(event.getPrixUnitaire());

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.FRANCE);
        String dateDebut = event.getDateDebut() != null ? event.getDateDebut().format(dateFormatter) : "N/A";
        String dateFin = event.getDateFin() != null ? event.getDateFin().format(dateFormatter) : "N/A";

        // Category card
        VerticalLayout categoryCard = createInfoCard("🎭 Catégorie", 
                event.getCategorie() != null ? event.getCategorie().getLabel() : "N/A");
        // Location card
        VerticalLayout locationCard = createInfoCard("📍 Lieu", event.getLieu() + ", " + event.getVille());
        // Date card
        VerticalLayout dateCard = createInfoCard("📅 Date de début", dateDebut);
        // End date card
        VerticalLayout endDateCard = createInfoCard("📅 Date de fin", dateFin);
        // Price card
        VerticalLayout priceCard = createInfoCard("💰 Prix unitaire", price);

        mainInfoCards.add(categoryCard, locationCard, dateCard, endDateCard, priceCard);

        // Additional info cards row
        HorizontalLayout additionalInfoCards = new HorizontalLayout();
        additionalInfoCards.setSpacing(true);
        additionalInfoCards.setWidthFull();
        additionalInfoCards.getStyle()
                .set("flex-wrap", "wrap")
                .set("margin-top", "1rem")
                .set("margin-bottom", "1rem");

        // Capacity card
        VerticalLayout capacityCard = createInfoCard("👥 Capacité maximale", 
                event.getCapaciteMax() != null ? event.getCapaciteMax().toString() + " places" : "N/A");
        // Remaining places card
        VerticalLayout remainingCard = createInfoCard("🎫 Places restantes", 
                event.getPlacesRestantes() != null ? event.getPlacesRestantes().toString() + " places" : "N/A");
        // Status card
        VerticalLayout statusCard = createInfoCard("📊 Statut", 
                event.getStatut() != null ? event.getStatut().toString() : "N/A");
        // Organizer card
        VerticalLayout organizerCard = createInfoCard("👤 Organisateur", 
                event.getOrganisateur() != null ? 
                    event.getOrganisateur().getPrenom() + " " + event.getOrganisateur().getNom() : "N/A");

        additionalInfoCards.add(capacityCard, remainingCard, statusCard, organizerCard);

        // Description section - Instagram style
        VerticalLayout descriptionSection = new VerticalLayout();
        descriptionSection.setPadding(true);
        descriptionSection.setSpacing(false);
        descriptionSection.getStyle()
                .set("background", "#fafafa")
                .set("border-radius", "16px")
                .set("padding", "2rem")
                .set("margin", "2rem 0")
                .set("border", "1px solid rgba(0,0,0,0.08)")
                .set("box-shadow", "0 2px 8px rgba(0, 0, 0, 0.08)");

        Div descriptionTitle = new Div();
        descriptionTitle.setText("📝 Description");
        descriptionTitle.getStyle()
                .set("font-size", "1.5rem")
                .set("font-weight", "700")
                .set("color", "#1e293b")
                .set("margin-bottom", "1rem");

        Paragraph description = new Paragraph(
                event.getDescription() != null && !event.getDescription().isBlank() 
                    ? event.getDescription() 
                    : "Aucune description disponible pour cet événement.");
        description.getStyle()
                .set("font-size", "1.125rem")
                .set("color", "#475569")
                .set("line-height", "1.8")
                .set("margin", "0")
                .set("white-space", "pre-wrap");

        descriptionSection.add(descriptionTitle, description);

        // Action buttons
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setWidthFull();
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        actions.getStyle().set("margin-top", "2rem");

        Button reserve = new Button("🎫 Réserver maintenant",
                e -> UI.getCurrent().navigate("event/" + event.getId() + "/reserve"));
        reserve.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        reserve.getStyle()
                .set("background", "linear-gradient(45deg, #405de6, #5851db, #833ab4, #c13584, #e1306c, #fd1d1d)")
                .set("border", "none")
                .set("border-radius", "12px")
                .set("padding", "16px 40px")
                .set("font-weight", "700")
                .set("font-size", "1.1rem")
                .set("color", "white")
                .set("box-shadow", "0 8px 32px rgba(102, 126, 234, 0.4)")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("min-width", "240px")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.5px");
        reserve.getElement().addEventListener("mouseenter", e -> {
            reserve.getStyle().set("transform", "translateY(-4px) scale(1.05)");
            reserve.getStyle().set("box-shadow", "0 12px 48px rgba(102, 126, 234, 0.6)");
        });
        reserve.getElement().addEventListener("mouseleave", e -> {
            reserve.getStyle().set("transform", "translateY(0) scale(1)");
            reserve.getStyle().set("box-shadow", "0 8px 32px rgba(102, 126, 234, 0.4)");
        });

        Button back = new Button("← Retour aux événements",
                e -> UI.getCurrent().navigate("events"));
        back.getStyle()
                .set("background", "white")
                .set("color", "#64748b")
                .set("border", "2px solid #e2e8f0")
                .set("border-radius", "0.75rem")
                .set("padding", "1.125rem 2.5rem")
                .set("font-weight", "600")
                .set("transition", "all 0.3s ease")
                .set("min-width", "220px");
        back.getElement().addEventListener("mouseenter", e -> {
            back.getStyle().set("border-color", "#667eea");
            back.getStyle().set("color", "#667eea");
            back.getStyle().set("transform", "translateY(-2px)");
        });
        back.getElement().addEventListener("mouseleave", e -> {
            back.getStyle().set("border-color", "#e2e8f0");
            back.getStyle().set("color", "#64748b");
            back.getStyle().set("transform", "translateY(0)");
        });

        actions.add(reserve, back);

        // Add all content to contentSection - in order
        // Add title first to ensure it's visible
        contentSection.add(title);
        
        // Add info cards
        contentSection.add(mainInfoCards);
        contentSection.add(additionalInfoCards);
        
        // Add description
        contentSection.add(descriptionSection);
        
        // Add action buttons
        contentSection.add(actions);
        
        // Ensure contentSection is properly added to mainCard
        mainCard.add(contentSection);
        
        // Add mainCard to the main layout
        add(mainCard);
    }

    private VerticalLayout createInfoCard(String label, String value) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(false);
        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "16px")
                .set("padding", "1.5rem")
                .set("flex", "1")
                .set("min-width", "180px")
                .set("max-width", "250px")
                .set("border", "1px solid rgba(0,0,0,0.08)")
                .set("box-shadow", "0 2px 8px rgba(0, 0, 0, 0.1)")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)");

        Div labelDiv = new Div();
        labelDiv.setText(label);
        labelDiv.getStyle()
                .set("font-size", "0.875rem")
                .set("color", "#64748b")
                .set("font-weight", "500")
                .set("margin-bottom", "0.75rem")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.05em");

        Div valueDiv = new Div();
        valueDiv.setText(value);
        valueDiv.getStyle()
                .set("font-size", "1.125rem")
                .set("color", "#1e293b")
                .set("font-weight", "600")
                .set("word-wrap", "break-word")
                .set("line-height", "1.5");

        card.add(labelDiv, valueDiv);
        
        // Hover effect - Instagram style
        card.getElement().addEventListener("mouseenter", e -> {
            card.getStyle().set("transform", "translateY(-8px) scale(1.02)");
            card.getStyle().set("box-shadow", "0 8px 32px rgba(0, 0, 0, 0.16)");
            card.getStyle().set("border-color", "rgba(102, 126, 234, 0.3)");
        });
        card.getElement().addEventListener("mouseleave", e -> {
            card.getStyle().set("transform", "translateY(0) scale(1)");
            card.getStyle().set("box-shadow", "0 2px 8px rgba(0, 0, 0, 0.1)");
            card.getStyle().set("border-color", "rgba(0,0,0,0.08)");
        });
        
        return card;
    }
}
