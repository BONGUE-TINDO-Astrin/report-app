package com.belife.report_app.gui.controller;

import com.belife.report_app.gui.system.NavigationManager;
import com.belife.report_app.gui.util.DialogUtil;
import com.belife.report_app.security.AuthenticationService;
import com.belife.report_app.security.SecurityUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Accordion;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import org.springframework.stereotype.Controller;

@Controller
public class SidebarController {

    private final NavigationManager navigationManager;
    private final AuthenticationService authentService;

    // On injecte les boutons définis dans le FXML via leur fx:id
    @FXML private Button btnDashboard;
    @FXML private Button btnReports;
    @FXML private Accordion adminMenu;
    @FXML private Button btnUsers;
    @FXML private Button btnRoles;

    // Pour mémoriser quel bouton est allumé.
    // Au démarrage, c'est le dashboard (défini dans le FXML avec la classe par défaut).
    private Button currentActiveButton;

    // Constantes des classes CSS
    private static final String STYLE_NAV_ACTIVE = "nav-btn-active";
    private static final String STYLE_SUBMENU_ACTIVE = "submenu-btn-active";

    public SidebarController(NavigationManager navigationManager, AuthenticationService authentService) {
        this.navigationManager = navigationManager;
        this.authentService = authentService;
    }

    @FXML
    public void initialize() {
        if (!SecurityUtils.hasRole("ADMIN")) {
            adminMenu.setVisible(false);
            adminMenu.setManaged(false); // Retire l'espace vide
        }
        // Initialisation : On dit que le dashboard est le bouton actif par défaut
        this.currentActiveButton = btnDashboard;
    }

    @FXML
    public void goToDashboard() {
        setActive(btnDashboard, false); // false car c'est un menu principal
        // Charge /fxml/private/dashboard.fxml au centre
        navigationManager.navigateInternal("dashboard");
    }

    @FXML
    public void goToUsers() {
        setActive(btnUsers, true); // true car c'est un sous-menu
        // Charge /fxml/private/users.fxml au centre
        navigationManager.navigateInternal("users");
    }

    @FXML
    public void showRoles() {
        setActive(btnRoles, true);
        // Charge /fxml/private/roles.fxml au centre
        navigationManager.navigateInternal("roles");
    }

    @FXML
    public void logout() {
        DialogUtil.showConfirmation(
                "Déconnexion",
                "Voulez-vous vraiment quitter l'application ?",
                () -> {
                    authentService.logout();
                    navigationManager.showLoginScreen();
                }
        );
    }

    /**
     * Méthode générique pour gérer le changement de style visuel.
     * @param buttonClicked Le bouton sur lequel l'utilisateur vient de cliquer.
     * @param isSubmenu Est-ce un sous-menu (Utilisateurs) ou un menu principal (Dashboard) ?
     */
    private void setActive(Button buttonClicked, boolean isSubmenu) {
        // 1. Si on clique sur le bouton déjà actif, on ne fait rien
        if (currentActiveButton == buttonClicked) {
            return;
        }

        // 2. On "éteint" l'ancien bouton actif
        if (currentActiveButton != null) {
            // On retire les deux classes possibles pour être sûr
            currentActiveButton.getStyleClass().removeAll(STYLE_NAV_ACTIVE, STYLE_SUBMENU_ACTIVE);
        }

        // 3. On "allume" le nouveau bouton
        String styleToApply = isSubmenu ? STYLE_SUBMENU_ACTIVE : STYLE_NAV_ACTIVE;
        if (!buttonClicked.getStyleClass().contains(styleToApply)) {
            buttonClicked.getStyleClass().add(styleToApply);
        }

        // 4. On met à jour la référence
        currentActiveButton = buttonClicked;
    }
}