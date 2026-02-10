package com.belife.report_app.gui.controller;

import com.belife.report_app.dto.UserDto;
import com.belife.report_app.entity.User;
import com.belife.report_app.gui.system.SpringFXMLLoader;
import com.belife.report_app.gui.util.DialogUtil;
import com.belife.report_app.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.kordamp.ikonli.javafx.FontIcon;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class UsersController {

    private final UserService userService;
    private final SpringFXMLLoader springFXMLLoader; // Permet de charger la popup

    @FXML
    private TableView<UserDto> usersTable;
    @FXML private TableColumn<UserDto, String> colUsername;
    @FXML private TableColumn<UserDto, String> colEmail;
    @FXML private TableColumn<UserDto, String> colRoles; // On va utiliser getRolesString()
    @FXML private TableColumn<UserDto, Void> colActions; // Colonne spéciale pour les boutons

    // Cette liste est "Observable", si on ajoute un élément dedans, le tableau se met à jour tout seul !
    private final ObservableList<UserDto> usersList = FXCollections.observableArrayList();

    public UsersController(UserService userService, SpringFXMLLoader springFXMLLoader) {
        this.userService = userService;
        this.springFXMLLoader = springFXMLLoader;
    }

    @FXML
    public void initialize() {
        setupTableColumns();
        loadUsers();
    }

    private void setupTableColumns() {
        // Liaison des colonnes avec les attributs du DTO
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Pour les rôles, on appelle la méthode getRolesString() du DTO
        // Astuce : on mappe sur la "propriété fictive" rolesString si on avait un getter getRolesString
        // Mais PropertyValueFactory cherche getRolesString() si on met "rolesString"
        colRoles.setCellValueFactory(new PropertyValueFactory<>("rolesString"));

        // CONFIGURATION DE LA COLONNE ACTIONS (Boutons Modifier / Supprimer)
        addActionsButtonsToTable();
    }

    private void loadUsers() {
        usersList.clear();
        List<UserDto> dtos = userService.getAllUsers();
        usersList.addAll(dtos);
        usersTable.setItems(usersList);
    }

    private void addActionsButtonsToTable() {
        Callback<TableColumn<UserDto, Void>, TableCell<UserDto, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<UserDto, Void> call(final TableColumn<UserDto, Void> param) {
                // On crée une nouvelle Cellule ANONYME
                return new TableCell<>() {

                    // --- DÉPLACEMENT DES COMPOSANTS ICI ---
                    // Chaque cellule aura sa propre instance de boutons et de HBox
                    private final Button editBtn = new Button();
                    private final Button deleteBtn = new Button();
                    private final HBox pane = new HBox(10, editBtn, deleteBtn);

                    // Bloc d'initialisation (s'exécute à la création de CHAQUE cellule)
                    {
                        pane.setAlignment(Pos.CENTER);

                        // Setup Edit
                        editBtn.setGraphic(new FontIcon("fas-pen"));
                        editBtn.getStyleClass().addAll("table-action-btn", "btn-edit");
                        editBtn.setTooltip(new Tooltip("Modifier"));

                        // Setup Delete
                        deleteBtn.setGraphic(new FontIcon("fas-trash"));
                        deleteBtn.getStyleClass().addAll("table-action-btn", "btn-delete");
                        deleteBtn.setTooltip(new Tooltip("Supprimer"));
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty) {
                            setGraphic(null);
                        } else {
                            // Récupération de l'objet UserDto correspondant à la ligne
                            UserDto user = getTableView().getItems().get(getIndex());

                            // Définition des actions (C'est ici qu'on lie l'action à l'utilisateur spécifique)
                            editBtn.setOnAction(e -> handleEditUser(user));

                            deleteBtn.setOnAction(e -> DialogUtil.showConfirmation(
                                    "Suppression",
                                    "Voulez-vous supprimer " + user.getUsername() + " ?",
                                    () -> handleDeleteUser(user)
                            ));

                            setGraphic(pane);
                        }
                    }
                };
            }
        };

        colActions.setCellFactory(cellFactory);
    }

    // --- Actions ---
    private void handleDeleteUser(UserDto user) {
        try {
            userService.deleteUser(user.getId());
            usersList.remove(user); // Mise à jour immédiate du tableau
        } catch (Exception e) {
            showError("Erreur lors de la suppression", e.getMessage());
        }
    }

    @FXML
    public void handleNewUser() {
        openUserForm(null); // Null veut dire "Création"
    }

    private void handleEditUser(UserDto user) {
        openUserForm(user); // On passe l'utilisateur pour "Modification"
    }

    // Petites méthodes utilitaires pour afficher des popups
    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void openUserForm(UserDto user) {
        try {
            // 1. On charge via le helper mis à jour
            var loader = springFXMLLoader.loadAndGetLoader("/fxml/private/user-form.fxml");
            Parent view = loader.getRoot();
            UserFormController controller = loader.getController();

            // 2. On passe les données (ou null)
            controller.initData(user);

            // 3. On crée la fenêtre (Stage)
            Stage stage = new Stage();
            stage.setTitle(user == null ? "Création Utilisateur" : "Modification Utilisateur");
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

}
