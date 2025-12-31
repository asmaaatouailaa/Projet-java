package com.asmaa.views.admin;

import com.asmaa.entities.User;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.services.UserService;
import com.asmaa.views.components.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Gestion des Utilisateurs")
@RolesAllowed("ADMIN")
public class UserManagementView extends VerticalLayout {

    private final UserService userService;

    private final Grid<User> grid = new Grid<>(User.class, false);
    private ListDataProvider<User> dataProvider;

    private final TextField searchField = new TextField("Rechercher");
    private final ComboBox<UserRole> roleFilter = new ComboBox<>("Filtrer par rôle");
    private final ComboBox<Boolean> statusFilter = new ComboBox<>("Filtrer par statut");

    public UserManagementView(UserService userService) {
        this.userService = userService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Gestion des utilisateurs");
        title.getStyle().set("margin-top", "0");

        configureFilters();
        configureGrid();
        loadUsers();

        add(title, createToolbar(), grid);
    }

    private void configureFilters() {
        searchField.setPlaceholder("Nom ou email");
        searchField.setPrefixComponent(new com.vaadin.flow.component.icon.Icon(VaadinIcon.SEARCH));
        searchField.addValueChangeListener(e -> applyFilters());

        roleFilter.setItems(UserRole.values());
        roleFilter.setPlaceholder("Tous les rôles");
        roleFilter.addValueChangeListener(e -> applyFilters());

        statusFilter.setItems(true, false);
        statusFilter.setItemLabelGenerator(b -> b ? "Actif" : "Inactif");
        statusFilter.setPlaceholder("Tous les statuts");
        statusFilter.addValueChangeListener(e -> applyFilters());
    }

    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setSpacing(true);

        toolbar.add(searchField, roleFilter, statusFilter);
        return toolbar;
    }

    private void configureGrid() {
        grid.setSizeFull();

        grid.addColumn(u -> u.getPrenom() + " " + u.getNom())
                .setHeader("Nom complet")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(User::getEmail)
                .setHeader("Email")
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(u -> u.getRole() != null ? u.getRole().name() : "")
                .setHeader("Rôle")
                .setAutoWidth(true);

        grid.addColumn(User::getDateInscription)
                .setHeader("Date d'inscription")
                .setAutoWidth(true);

        grid.addColumn(u -> u.getActif() != null && u.getActif() ? "Actif" : "Inactif")
                .setHeader("Statut")
                .setAutoWidth(true);

        grid.addComponentColumn(this::buildActionsColumn)
                .setHeader("Actions")
                .setAutoWidth(true);
    }

    private HorizontalLayout buildActionsColumn(User user) {
        Button activate = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.CHECK));
        activate.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_TERTIARY);
        activate.getElement().setProperty("title", user.getActif() ? "Désactiver" : "Activer");
        activate.addClickListener(e -> {
            try {
                if (user.getActif()) {
                    userService.deactivateUser(user.getId());
                    Notification.show("Utilisateur désactivé", 3000, Notification.Position.TOP_CENTER);
                } else {
                    userService.activateUser(user.getId());
                    Notification.show("Utilisateur activé", 3000, Notification.Position.TOP_CENTER);
                }
                loadUsers();
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        });

        Button changeRole = new Button(new com.vaadin.flow.component.icon.Icon(VaadinIcon.USER_STAR));
        changeRole.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        changeRole.getElement().setProperty("title", "Changer le rôle");
        changeRole.addClickListener(e -> showChangeRoleDialog(user));

        return new HorizontalLayout(activate, changeRole);
    }

    private void showChangeRoleDialog(User user) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Changer le rôle");
        dialog.setText("Sélectionnez le nouveau rôle pour " + user.getEmail());

        ComboBox<UserRole> roleCombo = new ComboBox<>("Rôle");
        roleCombo.setItems(UserRole.values());
        roleCombo.setValue(user.getRole());

        VerticalLayout content = new VerticalLayout(roleCombo);
        dialog.add(content);

        dialog.setConfirmText("Changer");
        dialog.setCancelText("Annuler");
        dialog.addConfirmListener(e -> {
            try {
                // Note: Il faudrait ajouter une méthode changeUserRole dans UserService
                Notification.show("Fonctionnalité à implémenter", 3000, Notification.Position.TOP_CENTER);
            } catch (Exception ex) {
                Notification.show("Erreur: " + ex.getMessage(), 4000, Notification.Position.TOP_CENTER);
            }
        });

        dialog.open();
    }

    private void loadUsers() {
        try {
            List<User> users = userService.getAllUsers();
            dataProvider = new ListDataProvider<>(users);
            grid.setDataProvider(dataProvider);
        } catch (Exception e) {
            Notification.show("Erreur lors du chargement", 3000, Notification.Position.TOP_CENTER);
        }
    }

    private void applyFilters() {
        if (dataProvider == null) return;

        String search = searchField.getValue();
        UserRole role = roleFilter.getValue();
        Boolean status = statusFilter.getValue();

        dataProvider.clearFilters();

        if (search != null && !search.isBlank()) {
            dataProvider.addFilter(user -> {
                String searchLower = search.toLowerCase();
                String nom = user.getNom() != null ? user.getNom().toLowerCase() : "";
                String prenom = user.getPrenom() != null ? user.getPrenom().toLowerCase() : "";
                String email = user.getEmail() != null ? user.getEmail().toLowerCase() : "";
                return nom.contains(searchLower) || prenom.contains(searchLower) || email.contains(searchLower);
            });
        }

        if (role != null) {
            dataProvider.addFilter(user -> user.getRole() == role);
        }

        if (status != null) {
            dataProvider.addFilter(user -> user.getActif() != null && user.getActif().equals(status));
        }
    }
}
