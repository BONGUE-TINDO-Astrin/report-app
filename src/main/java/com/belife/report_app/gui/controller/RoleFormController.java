package com.belife.report_app.gui.controller;

import com.belife.report_app.dto.RoleDto;
import com.belife.report_app.service.RoleService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.stereotype.Controller;

@Controller
public class RoleFormController {

    private final RoleService roleService; // On injecte le service des rôles

    @FXML private TextField nameField;
    @FXML private TextArea descField;

    private Long roleToEdit = null; // Si null = Création, sinon = Modification

    public RoleFormController(RoleService roleService) {
        this.roleService = roleService;
    }

    @FXML
    public void initialize() {
    }

    @FXML
    public void closeWindow() {
        // On récupère le Stage (la fenêtre) via un composant et on ferme
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void saveRole() {
        try {
            // 1. Validation basique
            if (nameField.getText().isEmpty()) {
                showAlert("Erreur", "Le nom du role est obligatoire.");
                return;
            }

            // 2. Construction du DTO
            RoleDto dto = new RoleDto();
            dto.setName(nameField.getText());
            dto.setDescription(descField.getText());

            // 3. Appel au Service (Create ou Update)
            if (roleToEdit == null) {
                // Création
                if (descField.getText().isEmpty()) {
                    showAlert("Erreur", "La description est obligatoire pour un nouveau role.");
                    return;
                }
                roleService.saveRole(dto);
            } else {
                // Modification
                roleService.updateRole(roleToEdit, dto);
            }

            // 4. Fermer la fenêtre
            closeWindow();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur technique", e.getMessage());
        }
    }

    /**
     * Méthode appelée par la liste pour passer les données à modifier.
     */
    public void initData(RoleDto role) {

        if (role != null) {
            // --- MODE MODIFICATION ---
            this.roleToEdit = role.getId();
            this.nameField.setText(role.getName());
            this.descField.setText(role.getDescription());
        } else {
            // --- MODE CRÉATION (Le Reset Important !) ---
            this.roleToEdit = null; // TRES IMPORTANT : On oublie l'ID précédent

            // On vide tous les champs visuels
            this.nameField.setText("");
            this.descField.setText("");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
