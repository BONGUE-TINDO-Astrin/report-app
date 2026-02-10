package com.belife.report_app.gui.controller;

import com.belife.report_app.gui.system.NavigationManager;
import com.belife.report_app.security.AuthenticationService;
import com.belife.report_app.security.UserPrincipal;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.stereotype.Controller;

@Controller
public class LoginController {

    private final AuthenticationService authService;
    private final NavigationManager navigationManager;

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    // Injection du NavigationManager via le constructeur
    public LoginController(AuthenticationService authService, NavigationManager navigationManager) {
        this.authService = authService;
        this.navigationManager = navigationManager;
    }

    @FXML
    public void handleLogin() {
        try {
            // L'appel authentifie ET sauvegarde la session automatiquement grâce à l'étape 1
            UserPrincipal user = authService.authenticate(emailField.getText(), passwordField.getText());

            System.out.println("Utilisateur connecté : " + user.getUsername());

            // Redirection vers le tableau de bord
            navigationManager.showPrivateInterface();

        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
//            playShakeAnimation(emailField);
        }
    }

    @FXML
    public void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}