package com.asmaa.views.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Connexion")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        addClassName("login-view");
        addClassName("fade-in");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("padding", "2rem")
                .set("height", "100vh")
                .set("max-height", "100vh")
                .set("overflow-y", "hidden")
                .set("overflow-x", "hidden");

        login.setAction("login");
        login.setForgotPasswordButtonVisible(false);

        // Customize login form labels
        login.setI18n(createLoginI18n());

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

        // Header with gradient text
        VerticalLayout headerSection = new VerticalLayout();
        headerSection.setPadding(false);
        headerSection.setSpacing(false);
        headerSection.setAlignItems(Alignment.CENTER);

        H1 title = new H1("Connexion");
        title.getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text")
                .set("font-size", "2.5rem")
                .set("font-weight", "700")
                .set("margin", "0 0 0.5rem 0")
                .set("text-align", "center");

        Paragraph subtitle = new Paragraph("Accédez à votre compte");
        subtitle.getStyle()
                .set("color", "#64748b")
                .set("font-size", "1.1rem")
                .set("margin", "0")
                .set("text-align", "center");

        headerSection.add(title, subtitle);
        card.add(headerSection);

        // Style the login form
        login.getStyle()
                .set("margin-top", "2rem")
                .set("width", "100%");

        // Forgot password link
        Anchor forgotPasswordLink = new Anchor("forgot-password", "Mot de passe oublié ?");
        forgotPasswordLink.getStyle()
                .set("margin-top", "1rem")
                .set("font-size", "0.9rem")
                .set("color", "#667eea")
                .set("text-decoration", "none")
                .set("font-weight", "500")
                .set("text-align", "center")
                .set("display", "block")
                .set("transition", "all 0.2s ease");
        forgotPasswordLink.getElement().addEventListener("mouseenter", e -> {
            forgotPasswordLink.getStyle().set("color", "#764ba2");
            forgotPasswordLink.getStyle().set("text-decoration", "underline");
        });
        forgotPasswordLink.getElement().addEventListener("mouseleave", e -> {
            forgotPasswordLink.getStyle().set("color", "#667eea");
            forgotPasswordLink.getStyle().set("text-decoration", "none");
        });


        // Register link with modern styling
        Anchor registerLink = new Anchor("register", "Pas encore de compte ? Créer un compte");
        registerLink.getStyle()
                .set("margin-top", "1.5rem")
                .set("font-size", "0.95rem")
                .set("color", "#667eea")
                .set("text-decoration", "none")
                .set("font-weight", "500")
                .set("text-align", "center")
                .set("display", "block")
                .set("transition", "all 0.2s ease");
        registerLink.getElement().addEventListener("mouseenter", e -> {
            registerLink.getStyle().set("color", "#764ba2");
            registerLink.getStyle().set("text-decoration", "underline");
        });
        registerLink.getElement().addEventListener("mouseleave", e -> {
            registerLink.getStyle().set("color", "#667eea");
            registerLink.getStyle().set("text-decoration", "none");
        });

        // Back to home button
        Button backButton = new Button("← Retour à l'accueil",
                e -> UI.getCurrent().navigate(""));
        backButton.getStyle()
                .set("margin-top", "1rem")
                .set("background", "transparent")
                .set("color", "#64748b")
                .set("border", "none")
                .set("font-weight", "500")
                .set("cursor", "pointer");
        backButton.getElement().addEventListener("mouseenter", e -> {
            backButton.getStyle().set("color", "#667eea");
        });
        backButton.getElement().addEventListener("mouseleave", e -> {
            backButton.getStyle().set("color", "#64748b");
        });

        card.add(login, forgotPasswordLink, registerLink, backButton);
        add(card);
    }

    private com.vaadin.flow.component.login.LoginI18n createLoginI18n() {
        com.vaadin.flow.component.login.LoginI18n i18n = com.vaadin.flow.component.login.LoginI18n.createDefault();

        com.vaadin.flow.component.login.LoginI18n.Form form = i18n.getForm();
        form.setTitle("Connexion");
        form.setUsername("Email");
        form.setPassword("Mot de passe");
        form.setSubmit("Se connecter");
        form.setForgotPassword("Mot de passe oublié ?");
        i18n.setForm(form);

        com.vaadin.flow.component.login.LoginI18n.ErrorMessage error = i18n.getErrorMessage();
        error.setTitle("Email ou mot de passe incorrect");
        error.setMessage("Vérifiez vos identifiants et réessayez.");
        i18n.setErrorMessage(error);

        return i18n;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Inform the user about an authentication error
        if (event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error")) {
            Notification.show("Email ou mot de passe incorrect", 3000,
                    Notification.Position.TOP_CENTER);
        }
    }
}