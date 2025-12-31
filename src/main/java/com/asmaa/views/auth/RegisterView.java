package com.asmaa.views.auth;

import com.asmaa.entities.enums.UserRole;
import com.asmaa.services.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("register")
@PageTitle("Inscription")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {

    private final TextField firstName = new TextField("Prénom");
    private final TextField lastName = new TextField("Nom");
    private final EmailField email = new EmailField("Email");
    private final PasswordField password = new PasswordField("Mot de passe");
    private final PasswordField confirmPassword = new PasswordField("Confirmer le mot de passe");
    private final TextField phone = new TextField("Téléphone");

    private final Button registerButton = new Button("S'inscrire");
    private final Button backButton = new Button("Retour à la connexion");

    private final Binder<UserRegistration> binder = new Binder<>(UserRegistration.class);

    private final UserService userService;

    public RegisterView(UserService userService) {
        this.userService = userService;
        addClassName("register-view");
        addClassName("fade-in");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("padding", "2rem")
                .set("min-height", "100vh") // Changed from height: 100vh
                .set("overflow-y", "auto") // Changed from hidden to allow scrolling
                .set("overflow-x", "hidden");

        // Configure fields
        configureFields();
        setupValidation();

        // Modern card container
        VerticalLayout card = new VerticalLayout();
        card.setWidth("500px");
        card.setPadding(true);
        card.getStyle()
                .set("background", "white")
                .set("border-radius", "1.5rem")
                .set("box-shadow", "0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)")
                .set("padding", "3rem")
                .set("max-width", "90%")
                .set("overflow", "visible"); // Changed from hidden to allow content to be visible

        // Header section
        VerticalLayout headerSection = new VerticalLayout();
        headerSection.setPadding(false);
        headerSection.setSpacing(false);
        headerSection.setAlignItems(Alignment.CENTER);

        // Removed H1 "Créer un compte" as requested
        Paragraph subtitle = new Paragraph("Rejoignez notre plateforme de réservation");
        subtitle.getStyle()
                .set("color", "#64748b")
                .set("font-size", "1.1rem")
                .set("margin", "0")
                .set("text-align", "center");

        headerSection.add(subtitle);

        // Form layout with modern styling
        VerticalLayout formLayout = new VerticalLayout();
        formLayout.setPadding(false);
        formLayout.setSpacing(true);
        formLayout.getStyle().set("margin-top", "2rem");

        // Style all input fields
        firstName.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid #e2e8f0");
        lastName.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid #e2e8f0");
        email.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid #e2e8f0");
        phone.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid #e2e8f0");
        password.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid #e2e8f0");
        confirmPassword.getStyle()
                .set("border-radius", "0.75rem")
                .set("border", "2px solid #e2e8f0");

        // Modern register button
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.setWidthFull();
        registerButton.getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("border", "none")
                .set("border-radius", "0.75rem")
                .set("padding", "1rem")
                .set("font-weight", "600")
                .set("font-size", "1.1rem")
                .set("margin-top", "1rem")
                .set("box-shadow", "0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)")
                .set("transition", "all 0.3s ease");
        registerButton.addClickListener(e -> registerUser());
        registerButton.getElement().addEventListener("mouseenter", e -> {
            registerButton.getStyle().set("transform", "translateY(-2px)");
            registerButton.getStyle().set("box-shadow", "0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05)");
        });
        registerButton.getElement().addEventListener("mouseleave", e -> {
            registerButton.getStyle().set("transform", "translateY(0)");
            registerButton.getStyle().set("box-shadow", "0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)");
        });

        backButton.addClickListener(e -> UI.getCurrent().navigate("login"));
        backButton.getStyle()
                .set("margin-top", "0.5rem")
                .set("background", "transparent")
                .set("color", "#64748b")
                .set("border", "none")
                .set("font-weight", "500");

        // Login link
        Anchor loginLink = new Anchor("login", "Déjà un compte ? Se connecter");
        loginLink.getStyle()
                .set("margin-top", "1rem")
                .set("font-size", "0.95rem")
                .set("color", "#667eea")
                .set("text-decoration", "none")
                .set("font-weight", "500")
                .set("text-align", "center")
                .set("display", "block");
        loginLink.getElement().addEventListener("mouseenter", e -> {
            loginLink.getStyle().set("color", "#764ba2");
            loginLink.getStyle().set("text-decoration", "underline");
        });
        loginLink.getElement().addEventListener("mouseleave", e -> {
            loginLink.getStyle().set("color", "#667eea");
            loginLink.getStyle().set("text-decoration", "none");
        });

        formLayout.add(
                firstName, lastName, email, phone, password, confirmPassword,
                registerButton, backButton, loginLink
        );

        card.add(headerSection, formLayout);
        add(card);
    }

    private void configureFields() {
        firstName.setRequired(true);
        firstName.setClearButtonVisible(true);

        lastName.setRequired(true);
        lastName.setClearButtonVisible(true);

        email.setRequired(true);
        email.setClearButtonVisible(true);

        phone.setClearButtonVisible(true);
        phone.setPlaceholder("Optionnel");

        password.setRequired(true);
        password.setRevealButtonVisible(true);

        confirmPassword.setRequired(true);
        confirmPassword.setRevealButtonVisible(true);
    }

    private void setupValidation() {
        binder.forField(firstName)
                .asRequired("Le prénom est requis")
                .bind(UserRegistration::getFirstName, UserRegistration::setFirstName);

        binder.forField(lastName)
                .asRequired("Le nom est requis")
                .bind(UserRegistration::getLastName, UserRegistration::setLastName);

        binder.forField(email)
                .asRequired("L'email est requis")
                .withValidator(new EmailValidator("Format d'email invalide"))
                .bind(UserRegistration::getEmail, UserRegistration::setEmail);

        binder.forField(password)
                .asRequired("Le mot de passe est requis")
                .withValidator(pass -> pass.length() >= 8, "Le mot de passe doit contenir au moins 8 caractères")
                .bind(UserRegistration::getPassword, UserRegistration::setPassword);

        // Custom validator for password confirmation
        binder.forField(confirmPassword)
                .asRequired("Veuillez confirmer votre mot de passe")
                .withValidator(
                        confirm -> confirm.equals(password.getValue()),
                        "Les mots de passe ne correspondent pas"
                )
                .bind(UserRegistration::getConfirmPassword, UserRegistration::setConfirmPassword);
    }

    private void registerUser() {
        if (binder.validate().isOk()) {
            UserRegistration registration = new UserRegistration();
            binder.writeBeanIfValid(registration);

            try {
                userService.registerUser(
                        registration.getLastName(),
                        registration.getFirstName(),
                        registration.getEmail(),
                        registration.getPassword(),
                        UserRole.CLIENT
                );
                Notification.show("Inscription réussie ! Vous pouvez maintenant vous connecter.",
                        3000, Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate("login");
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 4000,
                        Notification.Position.TOP_CENTER);
            }
        } else {
            Notification.show("Veuillez corriger les erreurs dans le formulaire",
                    3000, Notification.Position.TOP_CENTER);
        }
    }

    // Inner class for registration data
    public static class UserRegistration {
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String password;
        private String confirmPassword;

        // Getters and setters
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }
}