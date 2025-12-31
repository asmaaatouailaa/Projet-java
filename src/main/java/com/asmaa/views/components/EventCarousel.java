package com.asmaa.views.components;

import com.asmaa.entities.Event;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.List;

public class EventCarousel extends VerticalLayout {
    
    private final HorizontalLayout cardsContainer;
    private final Button prevButton;
    private final Button nextButton;
    private int currentScrollPosition = 0;
    private static final int SCROLL_AMOUNT = 450; // Width of card + gap
    
    public EventCarousel(List<Event> events, String title) {
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        
        // Title section
        Div titleDiv = new Div();
        titleDiv.setText(title);
        titleDiv.getStyle()
                .set("font-size", "2rem")
                .set("font-weight", "800")
                .set("color", "#ffffff")
                .set("margin-bottom", "2rem")
                .set("padding-left", "1rem");
        
        // Cards container with horizontal scroll
        cardsContainer = new HorizontalLayout();
        cardsContainer.setSpacing(true);
        cardsContainer.setPadding(true);
        cardsContainer.setWidthFull();
        cardsContainer.getStyle()
                .set("overflow-x", "auto")
                .set("overflow-y", "hidden")
                .set("scroll-behavior", "smooth")
                .set("scrollbar-width", "none") // Firefox
                .set("-ms-overflow-style", "none") // IE/Edge
                .set("padding", "1rem")
                .set("gap", "1.5rem");
        
        // Hide scrollbar for Chrome/Safari
        cardsContainer.getElement().executeJs(
            "this.style.setProperty('scrollbar-width', 'none');" +
            "this.style.setProperty('-ms-overflow-style', 'none');" +
            "const style = document.createElement('style');" +
            "style.textContent = '::-webkit-scrollbar { display: none; }';" +
            "document.head.appendChild(style);"
        );
        
        // Add event cards
        for (Event event : events) {
            EventCard card = new EventCard(event);
            cardsContainer.add(card);
        }
        
        // Navigation buttons container
        HorizontalLayout navContainer = new HorizontalLayout();
        navContainer.setWidthFull();
        navContainer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        navContainer.setAlignItems(Alignment.CENTER);
        navContainer.getStyle()
                .set("position", "absolute")
                .set("top", "50%")
                .set("left", "0")
                .set("right", "0")
                .set("transform", "translateY(-50%)")
                .set("pointer-events", "none") // Allow clicks through
                .set("padding", "0 1rem")
                .set("z-index", "5");
        
        // Previous button
        prevButton = new Button(new Icon(VaadinIcon.ANGLE_LEFT));
        prevButton.getStyle()
                .set("background", "rgba(0, 0, 0, 0.6)")
                .set("color", "#4ade80")
                .set("border", "2px solid #4ade80")
                .set("border-radius", "50%")
                .set("width", "48px")
                .set("height", "48px")
                .set("cursor", "pointer")
                .set("pointer-events", "auto") // Enable clicks
                .set("transition", "all 0.3s ease")
                .set("z-index", "10");
        prevButton.addClickListener(e -> scrollLeft());
        prevButton.getElement().addEventListener("mouseenter", e -> {
            prevButton.getStyle()
                    .set("background", "#4ade80")
                    .set("color", "#000")
                    .set("transform", "scale(1.1)");
        });
        prevButton.getElement().addEventListener("mouseleave", e -> {
            prevButton.getStyle()
                    .set("background", "rgba(0, 0, 0, 0.6)")
                    .set("color", "#4ade80")
                    .set("transform", "scale(1)");
        });
        
        // Next button
        nextButton = new Button(new Icon(VaadinIcon.ANGLE_RIGHT));
        nextButton.getStyle()
                .set("background", "rgba(0, 0, 0, 0.6)")
                .set("color", "#4ade80")
                .set("border", "2px solid #4ade80")
                .set("border-radius", "50%")
                .set("width", "48px")
                .set("height", "48px")
                .set("cursor", "pointer")
                .set("pointer-events", "auto") // Enable clicks
                .set("transition", "all 0.3s ease")
                .set("z-index", "10");
        nextButton.addClickListener(e -> scrollRight());
        nextButton.getElement().addEventListener("mouseenter", e -> {
            nextButton.getStyle()
                    .set("background", "#4ade80")
                    .set("color", "#000")
                    .set("transform", "scale(1.1)");
        });
        nextButton.getElement().addEventListener("mouseleave", e -> {
            nextButton.getStyle()
                    .set("background", "rgba(0, 0, 0, 0.6)")
                    .set("color", "#4ade80")
                    .set("transform", "scale(1)");
        });
        
        navContainer.add(prevButton);
        navContainer.add(nextButton);
        
        // Main container
        VerticalLayout mainContainer = new VerticalLayout();
        mainContainer.setPadding(false);
        mainContainer.setSpacing(false);
        mainContainer.setWidthFull();
        mainContainer.getStyle().set("position", "relative");
        
        mainContainer.add(cardsContainer);
        mainContainer.add(navContainer);
        
        add(titleDiv, mainContainer);
        
        // Update button visibility
        updateButtonVisibility();
    }
    
    private void scrollLeft() {
        currentScrollPosition = Math.max(0, currentScrollPosition - SCROLL_AMOUNT);
        cardsContainer.getElement().executeJs(
            "this.scrollTo({ left: $0, behavior: 'smooth' })",
            currentScrollPosition
        );
        updateButtonVisibility();
    }
    
    private void scrollRight() {
        currentScrollPosition += SCROLL_AMOUNT;
        cardsContainer.getElement().executeJs(
            "this.scrollTo({ left: $0, behavior: 'smooth' })",
            currentScrollPosition
        );
        updateButtonVisibility();
    }
    
    private void updateButtonVisibility() {
        // Check if we can scroll more
        cardsContainer.getElement().executeJs(
            "return this.scrollWidth > this.clientWidth + this.scrollLeft;"
        ).then(Boolean.class, canScrollRight -> {
            nextButton.setVisible(canScrollRight);
        });
        
        prevButton.setVisible(currentScrollPosition > 0);
    }
}

