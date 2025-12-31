package com.asmaa.views.components;

import com.asmaa.entities.Event;
import com.asmaa.utils.ImageUtils;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class EventCard extends VerticalLayout {
    
    private final Event event;
    
    public EventCard(Event event) {
        this.event = event;
        setPadding(false);
        setSpacing(false);
        setWidth("400px");
        setHeight("100%");
        getStyle()
                .set("background", "linear-gradient(180deg, #e8f4f8 0%, #1a1a2e 100%)")
                .set("border-radius", "16px")
                .set("overflow", "hidden")
                .set("position", "relative")
                .set("cursor", "pointer")
                .set("box-shadow", "0 8px 24px rgba(0, 0, 0, 0.15)")
                .set("transition", "all 0.3s ease");
        
        createCardContent();
        
        // Hover effect
        getElement().addEventListener("mouseenter", e -> {
            getStyle().set("transform", "translateY(-8px) scale(1.02)");
            getStyle().set("box-shadow", "0 16px 48px rgba(0, 0, 0, 0.25)");
        });
        getElement().addEventListener("mouseleave", e -> {
            getStyle().set("transform", "translateY(0) scale(1)");
            getStyle().set("box-shadow", "0 8px 24px rgba(0, 0, 0, 0.15)");
        });
        
        // Click to navigate
        addClickListener(e -> UI.getCurrent().navigate("event/" + event.getId()));
    }
    
    private void createCardContent() {
        // Badge "WORK EVENT" or category badge
        Div badge = new Div();
        badge.setText(event.getCategorie() != null ? event.getCategorie().name() : "ÉVÉNEMENT");
        badge.getStyle()
                .set("position", "absolute")
                .set("top", "16px")
                .set("left", "16px")
                .set("background", "linear-gradient(135deg, #ff6b35, #f7931e)")
                .set("color", "#000")
                .set("padding", "6px 12px")
                .set("border-radius", "20px")
                .set("font-size", "0.75rem")
                .set("font-weight", "700")
                .set("z-index", "10")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.5px");
        add(badge);
        
        // Event Image
        Div imageContainer = new Div();
        imageContainer.setWidthFull();
        imageContainer.setHeight("280px");
        imageContainer.getStyle()
                .set("position", "relative")
                .set("overflow", "hidden")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)");
        
        // Request higher resolution for better clarity (800x600 for 280px container)
        String imageUrl = ImageUtils.getEventImageUrl(event, 800, 600);
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Image image = new Image(imageUrl, event.getTitre());
            image.setWidth("100%");
            image.setHeight("100%");
            image.getStyle()
                    .set("object-fit", "cover")
                    .set("display", "block")
                    .set("image-rendering", "high-quality")
                    .set("image-rendering", "-webkit-optimize-contrast");
            imageContainer.add(image);
        } else {
            // Placeholder with event title
            Div placeholder = new Div();
            placeholder.setWidthFull();
            placeholder.setHeightFull();
            placeholder.getStyle()
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("justify-content", "center")
                    .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                    .set("color", "white")
                    .set("font-size", "1.5rem")
                    .set("font-weight", "700")
                    .set("text-align", "center")
                    .set("padding", "2rem");
            placeholder.setText(event.getTitre());
            imageContainer.add(placeholder);
        }
        add(imageContainer);
        
        // Event Info Section (dark gradient bottom)
        VerticalLayout infoSection = new VerticalLayout();
        infoSection.setPadding(true);
        infoSection.setSpacing(false);
        infoSection.getStyle()
                .set("background", "linear-gradient(180deg, rgba(26, 26, 46, 0.95) 0%, #1a1a2e 100%)")
                .set("padding", "1.5rem")
                .set("min-height", "200px");
        
        // Event Title
        H3 title = new H3(event.getTitre());
        title.getStyle()
                .set("color", "#ffffff")
                .set("font-size", "1.75rem")
                .set("font-weight", "800")
                .set("margin", "0 0 0.5rem 0")
                .set("line-height", "1.2")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.5px");
        infoSection.add(title);
        
        // Subtitle if available
        if (event.getDescription() != null && !event.getDescription().isEmpty()) {
            Span subtitle = new Span(event.getDescription().length() > 50 
                    ? event.getDescription().substring(0, 50) + "..." 
                    : event.getDescription());
            subtitle.getStyle()
                    .set("color", "rgba(255, 255, 255, 0.7)")
                    .set("font-size", "0.9rem")
                    .set("font-style", "italic")
                    .set("margin-bottom", "1rem")
                    .set("display", "block");
            infoSection.add(subtitle);
        }
        
        // Date with colored text
        if (event.getDateDebut() != null) {
            String day = String.valueOf(event.getDateDebut().getDayOfMonth());
            String month = event.getDateDebut().getMonth().getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRENCH).toUpperCase();
            String year = String.valueOf(event.getDateDebut().getYear());
            String dateText = day + " " + month + " " + year;
            
            Div dateDiv = new Div();
            dateDiv.setText(dateText);
            dateDiv.getStyle()
                    .set("color", "#ffd700") // Yellow/Gold color
                    .set("font-size", "1.1rem")
                    .set("font-weight", "700")
                    .set("margin-bottom", "0.5rem")
                    .set("text-transform", "uppercase");
            infoSection.add(dateDiv);
        }
        
        // Location
        HorizontalLayout locationLayout = new HorizontalLayout();
        locationLayout.setSpacing(true);
        locationLayout.setAlignItems(Alignment.CENTER);
        locationLayout.getStyle().set("margin-bottom", "0.5rem");
        
        Icon locationIcon = new Icon(VaadinIcon.MAP_MARKER);
        locationIcon.getStyle()
                .set("color", "#ffffff")
                .set("font-size", "1rem");
        
        Span location = new Span(event.getLieu() != null ? event.getLieu() + " - " + event.getVille() : event.getVille());
        location.getStyle()
                .set("color", "#ffffff")
                .set("font-size", "0.95rem")
                .set("font-weight", "500");
        
        locationLayout.add(locationIcon, location);
        infoSection.add(locationLayout);
        
        // Time
        if (event.getDateDebut() != null) {
            HorizontalLayout timeLayout = new HorizontalLayout();
            timeLayout.setSpacing(true);
            timeLayout.setAlignItems(Alignment.CENTER);
            timeLayout.getStyle().set("margin-bottom", "1rem");
            
            Icon clockIcon = new Icon(VaadinIcon.CLOCK);
            clockIcon.getStyle()
                    .set("color", "#ffffff")
                    .set("font-size", "1rem");
            
            String time = event.getDateDebut().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
            Span timeSpan = new Span(time);
            timeSpan.getStyle()
                    .set("color", "#ffffff")
                    .set("font-size", "0.95rem")
                    .set("font-weight", "500");
            
            timeLayout.add(clockIcon, timeSpan);
            infoSection.add(timeLayout);
        }
        
        // Ticket Information
        Div ticketInfo = new Div();
        ticketInfo.getStyle()
                .set("margin-top", "auto")
                .set("padding-top", "1rem")
                .set("border-top", "1px solid rgba(255, 255, 255, 0.1)");
        
        Span ticketText = new Span("TICKETS SUR: events.ma");
        ticketText.getStyle()
                .set("color", "#ffffff")
                .set("font-size", "0.85rem")
                .set("font-weight", "600")
                .set("display", "block")
                .set("margin-bottom", "0.25rem");
        
        Span infoline = new Span("INFOLINE: 06 20 95 90 00");
        infoline.getStyle()
                .set("color", "rgba(255, 255, 255, 0.7)")
                .set("font-size", "0.8rem")
                .set("display", "block");
        
        ticketInfo.add(ticketText, infoline);
        infoSection.add(ticketInfo);
        
        add(infoSection);
    }
    
    public Event getEvent() {
        return event;
    }
}
