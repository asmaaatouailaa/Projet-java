package com.asmaa.views;

import com.asmaa.entities.User;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.core.context.SecurityContextHolder;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Mon Profil")
@RolesAllowed({"CLIENT", "ORGANIZER", "ADMIN"})
public class ProfileView extends VerticalLayout {

    private final UserService userService;

    private final TextField nomField = new TextField("Nom");
    private final TextField prenomField = new TextField("Prénom");
    private final EmailField emailField = new EmailField("Email");
    private final TextField telephoneField = new TextField("Téléphone");

    private final PasswordField currentPasswordField = new PasswordField("Mot de passe actuel");
    private final PasswordField newPasswordField = new PasswordField("Nouveau mot de passe");
    private final PasswordField confirmPasswordField = new PasswordField("Confirmer le nouveau mot de passe");

    private final Button saveProfileButton = new Button("Enregistrer les modifications");
    private final Button changePasswordButton = new Button("Changer le mot de passe");
    private final Button deactivateButton = new Button("Désactiver mon compte");

    private final Binder<User> profileBinder = new Binder<>(User.class);
    private User currentUser;

    public ProfileView(UserService userService) {
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Mon Profil");
        title.getStyle().set("margin-top", "0");

        loadUserData();
        configureForm();
        configurePasswordForm();

        VerticalLayout profileSection = createProfileSection();
        VerticalLayout passwordSection = createPasswordSection();
        VerticalLayout statsSection = createStatsSection();

        add(title, profileSection, passwordSection, statsSection);
    }

    private void loadUserData() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            currentUser = userService.findByEmail(email);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement du profil", 3000,
                    Notification.Position.TOP_CENTER);
        }
    }

    private void configureForm() {
        nomField.setRequired(true);
        prenomField.setRequired(true);
        emailField.setRequired(true);
        emailField.setReadOnly(true); // Email ne peut pas être modifié

        profileBinder.forField(nomField)
                .asRequired("Le nom est requis")
                .bind(User::getNom, User::setNom);

        profileBinder.forField(prenomField)
                .asRequired("Le prénom est requis")
                .bind(User::getPrenom, User::setPrenom);

        profileBinder.forField(telephoneField)
                .bind(User::getTelephone, User::setTelephone);

        if (currentUser != null) {
            profileBinder.readBean(currentUser);
        }

        saveProfileButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveProfileButton.addClickListener(e -> saveProfile());
    }

    private void configurePasswordForm() {
        newPasswordField.setRequired(true);
        confirmPasswordField.setRequired(true);

        changePasswordButton.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        changePasswordButton.addClickListener(e -> changePassword());
    }

    private VerticalLayout createProfileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)");

        H3 sectionTitle = new H3("Informations personnelles");
        sectionTitle.getStyle().set("margin-top", "0");

        FormLayout form = new FormLayout();
        form.add(nomField, prenomField, emailField, telephoneField);

        section.add(sectionTitle, form, saveProfileButton);
        return section;
    }

    private VerticalLayout createPasswordSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("margin-top", "var(--lumo-space-m)");

        H3 sectionTitle = new H3("Changement de mot de passe");
        sectionTitle.getStyle().set("margin-top", "0");

        FormLayout form = new FormLayout();
        form.add(currentPasswordField, newPasswordField, confirmPasswordField);

        section.add(sectionTitle, form, changePasswordButton);
        return section;
    }

    private VerticalLayout createStatsSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(true);
        section.getStyle()
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "var(--lumo-base-color)")
                .set("margin-top", "var(--lumo-space-m)");

        H3 sectionTitle = new H3("Statistiques personnelles");
        sectionTitle.getStyle().set("margin-top", "0");

        try {
            if (currentUser != null) {
                var stats = userService.getUserStatistics(currentUser.getId());
                com.vaadin.flow.component.html.Span statsText = new com.vaadin.flow.component.html.Span(
                        String.format("Réservations: %d | Événements créés: %d | Montant dépensé: %.2f DH",
                                ((Number) stats.getOrDefault("totalReservations", 0)).longValue(),
                                ((Number) stats.getOrDefault("totalEventsCreated", 0)).longValue(),
                                ((Number) stats.getOrDefault("totalSpent", 0.0)).doubleValue())
                );
                section.add(sectionTitle, statsText);
            }
        } catch (Exception e) {
            section.add(sectionTitle, new com.vaadin.flow.component.html.Span("Erreur lors du chargement"));
        }

        // Bouton désactivation
        deactivateButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        deactivateButton.addClickListener(e -> showDeactivateDialog());

        section.add(deactivateButton);
        return section;
    }

    private void saveProfile() {
        if (profileBinder.validate().isOk()) {
            try {
                profileBinder.writeBean(currentUser);
                userService.updateUser(currentUser.getId(), currentUser.getNom(), currentUser.getPrenom(),
                        currentUser.getTelephone());
                Notification.show("Profil mis à jour avec succès", 3000,
                        Notification.Position.TOP_CENTER);
            } catch (Exception e) {
                Notification.show("Erreur lors de la mise à jour: " + e.getMessage(), 4000,
                        Notification.Position.TOP_CENTER);
            }
        }
    }

    private void changePassword() {
        String currentPassword = currentPasswordField.getValue();
        String newPassword = newPasswordField.getValue();
        String confirmPassword = confirmPasswordField.getValue();

        if (newPassword == null || newPassword.length() < 8) {
            Notification.show("Le nouveau mot de passe doit contenir au moins 8 caractères", 3000,
                    Notification.Position.TOP_CENTER);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Notification.show("Les mots de passe ne correspondent pas", 3000,
                    Notification.Position.TOP_CENTER);
            return;
        }

        try {
            userService.changePassword(currentUser.getId(), currentPassword, newPassword);
            Notification.show("Mot de passe changé avec succès", 3000,
                    Notification.Position.TOP_CENTER);
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
        } catch (RuntimeException e) {
            Notification.show(e.getMessage(), 4000, Notification.Position.TOP_CENTER);
        }
    }

    private void showDeactivateDialog() {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Désactiver le compte");
        dialog.setText("Êtes-vous sûr de vouloir désactiver votre compte ? Cette action peut être annulée par un administrateur.");
        dialog.setConfirmText("Désactiver");
        dialog.setCancelText("Annuler");
        dialog.setConfirmButtonTheme("error primary");

        dialog.addConfirmListener(e -> {
            try {
                userService.deactivateUser(currentUser.getId());
                Notification.show("Compte désactivé", 3000, Notification.Position.TOP_CENTER);
                UI.getCurrent().getPage().reload();
            } catch (Exception ex) {
                Notification.show("Erreur: " + ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        });

        dialog.open();
    }
}
