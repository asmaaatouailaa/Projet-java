package com.asmaa.views.auth;

import com.asmaa.services.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("forgot-password")
@PageTitle("Mot de passe oublié")
@AnonymousAllowed
public class ForgotPasswordView extends VerticalLayout {

    private final EmailField emailField = new EmailField("Email");
    private final Button submitButton = new Button("Envoyer le lien de réinitialisation");
    private final Button backButton = new Button("← Retour à la connexion");
    
    private final UserService userService;

    public ForgotPasswordView(UserService userService) {
        this.userService = userService;
        
        addClassName("forgot-password-view");
        addClassName("fade-in");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("padding", "2rem");

        // Modern card container
        VerticalLayout card = new VerticalLayout();
        card.setWidth("450px");
        card.setPadding(true);
        card.getStyle()
                .set("background", "white")
                .set("border-radius", "1.5rem")
                .set("box-shadow", "0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)")
                .set("padding", "3rem")
                .set("max-width", "90%");

        // Header section
        VerticalLayout headerSection = new VerticalLayout();
        headerSection.setPadding(false);
        headerSection.setSpacing(false);
        headerSection.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Mot de passe oublié");
        title.getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("font-size", "2.5rem")
                .set("font-weight", "700")
                .set("margin", "0 0 0.5rem 0")
                .set("text-align", "center");

        Paragraph subtitle = new Paragraph("Entrez votre adresse email et nous vous enverrons un lien pour réinitialiser votre mot de passe");
        subtitle.getStyle()
                .set("color", "#64748b")
                .set("font-size", "1rem")
                .set("margin", "0")
                .set("text-align", "center")
                .set("line-height", "1.5");

        headerSection.add(title, subtitle);
        card.add(headerSection);

        // Configure email field
        emailField.setWidthFull();
        emailField.setPlaceholder("votre.email@exemple.com");
        emailField.setRequired(true);
        emailField.setRequiredIndicatorVisible(true);
        emailField.getStyle()
                .set("margin-top", "2rem");

        // Configure submit button
        submitButton.setWidthFull();
        submitButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);
        submitButton.getStyle()
                .set("margin-top", "1.5rem")
                .set("padding", "0.75rem")
                .set("font-weight", "600")
                .set("font-size", "1rem");
        
        submitButton.addClickListener(e -> handlePasswordReset());

        // Back button
        backButton.getStyle()
                .set("margin-top", "1rem")
                .set("background", "transparent")
                .set("color", "#64748b")
                .set("border", "none")
                .set("font-weight", "500")
                .set("cursor", "pointer");
        backButton.addClickListener(e -> UI.getCurrent().navigate("login"));
        backButton.getElement().addEventListener("mouseenter", ev -> {
            backButton.getStyle().set("color", "#667eea");
        });
        backButton.getElement().addEventListener("mouseleave", ev -> {
            backButton.getStyle().set("color", "#64748b");
        });

        // Login link
        Anchor loginLink = new Anchor("login", "Vous vous souvenez de votre mot de passe ? Se connecter");
        loginLink.getStyle()
                .set("margin-top", "1.5rem")
                .set("font-size", "0.95rem")
                .set("color", "#667eea")
                .set("text-decoration", "none")
                .set("font-weight", "500")
                .set("text-align", "center")
                .set("display", "block")
                .set("transition", "all 0.2s ease");
        loginLink.getElement().addEventListener("mouseenter", ev -> {
            loginLink.getStyle().set("color", "#764ba2");
            loginLink.getStyle().set("text-decoration", "underline");
        });
        loginLink.getElement().addEventListener("mouseleave", ev -> {
            loginLink.getStyle().set("color", "#667eea");
            loginLink.getStyle().set("text-decoration", "none");
        });

        card.add(emailField, submitButton, loginLink, backButton);
        add(card);
    }

    private void handlePasswordReset() {
        if (emailField.getValue() == null || emailField.getValue().isEmpty()) {
            Notification.show("Veuillez entrer votre adresse email", 3000,
                    Notification.Position.TOP_CENTER);
            return;
        }

        if (!emailField.isInvalid()) {
            String email = emailField.getValue();
            
            try {
                // Check if user exists
                userService.findByEmail(email);
                
                // TODO: Implement actual password reset logic
                // For now, just show a success message
                Notification.show(
                    "Si un compte existe avec cet email, un lien de réinitialisation a été envoyé.",
                    5000,
                    Notification.Position.TOP_CENTER
                );
                
                // Clear the field
                emailField.clear();
                
            } catch (RuntimeException ex) {
                // User doesn't exist, but don't reveal this for security
                Notification.show(
                    "Si un compte existe avec cet email, un lien de réinitialisation a été envoyé.",
                    5000,
                    Notification.Position.TOP_CENTER
                );
                emailField.clear();
            }
        } else {
            Notification.show("Veuillez entrer une adresse email valide", 3000,
                    Notification.Position.TOP_CENTER);
        }
    }
}

