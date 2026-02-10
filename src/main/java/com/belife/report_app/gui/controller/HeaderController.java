package com.belife.report_app.gui.controller;

import com.belife.report_app.security.SecurityUtils;
import com.belife.report_app.security.UserPrincipal;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.springframework.stereotype.Controller;

@Controller
public class HeaderController {

    @FXML private Label username;

    @FXML
    public void initialize() {
        // Récupérer les infos de l'utilisateur pour l'affichage
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        if (currentUser != null) {
            username.setText(currentUser.getUsername());
        }
    }
}
