package com.asmaa.views.components;

import com.asmaa.services.UserService;
import com.asmaa.utils.StyleConstants;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Navigation bar component for the application.
 * Provides consistent navigation across all pages.
 */
public class NavigationBar extends HorizontalLayout {
    
    private static final int ICON_BUTTON_SIZE = 28;
    
    private boolean isDarkMode = false;
    private Icon themeIcon;
    private final UserService userService;
    
    public NavigationBar(UserService userService) {
        this.userService = userService;
        initializeLayout();
        add(createLogoSection(), createNavigationMenu(), createRightIconsSection());
        expand(getComponentAt(1)); // Expand navigation menu
    }
    
    private void initializeLayout() {
        setWidthFull();
        setPadding(true);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);
        
        getStyle()
                .set("background", StyleConstants.GRADIENT_NAV_BAR)
                .set("backdrop-filter", StyleConstants.BACKDROP_BLUR_STRONG)
                .set("-webkit-backdrop-filter", StyleConstants.BACKDROP_BLUR_STRONG)
                .set("padding", "0.5rem 1rem")
                .set("position", "sticky")
                .set("top", "0")
                .set("z-index", "1000")
                .set("box-shadow", StyleConstants.SHADOW_NAV_BAR + ", inset 0 1px 0 rgba(255, 255, 255, 0.1)")
                .set("border-bottom", "2px solid " + StyleConstants.BORDER_COLOR)
                .set("flex-shrink", "0")
                .set("max-height", "55px");
    }
        
    private VerticalLayout createLogoSection() {
        VerticalLayout logoSection = new VerticalLayout();
        logoSection.setPadding(false);
        logoSection.setSpacing(false);
        logoSection.setAlignItems(Alignment.START);
        logoSection.getStyle().set("cursor", "pointer");
        logoSection.addClickListener(e -> UI.getCurrent().navigate(""));
        
        logoSection.add(createLogoText(), createSubtitleText());
        return logoSection;
    }
    
    private Span createLogoText() {
        Span asmaaText = new Span("ASMAA");
        asmaaText.getStyle()
                .set("font-size", "1.4rem")
                .set("font-weight", "900")
                .set("color", StyleConstants.COLOR_WHITE)
                .set("letter-spacing", "0.08em")
                .set("text-shadow", "0 0 20px rgba(100, 200, 255, 0.9), 0 0 40px rgba(100, 200, 255, 0.6), 0 4px 20px rgba(0, 0, 0, 0.5)")
                .set("line-height", "1")
                .set("display", "block")
                .set("background", StyleConstants.GRADIENT_TEXT)
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text");
        return asmaaText;
    }
    
    private Span createSubtitleText() {
        Span reservationText = new Span("RESERVATION");
        reservationText.getStyle()
                .set("font-size", "0.5rem")
                .set("font-weight", "600")
                .set("color", StyleConstants.COLOR_LIGHT_BLUE)
                .set("letter-spacing", "0.2em")
                .set("text-transform", "uppercase")
                .set("margin-top", "-0.1rem")
                .set("opacity", "0.9")
                .set("display", "block")
                .set("text-shadow", "0 0 8px rgba(168, 213, 255, 0.6)")
                .set("line-height", "1");
        return reservationText;
    }
        
    private HorizontalLayout createNavigationMenu() {
        HorizontalLayout navMenu = new HorizontalLayout();
        navMenu.setSpacing(true);
        navMenu.setAlignItems(Alignment.CENTER);
        navMenu.getStyle()
                .set("margin-left", "1.5rem")
                .set("gap", "0.75rem");
        
        java.util.Map<String, String> menuItems = createMenuItemsMap();
        
        for (java.util.Map.Entry<String, String> entry : menuItems.entrySet()) {
            navMenu.add(createMenuItem(entry.getKey(), entry.getValue()));
        }
        
        return navMenu;
    }
    
    private java.util.Map<String, String> createMenuItemsMap() {
        java.util.Map<String, String> menuItems = new java.util.HashMap<>();
        menuItems.put("Mawazine", "CONCERT");
        menuItems.put("Concerts & Festivals", "CONCERT");
        menuItems.put("Théâtre & Humour", "THEATRE");
        menuItems.put("Cirque", "AUTRE");
        return menuItems;
    }
    
    private Button createMenuItem(String text, String category) {
        Button menuItem = new Button(text);
        applyMenuItemStyle(menuItem);
        menuItem.addClickListener(e -> UI.getCurrent().navigate("events?category=" + category));
        return menuItem;
    }
    
    private void applyMenuItemStyle(Button button) {
        button.getStyle()
                .set("background", "transparent")
                .set("color", StyleConstants.COLOR_WHITE)
                .set("border", "none")
                .set("font-weight", "600")
                .set("font-size", "0.75rem")
                .set("cursor", "pointer")
                .set("padding", "0.3rem 0.6rem")
                .set("border-radius", "6px")
                .set("transition", StyleConstants.TRANSITION_FAST);
        
        button.getElement().addEventListener("mouseenter", e -> {
            button.getStyle()
                    .set("background", "rgba(100, 200, 255, 0.2)")
                    .set("color", StyleConstants.COLOR_LIGHT_BLUE)
                    .set("text-shadow", "0 0 10px rgba(100, 200, 255, 0.5)");
        });
        button.getElement().addEventListener("mouseleave", e -> {
            button.getStyle()
                    .set("background", "transparent")
                    .set("color", StyleConstants.COLOR_WHITE)
                    .set("text-shadow", "none");
        });
    }
        
    private HorizontalLayout createRightIconsSection() {
        HorizontalLayout rightIcons = new HorizontalLayout();
        rightIcons.setSpacing(true);
        rightIcons.setAlignItems(Alignment.CENTER);
        rightIcons.getStyle()
                .set("margin-left", "auto")
                .set("gap", "1rem");
        
        // Add admin button if user is admin
        if (isAdmin()) {
            rightIcons.add(createAdminButton());
        }
        
        rightIcons.add(createProfileButton(), createThemeToggleButton());
        return rightIcons;
    }
    
    private boolean isAdmin() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal().toString())) {
                String email = auth.getName();
                // Only show admin button for the specific admin user
                return "admin@event.ma".equals(email);
            }
        } catch (Exception e) {
            // User not authenticated or not found
        }
        return false;
    }
    
    private Button createAdminButton() {
        Button adminButton = createIconButton(VaadinIcon.COG, "Administration");
        adminButton.addClickListener(e -> UI.getCurrent().navigate("admin/events"));
        return adminButton;
    }
    
    private Button createProfileButton() {
        Button profileIcon = createIconButton(VaadinIcon.USER, "Profil");
        profileIcon.addClickListener(e -> UI.getCurrent().navigate("login"));
        return profileIcon;
    }
    
    private Button createThemeToggleButton() {
        themeIcon = new Icon(VaadinIcon.MOON_O);
        Button themeButton = new Button(themeIcon);
        applyIconButtonStyle(themeButton);
        themeButton.getElement().setAttribute("title", "Mode sombre");
        themeButton.addClickListener(e -> toggleTheme(themeButton));
        return themeButton;
    }
    
    private void toggleTheme(Button themeButton) {
        isDarkMode = !isDarkMode;
        String theme = isDarkMode ? "dark" : "light";
        String icon = isDarkMode ? "vaadin:sun-o" : "vaadin:moon-o";
        String title = isDarkMode ? "Mode clair" : "Mode sombre";
        
        UI.getCurrent().getElement().setAttribute("theme", theme);
        themeButton.getElement().executeJs(
            "this.querySelector('vaadin-icon').setAttribute('icon', '" + icon + "');"
        );
        themeButton.getElement().setAttribute("title", title);
    }
    
    private Button createIconButton(VaadinIcon icon, String tooltip) {
        Button button = new Button(new Icon(icon));
        applyIconButtonStyle(button);
        button.getElement().setAttribute("title", tooltip);
        return button;
    }
    
    private void applyIconButtonStyle(Button button) {
        String size = ICON_BUTTON_SIZE + "px";
        button.getStyle()
                .set("background", "rgba(100, 200, 255, 0.15)")
                .set("color", StyleConstants.COLOR_PRIMARY_BLUE)
                .set("border", "1px solid " + StyleConstants.BORDER_COLOR)
                .set("border-radius", "50%")
                .set("width", size)
                .set("height", size)
                .set("padding", "0")
                .set("cursor", "pointer")
                .set("transition", StyleConstants.TRANSITION_FAST);
        
        button.getElement().addEventListener("mouseenter", e -> {
            button.getStyle()
                    .set("background", StyleConstants.GRADIENT_BUTTON)
                    .set("color", StyleConstants.COLOR_DARK_BG)
                    .set("transform", "scale(1.1)")
                    .set("box-shadow", "0 4px 12px rgba(100, 200, 255, 0.6), 0 0 20px rgba(100, 200, 255, 0.4)");
        });
        button.getElement().addEventListener("mouseleave", e -> {
            button.getStyle()
                    .set("background", "rgba(100, 200, 255, 0.15)")
                    .set("color", StyleConstants.COLOR_PRIMARY_BLUE)
                    .set("transform", "scale(1)")
                    .set("box-shadow", "none");
        });
    }
}
