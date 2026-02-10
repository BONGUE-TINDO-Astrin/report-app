package com.belife.report_app.gui.controller;

import com.belife.report_app.dto.RoleDto;
import com.belife.report_app.dto.UserDto;
import com.belife.report_app.service.RoleService;
import com.belife.report_app.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;
import org.springframework.stereotype.Controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class UserFormController {

    private final UserService userService;
    private final RoleService roleService; // On injecte le service des rôles

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private FlowPane rolesContainer;

    private Long userIdToEdit = null; // Si null = Création, sinon = Modification


    public UserFormController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @FXML
    public void initialize() {
        // On ne fait rien ici au démarrage car on veut recharger les rôles
        // à chaque ouverture de la fenêtre (au cas où un rôle a été ajouté entre temps)
    }

    /**
     * Méthode appelée par la liste pour passer les données à modifier.
     */
    public void initData(UserDto user) {

        // 1. D'abord on charge les rôles dynamiquement
        loadRolesCheckboxes();

        if (user != null) {
            // --- MODE MODIFICATION ---
            this.userIdToEdit = user.getId();
            this.usernameField.setText(user.getUsername());
            this.emailField.setText(user.getEmail());
            this.passwordField.setText(""); // On vide le mot de passe par sécurité (on ne l'affiche pas)

            // Cocher les rôles existants
            if (user.getRoles() != null) {
                Set<String> userRoleNames = user.getRoles().stream()
                        .map(RoleDto::getName)
                        .collect(Collectors.toSet());

                for (var node : rolesContainer.getChildren()) {
                    CheckBox cb = (CheckBox) node;
                    RoleDto checkboxRole = (RoleDto) cb.getUserData();
                    if (userRoleNames.contains(checkboxRole.getName())) {
                        cb.setSelected(true);
                    }
                }
            }
        } else {
            // --- MODE CRÉATION (Le Reset Important !) ---
            this.userIdToEdit = null; // TRES IMPORTANT : On oublie l'ID précédent

            // On vide tous les champs visuels
            this.usernameField.setText("");
            this.emailField.setText("");
            this.passwordField.setText("");

            // On décoche toutes les cases
            for (var node : rolesContainer.getChildren()) {
                CheckBox cb = (CheckBox) node;
                cb.setSelected(false);
            }
        }
    }

    @FXML
    public void saveUser() {
        try {
            // 1. Validation basique
            if (usernameField.getText().isEmpty()) {
                showAlert("Erreur", "Le nom d'utilisateur est obligatoire.");
                return;
            }

            // 2. Construction du DTO
            UserDto dto = new UserDto();
            dto.setUsername(usernameField.getText());
            dto.setEmail(emailField.getText());
            dto.setPassword(passwordField.getText());

            // Récupération des rôles cochés
            Set<RoleDto> selectedRoles = new HashSet<>();
            for (var node : rolesContainer.getChildren()) {
                CheckBox cb = (CheckBox) node;
                if (cb.isSelected()) {
                    selectedRoles.add((RoleDto) cb.getUserData());
                }
            }
            dto.setRoles(selectedRoles);

            // 3. Appel au Service (Create ou Update)
            if (userIdToEdit == null) {
                // Création
                if (passwordField.getText().isEmpty()) {
                    showAlert("Erreur", "Le mot de passe est obligatoire pour un nouvel utilisateur.");
                    return;
                }
                userService.createUser(dto);
            } else {
                // Modification
                userService.updateUser(userIdToEdit, dto);
            }

            // 4. Fermer la fenêtre
            closeWindow();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur technique", e.getMessage());
        }
    }

    @FXML
    public void closeWindow() {
        // On récupère le Stage (la fenêtre) via un composant et on ferme
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    // On crée une méthode helper pour charger les checkbox
    private void loadRolesCheckboxes() {
        rolesContainer.getChildren().clear();
        List<RoleDto> availableRoles = roleService.getAllRoles(); // Appel dynamique DB

        for (RoleDto role : availableRoles) {
            CheckBox cb = new CheckBox(role.getName()); // Affiche "ADMIN"
            cb.setUserData(role); // Stocke l'objet RoleDto entier

            // Petit style pour faire "pro"
            cb.setStyle("-fx-padding: 5; -fx-background-color: #f0f2f5; -fx-background-radius: 3;");

            rolesContainer.getChildren().add(cb);
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
