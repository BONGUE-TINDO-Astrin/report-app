package com.belife.report_app.gui.controller;

import com.belife.report_app.dto.RoleDto;
import com.belife.report_app.dto.UserDto;
import com.belife.report_app.gui.system.SpringFXMLLoader;
import com.belife.report_app.service.RoleService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class RolesController {

    private final RoleService roleService;
    private final SpringFXMLLoader springFXMLLoader; // Permet de charger la popup

    @FXML
    private TableView<RoleDto> rolesTable;
    @FXML private TableColumn<RoleDto, String> colName;
    @FXML private TableColumn<RoleDto, String> colDescription;
    @FXML private TableColumn<RoleDto, Void> colActions; // Colonne spéciale pour les boutons

    // Cette liste est "Observable", si on ajoute un élément dedans, le tableau se met à jour tout seul !
    private final ObservableList<RoleDto> rolesList = FXCollections.observableArrayList();

    public RolesController(RoleService roleService, SpringFXMLLoader springFXMLLoader) {
        this.roleService = roleService;
        this.springFXMLLoader = springFXMLLoader;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadUsers();
    }

    @FXML
    public void handleNewRole() {
        openRoleForm(null);
    }

    private void handleEditRole(RoleDto dto) {
        openRoleForm(dto); // On passe le role pour "Modification"
    }

    private void loadUsers() {
        rolesList.clear();
        List<RoleDto> dtos = roleService.getAllRoles();
        rolesList.addAll(dtos);
        rolesTable.setItems(rolesList);
    }

    private void setupTableColumns() {
        // Liaison des colonnes avec les attributs du DTO
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        // CONFIGURATION DE LA COLONNE ACTIONS (Boutons Modifier / Supprimer)
        addActionsButtonsToTable();
    }

    private void addActionsButtonsToTable() {
        Callback<TableColumn<RoleDto, Void>, TableCell<RoleDto, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<RoleDto, Void> call(final TableColumn<RoleDto, Void> param) {
                return new TableCell<>() {

                    private final Button btnEdit = new Button("Modifier");
                    private final Button btnDelete = new Button("Supprimer");

                    {
                        // Style simple des boutons
                        btnEdit.setStyle("-fx-background-color: -app-color-success; -fx-text-fill: -app-text-sidebar; -fx-font-size: 10px;");
                        btnDelete.setStyle("-fx-background-color: -app-color-danger; -fx-text-fill: -app-text-sidebar; -fx-font-size: 10px;");
//                        btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 10px;");
//                        btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 10px;");

                         // Action Modifier
                        btnEdit.setOnAction(event -> {
                            RoleDto dto = getTableView().getItems().get(getIndex());
                            handleEditRole(dto);
                        });

                         // Action Supprimer
                        btnDelete.setOnAction(event -> {
                            RoleDto dto = getTableView().getItems().get(getIndex());
                            handleDeleteRole(dto);
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            HBox buttons = new HBox(5, btnEdit, btnDelete);
                            setGraphic(buttons);
                        }
                    }
                };
            }
        };
        colActions.setCellFactory(cellFactory);
    }

    // --- Actions ---
    private void handleDeleteRole(RoleDto dto) {
        // On demande confirmation avant de supprimer
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Suppression");
        alert.setHeaderText("Supprimer le role " + dto.getName() + " ?");
        alert.setContentText("Cette action est irréversible.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    roleService.deleteRole(dto.getId());
                    rolesList.remove(dto); // Mise à jour immédiate du tableau
                } catch (Exception e) {
                    showError("Erreur lors de la suppression", e.getMessage());
                }
            }
        });
    }

    private void openRoleForm(RoleDto dto) {
        try {
            // 1. On charge via le helper mis à jour
            var loader = springFXMLLoader.loadAndGetLoader("/fxml/private/role-form.fxml");
            Parent view = loader.getRoot();
            RoleFormController controller = loader.getController();

            // 2. On passe les données (ou null)
            controller.initData(dto);

            // 3. On crée la fenêtre (Stage)
            Stage stage = new Stage();
            stage.setTitle(dto == null ? "Création Rôle" : "Modification Rôle");
            stage.setScene(new Scene(view));

            // 4. CONFIGURATION MODALE (Bloque la fenêtre derrière)
            stage.initModality(Modality.APPLICATION_MODAL);

            // 5. On affiche et ON ATTEND que ça ferme
            stage.showAndWait();

            // 6. Quand la fenêtre est fermée, on rafraichit le tableau
            loadUsers();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'ouvrir le formulaire : " + e.getMessage());
        }
    }

    // Petites méthodes utilitaires pour afficher des popups
    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
