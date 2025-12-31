package com.asmaa.views;

import com.asmaa.entities.Event;
import com.asmaa.services.EventService;
import com.asmaa.services.UserService;
import com.asmaa.utils.ImageUtils;
import com.asmaa.utils.StyleConstants;
import com.asmaa.utils.StyleUtils;
import com.asmaa.views.components.NavigationBar;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Route("")  // Route racine : "/"
@AnonymousAllowed
public class HomeView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final UserService userService;

    public HomeView(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // If user is authenticated, redirect to events page
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal().toString())) {
            event.rerouteTo("events");
            return;
        }
        // If not authenticated, show home page
        buildHomePage();
    }

    private void buildHomePage() {
        removeAll();
        addClassName("fade-in-up");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle()
                .set("background", StyleConstants.GRADIENT_PRIMARY)
                .set("background-image", createBackgroundImageLayers())
                .set("font-family", StyleConstants.FONT_FAMILY_PRIMARY)
                .set("color", StyleConstants.COLOR_ULTRA_LIGHT_BLUE)
                .set("position", "relative")
                .set("min-height", "100vh");
        
        // Add animated background effects
        Div animatedBg = new Div();
        animatedBg.getStyle()
                .set("position", "fixed")
                .set("top", "0")
                .set("left", "0")
                .set("width", "100%")
                .set("height", "100%")
                .set("z-index", "-1")
                .set("pointer-events", "none")
                .set("background", 
                    "radial-gradient(ellipse at top, rgba(100, 200, 255, 0.1) 0%, transparent 50%), " +
                    "radial-gradient(ellipse at bottom, rgba(70, 130, 180, 0.15) 0%, transparent 50%), " +
                    "linear-gradient(180deg, rgba(10, 14, 39, 0.9) 0%, rgba(26, 31, 58, 0.95) 50%, rgba(30, 58, 95, 0.9) 100%)")
                .set("animation", "fadeInOut 8s ease-in-out infinite");

        // Add CSS animation for background
        getElement().executeJs(
            "const style = document.createElement('style');" +
            "style.textContent = '@keyframes fadeInOut { 0%, 100% { opacity: 1; } 50% { opacity: 0.8; } } " +
            "@keyframes float { 0%, 100% { transform: translateY(0px); } 50% { transform: translateY(-20px); } } " +
            ".star { position: absolute; background: white; border-radius: 50%; animation: twinkle 3s ease-in-out infinite; } " +
            "@keyframes twinkle { 0%, 100% { opacity: 0.3; transform: scale(1); } 50% { opacity: 1; transform: scale(1.2); } }';" +
            "document.head.appendChild(style);"
        );
        
        add(animatedBg);

        // Navigation Bar - Similar to events.ma
        NavigationBar navBar = new NavigationBar(userService);
        navBar.getStyle().set("flex-shrink", "0");
        add(navBar);

        // Ultra Compact Hero Section - Minimal height
        Div heroSection = new Div();
        heroSection.getStyle()
                .set("background", "linear-gradient(180deg, rgba(10, 14, 39, 0.3) 0%, rgba(26, 31, 58, 0.4) 50%, rgba(30, 58, 95, 0.3) 100%)")
                .set("color", "#e8f4f8")
                .set("padding", "4px 0.5rem 3px 0.5rem")
                .set("text-align", "center")
                .set("position", "relative")
                .set("overflow", "hidden")
                .set("margin", "0")
                .set("flex-shrink", "0")
                .set("max-height", "18vh")
                .set("height", "auto")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("justify-content", "center")
                .set("align-items", "center")
                .set("backdrop-filter", "blur(2px)");

        // Animated background elements
        Div bgPattern = new Div();
        bgPattern.getStyle()
                .set("position", "absolute")
                .set("top", "0")
                .set("left", "0")
                .set("right", "0")
                .set("bottom", "0")
                .set("opacity", "0.1")
                .set("background-image", "radial-gradient(circle at 2px 2px, white 1px, transparent 0)")
                .set("background-size", "40px 40px");
        heroSection.add(bgPattern);

        // Main content container
        VerticalLayout heroContent = new VerticalLayout();
        heroContent.setPadding(false);
        heroContent.setSpacing(false);
        heroContent.setAlignItems(Alignment.CENTER);
        heroContent.getStyle()
                .set("position", "relative")
                .set("z-index", "1")
                .set("max-width", "900px")
                .set("width", "100%");

        // Main Title - Ultra Compact
        H1 title = new H1("EventFlow");
        title.getStyle()
                .set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc, #a8d5ff, #c4e3ff, #e8f4f8)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("font-size", "clamp(1rem, 2.5vw, 1.5rem)")
                .set("font-weight", "900")
                .set("font-family", "'Poppins', sans-serif")
                .set("text-align", "center")
                .set("margin", "0 0 0.1rem 0")
                .set("padding", "0")
                .set("text-shadow", "0 0 40px rgba(100, 200, 255, 0.6), 0 0 80px rgba(100, 200, 255, 0.4)")
                .set("letter-spacing", "-0.04em")
                .set("line-height", "1")
                .set("filter", "drop-shadow(0 0 20px rgba(100, 200, 255, 0.5))");

        // Subtitle - Ultra Compact
        Paragraph subtitle = new Paragraph(
                "Plateforme moderne pour la gestion et la réservation d'événements"
        );
        subtitle.getStyle()
                .set("font-size", "clamp(0.65rem, 1vw, 0.75rem)")
                .set("max-width", "700px")
                .set("text-align", "center")
                .set("margin", "0 auto 0.15rem auto")
                .set("padding", "0")
                .set("opacity", "0.95")
                .set("line-height", "1.1")
                .set("font-weight", "400")
                .set("color", "#c4e3ff")
                .set("text-shadow", "0 2px 10px rgba(100, 200, 255, 0.4), 0 0 20px rgba(100, 200, 255, 0.2)");

        heroContent.add(title, subtitle);

        // Professional Action Buttons
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.setSpacing(true);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        buttonLayout.getStyle()
                .set("margin-top", "0.15rem")
                .set("flex-wrap", "wrap")
                .set("gap", "0.3rem")
                .set("margin-bottom", "0")
                .set("padding", "0");

        // Primary CTA Button - Ultra Compact
        Button viewEventsBtn = new Button("Explorer les Événements", 
                new Icon(VaadinIcon.CALENDAR));
        viewEventsBtn.getStyle()
                .set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc, #a8d5ff)")
                .set("color", "#0a0e27")
                .set("border-radius", "8px")
                .set("padding", "6px 16px")
                .set("font-weight", "700")
                .set("font-size", "0.75rem")
                .set("box-shadow", "0 8px 32px rgba(100, 200, 255, 0.5), 0 0 40px rgba(100, 200, 255, 0.3), inset 0 0 20px rgba(255, 255, 255, 0.2)")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("border", "2px solid rgba(100, 200, 255, 0.5)")
                .set("cursor", "pointer")
                .set("letter-spacing", "0.5px")
                .set("text-transform", "uppercase")
                .set("min-width", "160px");
        viewEventsBtn.addClickListener(e -> UI.getCurrent().navigate("events"));
        viewEventsBtn.getElement().addEventListener("mouseenter", e -> {
            viewEventsBtn.getStyle().set("transform", "translateY(-4px) scale(1.05)");
            viewEventsBtn.getStyle().set("box-shadow", "0 12px 48px rgba(100, 200, 255, 0.7), 0 0 60px rgba(100, 200, 255, 0.5), inset 0 0 30px rgba(255, 255, 255, 0.3)");
            viewEventsBtn.getStyle().set("background", "linear-gradient(135deg, #8ec5fc, #a8d5ff, #c4e3ff)");
        });
        viewEventsBtn.getElement().addEventListener("mouseleave", e -> {
            viewEventsBtn.getStyle().set("transform", "translateY(0) scale(1)");
            viewEventsBtn.getStyle().set("box-shadow", "0 8px 32px rgba(100, 200, 255, 0.5), 0 0 40px rgba(100, 200, 255, 0.3), inset 0 0 20px rgba(255, 255, 255, 0.2)");
            viewEventsBtn.getStyle().set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc, #a8d5ff)");
        });

        // Secondary Button - Ultra Compact
        Button loginBtn = new Button("Se Connecter", new Icon(VaadinIcon.SIGN_IN));
        loginBtn.getStyle()
                .set("background", "rgba(255,255,255,0.15)")
                .set("color", "white")
                .set("border", "2px solid rgba(255,255,255,0.6)")
                .set("border-radius", "8px")
                .set("padding", "6px 16px")
                .set("font-weight", "600")
                .set("font-size", "0.75rem")
                .set("backdrop-filter", "blur(12px)")
                .set("-webkit-backdrop-filter", "blur(12px)")
                .set("transition", "all 0.3s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("cursor", "pointer")
                .set("letter-spacing", "0.01em")
                .set("min-width", "140px");
        loginBtn.addClickListener(e -> UI.getCurrent().navigate("login"));
        loginBtn.getElement().addEventListener("mouseenter", e -> {
            loginBtn.getStyle().set("background", "white");
            loginBtn.getStyle().set("color", "#667eea");
            loginBtn.getStyle().set("border-color", "white");
            loginBtn.getStyle().set("transform", "translateY(-4px) scale(1.02)");
            loginBtn.getStyle().set("box-shadow", "0 10px 30px rgba(0,0,0,0.2)");
        });
        loginBtn.getElement().addEventListener("mouseleave", e -> {
            loginBtn.getStyle().set("background", "rgba(255,255,255,0.15)");
            loginBtn.getStyle().set("color", "white");
            loginBtn.getStyle().set("border-color", "rgba(255,255,255,0.6)");
            loginBtn.getStyle().set("transform", "translateY(0) scale(1)");
            loginBtn.getStyle().set("box-shadow", "none");
        });

        // Tertiary Button - Ultra Compact
        Button registerBtn = new Button("Créer un compte", new Icon(VaadinIcon.USER));
        registerBtn.getStyle()
                .set("background", "transparent")
                .set("color", "#f7dc6f")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "6px 16px")
                .set("font-weight", "600")
                .set("font-size", "0.75rem")
                .set("text-decoration", "underline")
                .set("text-underline-offset", "2px")
                .set("text-decoration-thickness", "2px")
                .set("text-decoration-color", "#f4d03f")
                .set("transition", "all 0.3s ease")
                .set("cursor", "pointer")
                .set("opacity", "0.9")
                .set("min-width", "140px");
        registerBtn.addClickListener(e -> UI.getCurrent().navigate("register"));
        registerBtn.getElement().addEventListener("mouseenter", e -> {
            registerBtn.getStyle().set("opacity", "1");
            registerBtn.getStyle().set("color", "#f4d03f");
            registerBtn.getStyle().set("transform", "translateY(-2px)");
        });
        registerBtn.getElement().addEventListener("mouseleave", e -> {
            registerBtn.getStyle().set("opacity", "0.9");
            registerBtn.getStyle().set("color", "#f7dc6f");
            registerBtn.getStyle().set("transform", "translateY(0)");
        });

        buttonLayout.add(viewEventsBtn, loginBtn, registerBtn);
        heroContent.add(buttonLayout);
        heroSection.add(heroContent);

        // Events List Section - Ultra Compact - Takes remaining space
        VerticalLayout eventsSection = new VerticalLayout();
        eventsSection.setWidthFull();
        eventsSection.setPadding(false);
        eventsSection.setSpacing(false);
        eventsSection.getStyle()
                .set("background", "linear-gradient(180deg, rgba(10, 14, 39, 0.6) 0%, rgba(26, 31, 58, 0.7) 50%, rgba(30, 58, 95, 0.6) 100%)")
                .set("padding", "6px 0.5rem")
                .set("margin-top", "0")
                .set("max-width", "1200px")
                .set("margin-left", "auto")
                .set("margin-right", "auto")
                .set("backdrop-filter", "blur(5px)")
                .set("border-radius", "12px")
                .set("border", "1px solid rgba(100, 200, 255, 0.2)")
                .set("box-shadow", "0 8px 32px rgba(0, 0, 0, 0.3), inset 0 0 40px rgba(100, 200, 255, 0.1)")
                .set("flex", "1 1 auto")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("min-height", "0")
                .set("max-height", "calc(100vh - 100px)")
                .set("height", "calc(100vh - 100px)")
                .set("min-height", "0")
                .set("flex", "1 1 0");

        // Section Title - Ultra Compact
        H2 sectionTitle = new H2("🎭 Événements Disponibles");
        sectionTitle.getStyle()
                .set("color", "#a8d5ff")
                .set("font-size", "0.9rem")
                .set("font-weight", "800")
                .set("margin-bottom", "0.1rem")
                .set("margin-top", "0")
                .set("text-align", "center")
                .set("text-shadow", "0 0 20px rgba(100, 200, 255, 0.6), 0 0 40px rgba(100, 200, 255, 0.4)")
                .set("flex-shrink", "0")
                .set("padding", "0")
                .set("line-height", "1");
        eventsSection.add(sectionTitle);

        // Get available events
        var availableEvents = eventService.getAvailableEvents();
        
        if (!availableEvents.isEmpty()) {
            // Container for events list - horizontal scroll
            HorizontalLayout eventsList = new HorizontalLayout();
            eventsList.setPadding(false);
            eventsList.setSpacing(true);
            eventsList.setWidthFull();
            eventsList.getStyle()
                    .set("overflow-x", "auto")
                    .set("overflow-y", "hidden")
                    .set("flex-wrap", "nowrap")
                    .set("gap", "0.4rem")
                    .set("padding", "0.1rem")
                    .set("flex", "1 1 auto")
                    .set("min-height", "0")
                    .set("max-height", "100%")
                    .set("align-items", "stretch");
            
            // Limit to first 3 events to fit on screen
            int maxEvents = Math.min(availableEvents.size(), 3);
            for (int i = 0; i < maxEvents; i++) {
                VerticalLayout eventCard = createEventCard(availableEvents.get(i));
                eventCard.getStyle()
                        .set("min-width", "180px")
                        .set("max-width", "180px")
                        .set("flex-shrink", "0")
                        .set("height", "100%")
                        .set("max-height", "100%");
                eventsList.add(eventCard);
            }
            
            eventsSection.add(eventsList);
        } else {
            // No events message
            Div noEventsMsg = new Div();
            noEventsMsg.setText("Aucun événement disponible pour le moment");
            noEventsMsg.getStyle()
                    .set("text-align", "center")
                    .set("color", "#f7dc6f")
                    .set("font-size", "1rem")
                    .set("padding", "1rem")
                    .set("opacity", "0.7");
            eventsSection.add(noEventsMsg);
        }

        // Add all components - only hero and events
        add(heroSection, eventsSection);
    }

    private VerticalLayout createFeatureCard(FeatureData feature) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(true);
        card.setAlignItems(Alignment.CENTER);
        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "24px")
                .set("padding", "32px 28px")
                .set("box-shadow", "0 4px 16px rgba(0, 0, 0, 0.12)")
                .set("min-width", "300px")
                .set("flex", "1")
                .set("max-width", "340px")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("border", "1px solid rgba(0,0,0,0.08)")
                .set("height", "100%")
                .set("cursor", "pointer")
                .set("position", "relative")
                .set("overflow", "hidden");

        // Top accent bar - Golden gradient
        Div accentBar = new Div();
        accentBar.getStyle()
                .set("position", "absolute")
                .set("top", "0")
                .set("left", "0")
                .set("right", "0")
                .set("height", "4px")
                .set("background", "linear-gradient(135deg, #f4d03f, #f7dc6f, #d4af37)")
                .set("transform", "scaleX(0)")
                .set("transform-origin", "left")
                .set("transition", "transform 0.4s cubic-bezier(0.4, 0, 0.2, 1)");
        card.add(accentBar);

        // Icon - Golden gradient
        Icon icon = new Icon(feature.icon);
        icon.getStyle()
                .set("font-size", "3.5rem")
                .set("background", "linear-gradient(135deg, #f4d03f, #f7dc6f, #d4af37)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("margin-bottom", "1.5rem")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)");
        card.add(icon);

        // Title
        H3 title = new H3(feature.title);
        title.getStyle()
                .set("font-size", "1.25rem")
                .set("font-weight", "600")
                .set("color", "#1e293b")
                .set("margin", "0 0 0.75rem 0")
                .set("text-align", "center")
                .set("line-height", "1.4");

        // Description
        Paragraph description = new Paragraph(feature.description);
        description.getStyle()
                .set("font-size", "1rem")
                .set("color", "#666666")
                .set("margin", "0")
                .set("text-align", "center")
                .set("line-height", "1.7");

        card.add(title, description);

        // Hover effects - Golden luxury style
        card.getElement().addEventListener("mouseenter", e -> {
            card.getStyle().set("transform", "translateY(-12px) scale(1.02)");
            card.getStyle().set("box-shadow", "0 12px 48px rgba(244, 208, 63, 0.3)");
            card.getStyle().set("border-color", "rgba(244, 208, 63, 0.5)");
            icon.getStyle().set("transform", "scale(1.15) rotate(5deg)");
            accentBar.getStyle().set("transform", "scaleX(1)");
        });
        card.getElement().addEventListener("mouseleave", e -> {
            card.getStyle().set("transform", "translateY(0) scale(1)");
            card.getStyle().set("box-shadow", "0 4px 16px rgba(244, 208, 63, 0.15)");
            card.getStyle().set("border-color", "rgba(244, 208, 63, 0.2)");
            icon.getStyle().set("transform", "scale(1) rotate(0deg)");
            accentBar.getStyle().set("transform", "scaleX(0)");
        });

        return card;
    }

    // Helper class for feature data
    private static class FeatureData {
        final VaadinIcon icon;
        final String title;
        final String description;

        FeatureData(VaadinIcon icon, String title, String description) {
            this.icon = icon;
            this.title = title;
            this.description = description;
        }
    }
    
    // Create compact event card for list
    private VerticalLayout createEventCard(Event event) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(false);
        card.setAlignItems(Alignment.CENTER);
        card.getStyle()
                .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.15) 0%, rgba(70, 130, 180, 0.1) 100%)")
                .set("border-radius", "8px")
                .set("padding", "0.4rem")
                .set("border", "1px solid rgba(100, 200, 255, 0.3)")
                .set("box-shadow", "0 4px 16px rgba(0, 0, 0, 0.3), 0 0 20px rgba(100, 200, 255, 0.2)")
                .set("transition", "all 0.3s ease")
                .set("cursor", "pointer")
                .set("backdrop-filter", "blur(10px)")
                .set("height", "100%")
                .set("max-height", "100%")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("justify-content", "space-between");
        
        // Hover effect
        card.getElement().addEventListener("mouseenter", e -> {
            card.getStyle()
                    .set("transform", "translateY(-5px)")
                    .set("border-color", "rgba(100, 200, 255, 0.6)")
                    .set("box-shadow", "0 8px 24px rgba(100, 200, 255, 0.4), 0 0 40px rgba(100, 200, 255, 0.3)");
        });
        card.getElement().addEventListener("mouseleave", e -> {
            card.getStyle()
                    .set("transform", "translateY(0)")
                    .set("border-color", "rgba(100, 200, 255, 0.3)")
                    .set("box-shadow", "0 4px 16px rgba(0, 0, 0, 0.3), 0 0 20px rgba(100, 200, 255, 0.2)");
        });
        
        // Event Image - Larger and clearer
        Div imageContainer = new Div();
        imageContainer.setWidth("100%");
        imageContainer.setHeight("140px"); // Increased from 50px for better visibility
        imageContainer.getStyle()
                .set("border-radius", "8px")
                .set("overflow", "hidden")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("margin-bottom", "0.3rem")
                .set("flex-shrink", "0");
        
        // Request higher resolution images for better clarity
        String imageUrl = ImageUtils.getEventImageUrl(event, 800, 600);
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Image image = new Image(imageUrl, event.getTitre());
            image.setWidth("100%");
            image.setHeight("100%");
            image.getStyle()
                    .set("object-fit", "cover")
                    .set("display", "block")
                    .set("image-rendering", "high-quality") // Better image rendering
                    .set("image-rendering", "-webkit-optimize-contrast"); // WebKit optimization
            imageContainer.add(image);
        } else {
            Div placeholder = new Div();
            placeholder.setWidthFull();
            placeholder.setHeightFull();
            placeholder.getStyle()
                    .set("display", "flex")
                    .set("align-items", "center")
                    .set("justify-content", "center")
                    .set("color", "white")
                    .set("font-size", "0.9rem")
                    .set("font-weight", "700")
                    .set("text-align", "center")
                    .set("padding", "0.5rem");
            placeholder.setText(event.getTitre().length() > 25 
                    ? event.getTitre().substring(0, 25) + "..." 
                    : event.getTitre());
            imageContainer.add(placeholder);
        }
        
        // Event Title - Ultra Compact
        H3 title = new H3(event.getTitre());
        title.getStyle()
                .set("color", "#a8d5ff")
                .set("font-size", "0.7rem")
                .set("font-weight", "700")
                .set("margin", "0 0 0.05rem 0")
                .set("padding", "0")
                .set("line-height", "1")
                .set("text-align", "center")
                .set("text-shadow", "0 0 10px rgba(100, 200, 255, 0.5)")
                .set("flex-shrink", "0")
                .set("overflow", "hidden")
                .set("text-overflow", "ellipsis")
                .set("white-space", "nowrap");
        
        // Price - Ultra Compact
        Span price = new Span("💰 " + event.getPrixUnitaire() + " DH");
        price.getStyle()
                .set("color", "#f4d03f")
                .set("font-size", "0.7rem")
                .set("font-weight", "700")
                .set("margin", "0.05rem 0")
                .set("flex-shrink", "0");
        
        // Details Button - Ultra Compact
        Button detailsButton = new Button("Détails", new Icon(VaadinIcon.ARROW_RIGHT));
        detailsButton.getStyle()
                .set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc)")
                .set("color", "#0a0e27")
                .set("border", "2px solid rgba(100, 200, 255, 0.5)")
                .set("border-radius", "6px")
                .set("padding", "2px 8px")
                .set("font-weight", "700")
                .set("font-size", "0.65rem")
                .set("cursor", "pointer")
                .set("transition", "all 0.3s ease")
                .set("width", "100%")
                .set("margin-top", "auto")
                .set("flex-shrink", "0");
        
        detailsButton.addClickListener(e -> UI.getCurrent().navigate("event/" + event.getId()));
        
        card.add(imageContainer, title, price, detailsButton);
        
        return card;
    }
    
    /**
     * Creates the background image layers string for the main layout.
     * 
     * @return The CSS background-image value with multiple layers
     */
    private String createBackgroundImageLayers() {
        return "radial-gradient(circle at 80% 20%, rgba(100, 200, 255, 0.15) 0%, transparent 50%), " +
               "radial-gradient(circle at 20% 80%, rgba(70, 130, 180, 0.2) 0%, transparent 50%), " +
               "radial-gradient(circle at 50% 50%, rgba(255, 215, 0, 0.1) 0%, transparent 70%), " +
               createStarsPattern();
    }
    
    /**
     * Creates the stars pattern SVG for the background.
     * 
     * @return The SVG data URL string
     */
    private String createStarsPattern() {
        return "url('data:image/svg+xml;utf8,<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"100\" height=\"100\">" +
               "<circle cx=\"20\" cy=\"20\" r=\"1\" fill=\"white\" opacity=\"0.8\"/>" +
               "<circle cx=\"80\" cy=\"30\" r=\"0.8\" fill=\"white\" opacity=\"0.6\"/>" +
               "<circle cx=\"40\" cy=\"60\" r=\"1.2\" fill=\"white\" opacity=\"0.7\"/>" +
               "<circle cx=\"90\" cy=\"70\" r=\"0.9\" fill=\"white\" opacity=\"0.5\"/>" +
               "<circle cx=\"15\" cy=\"85\" r=\"1.1\" fill=\"white\" opacity=\"0.9\"/>" +
               "<circle cx=\"60\" cy=\"15\" r=\"0.7\" fill=\"white\" opacity=\"0.6\"/>" +
               "<circle cx=\"75\" cy=\"90\" r=\"1\" fill=\"white\" opacity=\"0.8\"/>" +
               "<circle cx=\"30\" cy=\"40\" r=\"0.8\" fill=\"white\" opacity=\"0.7\"/></svg>')";
    }
}
