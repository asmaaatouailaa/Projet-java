package com.asmaa.views.publico;

import com.asmaa.entities.Event;
import com.asmaa.entities.enums.EventCategory;
import com.asmaa.services.EventService;
import com.asmaa.services.UserService;
import com.asmaa.utils.ImageUtils;
import com.asmaa.views.components.NavigationBar;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Route("events")
@PageTitle("Événements")
@AnonymousAllowed
public class EventListView extends VerticalLayout implements BeforeEnterObserver {

    private final EventService eventService;
    private final UserService userService;

    private final TextField searchField = new TextField();
    private final ComboBox<EventCategory> categoryFilter = new ComboBox<>("Catégorie");
    private final ComboBox<String> cityFilter = new ComboBox<>("Ville");
    private final DatePicker dateFilter = new DatePicker("Date");
    private final NumberField minPriceField = new NumberField("Prix min");
    private final NumberField maxPriceField = new NumberField("Prix max");
    private final Button searchButton = new Button("Rechercher");
    private final Button clearButton = new Button("Effacer");

    private final Grid<Event> eventGrid = new Grid<>(Event.class, false);
    
    private String pendingCategoryFilter = null;

    public EventListView(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;
        addClassName("fade-in");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle()
                .set("background", "linear-gradient(180deg, #0a0e27 0%, #1a1f3a 30%, #1e3a5f 60%, #2d4a6f 100%)")
                .set("background-image", 
                    "radial-gradient(circle at 80% 20%, rgba(100, 200, 255, 0.15) 0%, transparent 50%), " +
                    "radial-gradient(circle at 20% 80%, rgba(70, 130, 180, 0.2) 0%, transparent 50%), " +
                    "radial-gradient(circle at 50% 50%, rgba(255, 215, 0, 0.1) 0%, transparent 70%), " +
                    "url('data:image/svg+xml;utf8,<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"100\" height=\"100\"><circle cx=\"20\" cy=\"20\" r=\"1\" fill=\"white\" opacity=\"0.8\"/><circle cx=\"80\" cy=\"30\" r=\"0.8\" fill=\"white\" opacity=\"0.6\"/><circle cx=\"40\" cy=\"60\" r=\"1.2\" fill=\"white\" opacity=\"0.7\"/><circle cx=\"90\" cy=\"70\" r=\"0.9\" fill=\"white\" opacity=\"0.5\"/><circle cx=\"15\" cy=\"85\" r=\"1.1\" fill=\"white\" opacity=\"0.9\"/><circle cx=\"60\" cy=\"15\" r=\"0.7\" fill=\"white\" opacity=\"0.6\"/><circle cx=\"75\" cy=\"90\" r=\"1\" fill=\"white\" opacity=\"0.8\"/><circle cx=\"30\" cy=\"40\" r=\"0.8\" fill=\"white\" opacity=\"0.7\"/></svg>')")
                .set("min-height", "100vh")
                .set("color", "#e8f4f8")
                .set("position", "relative")
                .set("overflow-y", "visible")
                .set("display", "flex")
                .set("flex-direction", "column");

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
                    "linear-gradient(180deg, rgba(10, 14, 39, 0.9) 0%, rgba(26, 31, 58, 0.95) 50%, rgba(30, 58, 95, 0.9) 100%)");
        
        getElement().executeJs(
            "const style = document.createElement('style');" +
            "style.textContent = '@keyframes fadeInOut { 0%, 100% { opacity: 1; } 50% { opacity: 0.8; } }';" +
            "document.head.appendChild(style);" +
            "const filterStyle = document.createElement('style');" +
            "filterStyle.textContent = `" +
            "vaadin-text-field input { color: #ffffff !important; font-size: 1rem !important; font-weight: 500 !important; }" +
            "vaadin-text-field::part(input-field) { background: rgba(10, 14, 39, 0.8) !important; }" +
            "vaadin-text-field::part(label) { color: #a8d5ff !important; font-size: 0.9rem !important; font-weight: 600 !important; }" +
            "vaadin-combo-box input { color: #ffffff !important; font-size: 1rem !important; font-weight: 500 !important; }" +
            "vaadin-combo-box::part(input-field) { background: rgba(10, 14, 39, 0.8) !important; }" +
            "vaadin-combo-box::part(label) { color: #a8d5ff !important; font-size: 0.9rem !important; font-weight: 600 !important; }" +
            "vaadin-date-picker input { color: #ffffff !important; font-size: 1rem !important; font-weight: 500 !important; }" +
            "vaadin-date-picker::part(input-field) { background: rgba(10, 14, 39, 0.8) !important; }" +
            "vaadin-date-picker::part(label) { color: #a8d5ff !important; font-size: 0.9rem !important; font-weight: 600 !important; }" +
            "vaadin-number-field input { color: #ffffff !important; font-size: 1rem !important; font-weight: 500 !important; }" +
            "vaadin-number-field::part(input-field) { background: rgba(10, 14, 39, 0.8) !important; }" +
            "vaadin-number-field::part(label) { color: #a8d5ff !important; font-size: 0.9rem !important; font-weight: 600 !important; }" +
            "vaadin-text-field::part(input-field)::placeholder { color: rgba(200, 220, 255, 0.7) !important; }" +
            "vaadin-combo-box::part(input-field)::placeholder { color: rgba(200, 220, 255, 0.7) !important; }" +
            "vaadin-date-picker::part(input-field)::placeholder { color: rgba(200, 220, 255, 0.7) !important; }" +
            "`;" +
            "document.head.appendChild(filterStyle);"
        );
        
        add(animatedBg);

        // Navigation Bar
        NavigationBar navBar = new NavigationBar(userService);
        add(navBar);

        // Enhanced header section with premium design
        VerticalLayout headerSection = new VerticalLayout();
        headerSection.setPadding(false);
        headerSection.setSpacing(false);
        headerSection.setWidthFull();
        headerSection.getStyle()
                .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.25) 0%, rgba(70, 130, 180, 0.3) 50%, rgba(100, 200, 255, 0.2) 100%)")
                .set("border-radius", "1.5rem")
                .set("padding", "1.5rem 2rem")
                .set("margin", "0.75rem auto")
                .set("max-width", "1400px")
                .set("backdrop-filter", "blur(20px)")
                .set("-webkit-backdrop-filter", "blur(20px)")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("box-shadow", "0 20px 60px rgba(0, 0, 0, 0.4), 0 0 80px rgba(100, 200, 255, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.1)")
                .set("flex-shrink", "0")
                .set("position", "relative")
                .set("overflow", "hidden");

        // Animated gradient overlay
        Div headerOverlay = new Div();
        headerOverlay.getStyle()
                .set("position", "absolute")
                .set("top", "0")
                .set("left", "0")
                .set("right", "0")
                .set("bottom", "0")
                .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.1) 0%, transparent 50%, rgba(70, 130, 180, 0.1) 100%)")
                .set("pointer-events", "none")
                .set("z-index", "0");
        headerSection.add(headerOverlay);

        H2 title = new H2("📅 Tous les Événements");
        title.getStyle()
                .set("margin", "0")
                .set("color", "#ffffff")
                .set("font-size", "clamp(1.75rem, 3.5vw, 2.5rem)")
                .set("font-weight", "900")
                .set("font-family", "'Poppins', sans-serif")
                .set("text-shadow", "0 0 30px rgba(100, 200, 255, 0.8), 0 0 60px rgba(100, 200, 255, 0.5), 0 4px 20px rgba(0, 0, 0, 0.5)")
                .set("background", "linear-gradient(135deg, #ffffff 0%, #a8d5ff 50%, #64c8ff 100%)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("position", "relative")
                .set("z-index", "1")
                .set("letter-spacing", "-0.02em");

        Paragraph subtitle = new Paragraph("Découvrez et réservez vos événements préférés");
        subtitle.getStyle()
                .set("color", "#e8f4f8")
                .set("font-size", "1rem")
                .set("margin", "0.5rem 0 0 0")
                .set("text-shadow", "0 2px 10px rgba(0, 0, 0, 0.3)")
                .set("font-weight", "500")
                .set("position", "relative")
                .set("z-index", "1")
                .set("opacity", "0.95");

        headerSection.add(title, subtitle);

        // Create filter section
        createFilters();

        // Enhanced filter card with premium design
        VerticalLayout filterCard = new VerticalLayout();
        filterCard.setPadding(true);
        filterCard.getStyle()
                .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.2) 0%, rgba(70, 130, 180, 0.15) 50%, rgba(100, 200, 255, 0.18) 100%)")
                .set("border-radius", "20px")
                .set("box-shadow", "0 16px 48px rgba(0, 0, 0, 0.4), 0 0 60px rgba(100, 200, 255, 0.25), inset 0 1px 0 rgba(255, 255, 255, 0.1)")
                .set("margin", "0.75rem auto")
                .set("max-width", "1400px")
                .set("backdrop-filter", "blur(20px)")
                .set("-webkit-backdrop-filter", "blur(20px)")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("flex-shrink", "0")
                .set("padding", "1.5rem 2rem")
                .set("position", "relative")
                .set("overflow", "visible");
        filterCard.add(createFilterLayout());

        // Horizontal circular list container (carousel) - Flexible
        circularListContainer = new VerticalLayout();
        circularListContainer.setPadding(true);
        circularListContainer.setSpacing(true);
        circularListContainer.getStyle()
                .set("background", "transparent")
                .set("padding", "1rem")
                .set("max-width", "100%")
                .set("margin", "0 auto")
                .set("width", "100%")
                .set("flex", "1")
                .set("overflow", "visible")
                .set("min-height", "auto");

        // Add components
        add(headerSection, filterCard, circularListContainer);

        // Load data from backend (will be filtered in onAttach if category parameter exists)
        refreshEvents();
    }
    
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Read category parameter from URL
        QueryParameters queryParams = event.getLocation().getQueryParameters();
        Map<String, List<String>> params = queryParams.getParameters();
        
        final String categoryParam;
        if (params.containsKey("category") && !params.get("category").isEmpty()) {
            categoryParam = params.get("category").get(0);
        } else {
            categoryParam = null;
        }
        
        // Store for potential use in constructor (first time)
        pendingCategoryFilter = categoryParam;
        
        // If view is already initialized (not first time), apply filter immediately
        if (getUI().isPresent() && categoryFilter != null) {
            UI.getCurrent().access(() -> {
                applyCategoryFilter(categoryParam);
            });
        }
    }
    
    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        // Apply pending category filter when component is first attached
        if (pendingCategoryFilter != null) {
            applyCategoryFilter(pendingCategoryFilter);
            pendingCategoryFilter = null; // Clear after applying
        } else {
            // No category parameter, ensure filter is clear
            categoryFilter.clear();
            refreshEvents();
        }
    }
    
    private void applyCategoryFilter(String categoryParam) {
        if (categoryParam != null && !categoryParam.isEmpty()) {
            try {
                EventCategory category = EventCategory.valueOf(categoryParam);
                categoryFilter.setValue(category);
                refreshEvents();
            } catch (IllegalArgumentException ex) {
                // Invalid category, ignore and show all events
                categoryFilter.clear();
                refreshEvents();
            }
        } else {
            // No category parameter, clear filter and show all events
            categoryFilter.clear();
            refreshEvents();
        }
    }
    
    private void createCircularEventList(List<Event> events, VerticalLayout container) {
        container.removeAll();
        
        // Create horizontal scrollable container using Div with flex - ensuring cards are fully visible
        Div horizontalScrollContainer = new Div();
        horizontalScrollContainer.getStyle()
                .set("display", "flex")
                .set("flex-direction", "row")
                .set("overflow-x", "auto")
                .set("overflow-y", "visible") // Changed to visible to show full circles
                .set("gap", "2rem") // Increased gap for better spacing
                .set("padding", "1.5rem 2rem") // Increased padding to show full circles with glow
                .set("scroll-behavior", "smooth")
                .set("width", "100%")
                .set("scrollbar-width", "thin")
                .set("scrollbar-color", "rgba(100, 200, 255, 0.5) rgba(10, 14, 39, 0.3)")
                .set("align-items", "flex-start"); // Align cards at top
        
        // Set an ID for styling
        String containerId = "horizontal-event-scroll-" + System.currentTimeMillis();
        horizontalScrollContainer.getElement().setAttribute("id", containerId);
        
        // Custom scrollbar styling
        horizontalScrollContainer.getElement().executeJs(
            "const style = document.createElement('style');" +
            "style.textContent = `" +
            "#" + containerId + "::-webkit-scrollbar { height: 12px; }" +
            "#" + containerId + "::-webkit-scrollbar-track { background: rgba(10, 14, 39, 0.3); border-radius: 10px; }" +
            "#" + containerId + "::-webkit-scrollbar-thumb { background: linear-gradient(90deg, #64c8ff, #8ec5fc); border-radius: 10px; border: 2px solid rgba(10, 14, 39, 0.3); }" +
            "#" + containerId + "::-webkit-scrollbar-thumb:hover { background: linear-gradient(90deg, #8ec5fc, #a8d5ff); }" +
            "`;" +
            "document.head.appendChild(style);"
        );
        
        for (Event event : events) {
            VerticalLayout circularCard = createCircularEventCard(event);
            horizontalScrollContainer.add(circularCard);
        }
        
        container.add(horizontalScrollContainer);
    }
    
    private VerticalLayout createCircularEventCard(Event event) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(true);
        card.setAlignItems(Alignment.CENTER);
        card.getStyle()
                .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.2) 0%, rgba(70, 130, 180, 0.15) 50%, rgba(100, 200, 255, 0.18) 100%)")
                .set("border-radius", "28px") // More rounded
                .set("padding", "2.5rem 1.5rem") // Increased top padding to show full circle
                .set("backdrop-filter", "blur(20px)")
                .set("-webkit-backdrop-filter", "blur(20px)")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("box-shadow", "0 12px 48px rgba(0, 0, 0, 0.4), 0 0 60px rgba(100, 200, 255, 0.25), inset 0 1px 0 rgba(255, 255, 255, 0.1)")
                .set("transition", "all 0.5s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("cursor", "pointer")
                .set("min-width", "300px")
                .set("max-width", "340px")
                .set("width", "300px")
                .set("flex-shrink", "0")
                .set("position", "relative")
                .set("overflow", "visible"); // Changed to visible to show full circle with glow
        
        // Enhanced circular image container with premium glow - ensuring full visibility
        Div imageContainer = new Div();
        imageContainer.getStyle()
                .set("width", "200px") // Slightly reduced to ensure full visibility
                .set("height", "200px")
                .set("border-radius", "50%") // Perfect circle
                .set("overflow", "hidden")
                .set("border", "4px solid rgba(100, 200, 255, 0.6)") // Slightly thinner border
                .set("box-shadow", "0 0 30px rgba(100, 200, 255, 0.6), 0 0 60px rgba(100, 200, 255, 0.4), inset 0 0 15px rgba(255, 255, 255, 0.1)")
                .set("flex-shrink", "0")
                .set("position", "relative")
                .set("margin", "0.5rem 0 1.5rem 0") // Added top margin for spacing
                .set("transition", "all 0.5s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.2), rgba(70, 130, 180, 0.1))")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");
        
        // Request higher resolution for circular images (600x600 for 200px circle = 3x for retina)
        String imageUrl = ImageUtils.getEventImageUrl(event, 600, 600);
        Image eventImage = new Image(imageUrl, event.getTitre());
        eventImage.setWidth("100%");
        eventImage.setHeight("100%");
        eventImage.getStyle()
                .set("object-fit", "cover")
                .set("display", "block")
                .set("border-radius", "50%") // Ensure image is circular
                .set("image-rendering", "high-quality")
                .set("image-rendering", "-webkit-optimize-contrast");
        imageContainer.add(eventImage);
        
        // Content section
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.setAlignItems(Alignment.CENTER);
        content.getStyle()
                .set("width", "100%")
                .set("text-align", "center");
        
        // Enhanced title with gradient
        Div title = new Div(event.getTitre());
        title.getStyle()
                .set("font-size", "1.6rem")
                .set("font-weight", "800")
                .set("color", "#ffffff")
                .set("margin-bottom", "0.75rem")
                .set("text-shadow", "0 2px 20px rgba(0, 0, 0, 0.5), 0 0 30px rgba(100, 200, 255, 0.6)")
                .set("background", "linear-gradient(135deg, #ffffff 0%, #a8d5ff 50%, #64c8ff 100%)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("line-height", "1.3")
                .set("text-align", "center");
        
        // Enhanced category badge with premium styling
        Div categoryBadge = new Div();
        categoryBadge.setText(event.getCategorie() != null ? event.getCategorie().getLabel() : "");
        categoryBadge.getStyle()
                .set("display", "inline-block")
                .set("background", "linear-gradient(135deg, #64c8ff 0%, #8ec5fc 50%, #a8d5ff 100%)")
                .set("color", "#0a0e27")
                .set("padding", "0.4rem 1rem")
                .set("border-radius", "25px") // More rounded pill
                .set("font-size", "0.9rem")
                .set("font-weight", "700")
                .set("margin-bottom", "0.75rem")
                .set("box-shadow", "0 4px 16px rgba(100, 200, 255, 0.5), 0 0 30px rgba(100, 200, 255, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.3)")
                .set("letter-spacing", "0.5px")
                .set("text-transform", "uppercase");
        
        // Date and location - Vertical layout
        VerticalLayout infoLayout = new VerticalLayout();
        infoLayout.setPadding(false);
        infoLayout.setSpacing(false);
        infoLayout.setAlignItems(Alignment.CENTER);
        
        Div dateInfo = new Div();
        dateInfo.add(new Icon(VaadinIcon.CALENDAR));
        String dateStr = event.getDateDebut() != null ? event.getDateDebut().toString() : "";
        if (dateStr.length() > 16) {
            dateStr = dateStr.substring(0, 16);
        }
        dateInfo.add(new Span(" " + dateStr));
        dateInfo.getStyle()
                .set("color", "#c4e3ff")
                .set("font-size", "0.85rem")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("margin-bottom", "0.3rem");
        
        Div locationInfo = new Div();
        locationInfo.add(new Icon(VaadinIcon.MAP_MARKER));
        locationInfo.add(new Span(" " + event.getVille()));
        locationInfo.getStyle()
                .set("color", "#c4e3ff")
                .set("font-size", "0.85rem")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("margin-bottom", "0.8rem");
        
        infoLayout.add(dateInfo, locationInfo);
        
        // Enhanced price with premium gradient
        Div price = new Div();
        price.setText("💰 " + event.getPrixUnitaire() + " DH");
        price.getStyle()
                .set("font-size", "1.75rem")
                .set("font-weight", "900")
                .set("background", "linear-gradient(135deg, #ffffff 0%, #a8d5ff 30%, #64c8ff 60%, #8ec5fc 100%)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("margin-bottom", "1.25rem")
                .set("text-shadow", "0 0 20px rgba(100, 200, 255, 0.5)")
                .set("letter-spacing", "-0.02em");
        
        // Enhanced details button with premium styling
        Button detailsButton = new Button("Voir les détails", new Icon(VaadinIcon.ARROW_RIGHT));
        detailsButton.getStyle()
                .set("background", "linear-gradient(135deg, #64c8ff 0%, #8ec5fc 50%, #a8d5ff 100%)")
                .set("border", "2px solid rgba(100, 200, 255, 0.6)")
                .set("border-radius", "30px") // More rounded
                .set("padding", "0.75rem 2rem")
                .set("font-weight", "800")
                .set("font-size", "1rem")
                .set("color", "#0a0e27")
                .set("box-shadow", "0 6px 20px rgba(100, 200, 255, 0.5), 0 0 40px rgba(100, 200, 255, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.4)")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("width", "100%")
                .set("letter-spacing", "0.3px");
        detailsButton.addClickListener(e -> UI.getCurrent().navigate("event/" + event.getId()));
        detailsButton.getElement().addEventListener("mouseenter", e -> {
            detailsButton.getStyle()
                    .set("transform", "translateY(-2px) scale(1.05)")
                    .set("box-shadow", "0 10px 30px rgba(100, 200, 255, 0.7), 0 0 50px rgba(100, 200, 255, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.5)")
                    .set("background", "linear-gradient(135deg, #8ec5fc 0%, #a8d5ff 50%, #64c8ff 100%)");
        });
        detailsButton.getElement().addEventListener("mouseleave", e -> {
            detailsButton.getStyle()
                    .set("transform", "translateY(0) scale(1)")
                    .set("box-shadow", "0 6px 20px rgba(100, 200, 255, 0.5), 0 0 40px rgba(100, 200, 255, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.4)")
                    .set("background", "linear-gradient(135deg, #64c8ff 0%, #8ec5fc 50%, #a8d5ff 100%)");
        });
        
        content.add(title, categoryBadge, infoLayout, price, detailsButton);
        
        card.add(imageContainer, content);
        
        // Enhanced hover effects with premium animations - ensuring circles stay visible
        card.getElement().addEventListener("mouseenter", e -> {
            card.getStyle()
                    .set("transform", "translateY(-10px) scale(1.05)") // Reduced scale to keep circle visible
                    .set("box-shadow", "0 24px 72px rgba(100, 200, 255, 0.6), 0 0 100px rgba(100, 200, 255, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.2)")
                    .set("border-color", "rgba(100, 200, 255, 0.9)")
                    .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.3) 0%, rgba(70, 130, 180, 0.25) 50%, rgba(100, 200, 255, 0.28) 100%)");
            imageContainer.getStyle()
                    .set("box-shadow", "0 0 40px rgba(100, 200, 255, 0.8), 0 0 80px rgba(100, 200, 255, 0.6), inset 0 0 25px rgba(255, 255, 255, 0.15)")
                    .set("transform", "scale(1.08)") // Reduced scale to keep within bounds
                    .set("border-color", "rgba(100, 200, 255, 0.9)");
        });
        card.getElement().addEventListener("mouseleave", e -> {
            card.getStyle()
                    .set("transform", "translateY(0) scale(1)")
                    .set("box-shadow", "0 12px 48px rgba(0, 0, 0, 0.4), 0 0 60px rgba(100, 200, 255, 0.25), inset 0 1px 0 rgba(255, 255, 255, 0.1)")
                    .set("border-color", "rgba(100, 200, 255, 0.4)")
                    .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.2) 0%, rgba(70, 130, 180, 0.15) 50%, rgba(100, 200, 255, 0.18) 100%)");
            imageContainer.getStyle()
                    .set("box-shadow", "0 0 30px rgba(100, 200, 255, 0.6), 0 0 60px rgba(100, 200, 255, 0.4), inset 0 0 15px rgba(255, 255, 255, 0.1)")
                    .set("transform", "scale(1)")
                    .set("border-color", "rgba(100, 200, 255, 0.6)");
        });
        
        return card;
    }

    private void createFilters() {
        searchField.setPlaceholder("Rechercher un événement...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setWidth("300px");
        searchField.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("background", "rgba(10, 14, 39, 0.8)")
                .set("color", "#ffffff")
                .set("font-size", "1rem")
                .set("font-weight", "500")
                .set("backdrop-filter", "blur(10px)");
        // Style input text
        searchField.getElement().executeJs(
            "this.style.setProperty('--lumo-body-text-color', '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.color = '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.fontSize = '1rem');"
        );

        categoryFilter.setItems(EventCategory.values());
        categoryFilter.setPlaceholder("Toutes catégories");
        categoryFilter.setWidth("200px");
        categoryFilter.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("background", "rgba(10, 14, 39, 0.8)")
                .set("color", "#ffffff")
                .set("font-size", "1rem")
                .set("font-weight", "500");
        // Style label and input
        categoryFilter.getElement().executeJs(
            "this.style.setProperty('--lumo-body-text-color', '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.color = '#ffffff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.color = '#a8d5ff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontSize = '0.9rem');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontWeight = '600');"
        );

        // Sample cities from your project spec
        List<String> cities = Arrays.asList(
                "Casablanca", "Rabat", "Marrakech", "Tanger", "Fès"
        );
        cityFilter.setItems(cities);
        cityFilter.setPlaceholder("Toutes villes");
        cityFilter.setWidth("200px");
        cityFilter.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("background", "rgba(10, 14, 39, 0.8)")
                .set("color", "#ffffff")
                .set("font-size", "1rem")
                .set("font-weight", "500");
        // Style label and input
        cityFilter.getElement().executeJs(
            "this.style.setProperty('--lumo-body-text-color', '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.color = '#ffffff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.color = '#a8d5ff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontSize = '0.9rem');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontWeight = '600');"
        );

        dateFilter.setPlaceholder("Toutes dates");
        dateFilter.setWidth("200px");
        dateFilter.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("background", "rgba(10, 14, 39, 0.8)")
                .set("color", "#ffffff")
                .set("font-size", "1rem")
                .set("font-weight", "500");
        // Style label and input
        dateFilter.getElement().executeJs(
            "this.style.setProperty('--lumo-body-text-color', '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.color = '#ffffff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.color = '#a8d5ff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontSize = '0.9rem');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontWeight = '600');"
        );

        minPriceField.setPlaceholder("Min");
        minPriceField.setWidth("120px");
        minPriceField.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("background", "rgba(10, 14, 39, 0.8)")
                .set("color", "#ffffff")
                .set("font-size", "1rem")
                .set("font-weight", "500");
        // Style label and input
        minPriceField.getElement().executeJs(
            "this.style.setProperty('--lumo-body-text-color', '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.color = '#ffffff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.color = '#a8d5ff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontSize = '0.9rem');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontWeight = '600');"
        );

        maxPriceField.setPlaceholder("Max");
        maxPriceField.setWidth("120px");
        maxPriceField.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid rgba(100, 200, 255, 0.4)")
                .set("background", "rgba(10, 14, 39, 0.8)")
                .set("color", "#ffffff")
                .set("font-size", "1rem")
                .set("font-weight", "500");
        // Style label and input
        maxPriceField.getElement().executeJs(
            "this.style.setProperty('--lumo-body-text-color', '#ffffff');" +
            "this.shadowRoot.querySelector('input') && (this.shadowRoot.querySelector('input').style.color = '#ffffff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.color = '#a8d5ff');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontSize = '0.9rem');" +
            "this.shadowRoot.querySelector('label') && (this.shadowRoot.querySelector('label').style.fontWeight = '600');"
        );

        searchButton.getStyle()
                .set("background", "linear-gradient(135deg, #64c8ff 0%, #8ec5fc 50%, #a8d5ff 100%)")
                .set("border", "2px solid rgba(100, 200, 255, 0.6)")
                .set("border-radius", "16px")
                .set("padding", "14px 28px")
                .set("font-weight", "800")
                .set("font-size", "1rem")
                .set("color", "#0a0e27")
                .set("box-shadow", "0 6px 24px rgba(100, 200, 255, 0.6), 0 0 40px rgba(100, 200, 255, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.3)")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("letter-spacing", "0.3px");
        searchButton.addClickListener(e -> refreshEvents());
        searchButton.getElement().addEventListener("mouseenter", e -> {
            searchButton.getStyle()
                    .set("transform", "translateY(-2px) scale(1.05)")
                    .set("box-shadow", "0 10px 32px rgba(100, 200, 255, 0.8), 0 0 50px rgba(100, 200, 255, 0.6), inset 0 1px 0 rgba(255, 255, 255, 0.4)")
                    .set("background", "linear-gradient(135deg, #8ec5fc 0%, #a8d5ff 50%, #64c8ff 100%)");
        });
        searchButton.getElement().addEventListener("mouseleave", e -> {
            searchButton.getStyle()
                    .set("transform", "translateY(0) scale(1)")
                    .set("box-shadow", "0 6px 24px rgba(100, 200, 255, 0.6), 0 0 40px rgba(100, 200, 255, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.3)")
                    .set("background", "linear-gradient(135deg, #64c8ff 0%, #8ec5fc 50%, #a8d5ff 100%)");
        });

        clearButton.getStyle()
                .set("border-radius", "16px")
                .set("border", "2px solid rgba(100, 200, 255, 0.5)")
                .set("background", "rgba(100, 200, 255, 0.15)")
                .set("color", "#a8d5ff")
                .set("font-weight", "700")
                .set("font-size", "1rem")
                .set("padding", "14px 28px")
                .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("backdrop-filter", "blur(10px)")
                .set("letter-spacing", "0.3px");
        clearButton.addClickListener(e -> {
            searchField.clear();
            categoryFilter.clear();
            cityFilter.clear();
            dateFilter.clear();
            minPriceField.clear();
            maxPriceField.clear();
            refreshEvents();
        });
        clearButton.getElement().addEventListener("mouseenter", e -> {
            clearButton.getStyle()
                    .set("background", "rgba(100, 200, 255, 0.25)")
                    .set("border-color", "rgba(100, 200, 255, 0.8)")
                    .set("transform", "translateY(-2px) scale(1.05)")
                    .set("box-shadow", "0 6px 20px rgba(100, 200, 255, 0.4), 0 0 30px rgba(100, 200, 255, 0.3)")
                    .set("color", "#ffffff");
        });
        clearButton.getElement().addEventListener("mouseleave", e -> {
            clearButton.getStyle()
                    .set("background", "rgba(100, 200, 255, 0.15)")
                    .set("border-color", "rgba(100, 200, 255, 0.5)")
                    .set("transform", "translateY(0) scale(1)")
                    .set("box-shadow", "none")
                    .set("color", "#a8d5ff");
        });
    }

    private HorizontalLayout createFilterLayout() {
        HorizontalLayout filters = new HorizontalLayout();
        filters.setWidthFull();
        filters.setAlignItems(FlexComponent.Alignment.END);
        filters.setSpacing(true);

        filters.add(searchField, categoryFilter, cityFilter, dateFilter,
                minPriceField, maxPriceField, searchButton, clearButton);

        return filters;
    }

    private VerticalLayout circularListContainer;

    private void configureGrid() {
        // This method is kept for compatibility but we'll use circular list instead
        eventGrid.setSizeFull();
        eventGrid.addColumn(new ComponentRenderer<>(event -> {
            // Modern event card component
            VerticalLayout card = new VerticalLayout();
            card.setPadding(false);
            card.setSpacing(false);
            card.getStyle()
                    .set("border", "1px solid rgba(100, 200, 255, 0.3)")
                    .set("border-radius", "24px")
                    .set("padding", "0")
                    .set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.15) 0%, rgba(70, 130, 180, 0.1) 100%)")
                    .set("box-shadow", "0 4px 16px rgba(0, 0, 0, 0.3), 0 0 20px rgba(100, 200, 255, 0.2)")
                    .set("overflow", "hidden")
                    .set("transition", "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)")
                    .set("cursor", "pointer")
                    .set("position", "relative")
                    .set("backdrop-filter", "blur(10px)");
            
            // Glowing blue accent bar
            Div accentBar = new Div();
            accentBar.getStyle()
                    .set("position", "absolute")
                    .set("top", "0")
                    .set("left", "0")
                    .set("right", "0")
                    .set("height", "4px")
                    .set("background", "linear-gradient(90deg, #64c8ff, #8ec5fc, #a8d5ff)")
                    .set("transform", "scaleX(0)")
                    .set("transform-origin", "left")
                    .set("transition", "transform 0.4s ease")
                    .set("z-index", "1")
                    .set("box-shadow", "0 0 10px rgba(100, 200, 255, 0.6)");
            card.add(accentBar);
            
            card.getElement().addEventListener("mouseenter", e -> {
                card.getStyle().set("transform", "translateY(-12px) scale(1.02)");
                card.getStyle().set("box-shadow", "0 12px 48px rgba(100, 200, 255, 0.4), 0 0 60px rgba(100, 200, 255, 0.3)");
                card.getStyle().set("border-color", "rgba(100, 200, 255, 0.6)");
                card.getStyle().set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.25) 0%, rgba(70, 130, 180, 0.2) 100%)");
                accentBar.getStyle().set("transform", "scaleX(1)");
            });
            card.getElement().addEventListener("mouseleave", e -> {
                card.getStyle().set("transform", "translateY(0) scale(1)");
                card.getStyle().set("box-shadow", "0 4px 16px rgba(0, 0, 0, 0.3), 0 0 20px rgba(100, 200, 255, 0.2)");
                card.getStyle().set("border-color", "rgba(100, 200, 255, 0.3)");
                card.getStyle().set("background", "linear-gradient(135deg, rgba(100, 200, 255, 0.15) 0%, rgba(70, 130, 180, 0.1) 100%)");
                accentBar.getStyle().set("transform", "scaleX(0)");
            });

            VerticalLayout content = new VerticalLayout();
            content.setPadding(true);
            content.setSpacing(true);
            content.getStyle()
                    .set("padding", "1.5rem")
                    .set("background", "rgba(10, 14, 39, 0.4)")
                    .set("backdrop-filter", "blur(5px)");

            // Event image
            if (event.getImageUrl() != null && !event.getImageUrl().isEmpty()) {
                Image image = new Image(event.getImageUrl(), event.getTitre());
                image.setWidth("100%");
                image.setHeight("200px");
                image.getStyle()
                        .set("object-fit", "cover")
                        .set("display", "block");
                card.add(image);
            } else {
                // Magical gradient placeholder if no image
                Div placeholder = new Div();
                placeholder.setWidth("100%");
                placeholder.setHeight("200px");
                placeholder.getStyle()
                        .set("background", "linear-gradient(135deg, #64c8ff 0%, #8ec5fc 50%, #4682b4 100%)")
                        .set("display", "flex")
                        .set("align-items", "center")
                        .set("justify-content", "center")
                        .set("color", "#0a0e27")
                        .set("font-size", "1.5rem")
                        .set("font-weight", "700")
                        .set("text-shadow", "0 0 20px rgba(255, 255, 255, 0.5)");
                placeholder.setText(event.getTitre());
                card.add(placeholder);
            }

            // Event title - Glowing blue
            Div title = new Div();
            title.setText(event.getTitre());
            title.getStyle()
                    .set("font-weight", "700")
                    .set("font-size", "1.5rem")
                    .set("color", "#a8d5ff")
                    .set("margin-bottom", "0.5rem")
                    .set("line-height", "1.3")
                    .set("text-shadow", "0 0 10px rgba(100, 200, 255, 0.5)");

            // Event details with icons
            Div category = new Div();
            category.setText("🎭 " + (event.getCategorie() != null ? event.getCategorie().getLabel() : ""));
            category.getStyle()
                    .set("font-size", "0.95rem")
                    .set("color", "#c4e3ff")
                    .set("margin-bottom", "0.25rem");

            Div date = new Div();
            date.setText("📅 " + (event.getDateDebut() != null ? event.getDateDebut().toString() : ""));
            date.getStyle()
                    .set("font-size", "0.95rem")
                    .set("color", "#c4e3ff")
                    .set("margin-bottom", "0.25rem");

            Div location = new Div();
            location.setText("📍 " + event.getVille());
            location.getStyle()
                    .set("font-size", "0.95rem")
                    .set("color", "#c4e3ff")
                    .set("margin-bottom", "0.5rem");

            HorizontalLayout priceAndButton = new HorizontalLayout();
            priceAndButton.setWidthFull();
            priceAndButton.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
            priceAndButton.setAlignItems(FlexComponent.Alignment.CENTER);

            Div price = new Div();
            price.setText("💰 " + event.getPrixUnitaire() + " DH");
            price.getStyle()
                    .set("font-size", "1.35rem")
                    .set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc, #a8d5ff)")
                    .set("-webkit-background-clip", "text")
                    .set("-webkit-text-fill-color", "transparent")
                    .set("background-clip", "text")
                    .set("font-weight", "800")
                    .set("filter", "drop-shadow(0 0 8px rgba(100, 200, 255, 0.6))");

            // View details button - Glowing blue
            Button detailsButton = new Button("Voir les détails",
                    e -> UI.getCurrent().navigate("event/" + event.getId()));
            detailsButton.getStyle()
                    .set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc)")
                    .set("border", "2px solid rgba(100, 200, 255, 0.5)")
                    .set("border-radius", "0.5rem")
                    .set("padding", "0.5rem 1.5rem")
                    .set("font-weight", "700")
                    .set("color", "#0a0e27")
                    .set("box-shadow", "0 4px 12px rgba(100, 200, 255, 0.4), 0 0 20px rgba(100, 200, 255, 0.2), inset 0 0 15px rgba(255, 255, 255, 0.2)")
                    .set("transition", "all 0.3s ease");
            detailsButton.getElement().addEventListener("mouseenter", e -> {
                detailsButton.getStyle()
                        .set("transform", "scale(1.05)")
                        .set("box-shadow", "0 6px 16px rgba(100, 200, 255, 0.6), 0 0 30px rgba(100, 200, 255, 0.4)")
                        .set("background", "linear-gradient(135deg, #8ec5fc, #a8d5ff)");
            });
            detailsButton.getElement().addEventListener("mouseleave", e -> {
                detailsButton.getStyle()
                        .set("transform", "scale(1)")
                        .set("box-shadow", "0 4px 12px rgba(100, 200, 255, 0.4), 0 0 20px rgba(100, 200, 255, 0.2), inset 0 0 15px rgba(255, 255, 255, 0.2)")
                        .set("background", "linear-gradient(135deg, #64c8ff, #8ec5fc)");
            });

            priceAndButton.add(price, detailsButton);

            content.add(title, category, date, location, priceAndButton);
            card.add(content);
            return card;
        })).setHeader("Événements").setAutoWidth(true);

        eventGrid.setAllRowsVisible(true);
    }

    private void refreshEvents() {
        LocalDate date = dateFilter.getValue();
        LocalDateTime start = date != null ? date.atStartOfDay() : null;
        LocalDateTime end = date != null ? date.atTime(LocalTime.MAX) : null;

        Double minPrice = minPriceField.getValue();
        Double maxPrice = maxPriceField.getValue();

        List<Event> events = eventService.searchEvents(
                categoryFilter.getValue(),
                start,
                end,
                cityFilter.getValue(),
                minPrice,
                maxPrice,
                searchField.getValue()
        );
        
        // Use circular list instead of grid
        createCircularEventList(events, circularListContainer);
    }
}