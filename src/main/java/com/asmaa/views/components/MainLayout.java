package com.asmaa.views.components;

import com.asmaa.views.HomeView;
import com.asmaa.views.auth.LoginView;
import com.asmaa.views.publico.EventListView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;



public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("🎬 EventFlow");
        logo.getStyle()
                .set("background", "linear-gradient(45deg, #405de6, #5851db, #833ab4, #c13584, #e1306c, #fd1d1d)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("font-weight", "900")
                .set("font-size", "1.75rem")
                .set("margin", "0")
                .set("letter-spacing", "-0.02em")
                .set("font-family", "'Poppins', sans-serif");

        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle()
                .set("color", "#ffffff")
                .set("background", "rgba(255, 255, 255, 0.1)")
                .set("border-radius", "8px")
                .set("padding", "8px")
                .set("transition", "all 0.3s ease");

        HorizontalLayout header = new HorizontalLayout(toggle, logo);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.expand(logo);
        header.getStyle()
                .set("background", "rgba(0, 0, 0, 0.85)")
                .set("backdrop-filter", "blur(20px)")
                .set("-webkit-backdrop-filter", "blur(20px)")
                .set("box-shadow", "0 2px 16px rgba(0, 0, 0, 0.3)")
                .set("border-bottom", "1px solid rgba(255, 255, 255, 0.1)")
                .set("padding", "1rem 2rem")
                .set("position", "sticky")
                .set("top", "0")
                .set("z-index", "1000");

        addToNavbar(header);
    }

    private void createDrawer() {
        RouterLink homeLink = new RouterLink("🏠 Accueil", HomeView.class);
        RouterLink eventsLink = new RouterLink("📅 Événements", EventListView.class);
        RouterLink loginLink = new RouterLink("🔐 Connexion", LoginView.class);

        // Style navigation links - Netflix/Instagram style
        homeLink.getStyle()
                .set("padding", "1rem 1.5rem")
                .set("border-radius", "12px")
                .set("margin-bottom", "0.5rem")
                .set("text-decoration", "none")
                .set("color", "#ffffff")
                .set("font-weight", "600")
                .set("font-size", "1.1rem")
                .set("transition", "all 0.3s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("display", "block")
                .set("position", "relative");
        
        eventsLink.getStyle()
                .set("padding", "1rem 1.5rem")
                .set("border-radius", "12px")
                .set("margin-bottom", "0.5rem")
                .set("text-decoration", "none")
                .set("color", "#ffffff")
                .set("font-weight", "600")
                .set("font-size", "1.1rem")
                .set("transition", "all 0.3s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("display", "block")
                .set("position", "relative");
        
        loginLink.getStyle()
                .set("padding", "1rem 1.5rem")
                .set("border-radius", "12px")
                .set("margin-bottom", "0.5rem")
                .set("text-decoration", "none")
                .set("color", "#ffffff")
                .set("font-weight", "600")
                .set("font-size", "1.1rem")
                .set("transition", "all 0.3s cubic-bezier(0.4, 0, 0.2, 1)")
                .set("display", "block")
                .set("position", "relative");

        // Add hover effects
        addHoverEffect(homeLink);
        addHoverEffect(eventsLink);
        addHoverEffect(loginLink);

        VerticalLayout drawerContent = new VerticalLayout(homeLink, eventsLink, loginLink);
        drawerContent.setPadding(true);
        drawerContent.setSpacing(false);
        drawerContent.getStyle()
                .set("background", "linear-gradient(180deg, #141414 0%, #000000 100%)")
                .set("height", "100%")
                .set("padding", "2rem 1rem");

        addToDrawer(drawerContent);
    }

    private void addHoverEffect(RouterLink link) {
        link.getElement().addEventListener("mouseenter", e -> {
            link.getStyle()
                    .set("background", "linear-gradient(45deg, #405de6, #5851db, #833ab4, #c13584, #e1306c, #fd1d1d)")
                    .set("color", "white")
                    .set("transform", "translateX(8px) scale(1.02)")
                    .set("box-shadow", "0 4px 16px rgba(102, 126, 234, 0.4)");
        });
        link.getElement().addEventListener("mouseleave", e -> {
            link.getStyle()
                    .set("background", "rgba(255, 255, 255, 0.05)")
                    .set("color", "#ffffff")
                    .set("transform", "translateX(0) scale(1)")
                    .set("box-shadow", "none");
        });
    }
}