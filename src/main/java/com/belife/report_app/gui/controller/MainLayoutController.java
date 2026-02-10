package com.belife.report_app.gui.controller;

import com.belife.report_app.gui.system.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Controller;

@Controller
public class MainLayoutController {

    // On récupère le conteneur principal défini dans le FXML
    @FXML
    private BorderPane mainBorderPane;

    private final NavigationManager navigationManager;

    // Injection du NavigationManager
    // @Lazy est important ici pour éviter une boucle de dépendance au démarrage
    public MainLayoutController(@Lazy NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    @FXML
    public void initialize() {
        // Dès que ce contrôleur est créé (quand on se connecte),
        // on dit au NavigationManager : "C'est moi le chef de l'affichage maintenant"
        // Note: JavaFX n'injecte pas le BorderPane "mainBorderPane" automatiquement si on injecte la racine.
        // Astuce : En JavaFX le composant racine est accessible.
        // Mais simplifions : Ajoutons fx:id="mainBorderPane" dans la balise <BorderPane> du FXML ci-dessus !

        navigationManager.registerMainLayoutController(this);
    }

    /**
     * Méthode appelée par le NavigationManager pour changer le contenu central.
     */
    public void setCenterContent(Parent content) {
        // Cette instruction efface l'ancien contenu et met le nouveau
        // C'est exactement comme le <router-outlet> d'Angular
        // Si le mainBorderPane est null, vérifie bien le fx:id dans le FXML
        if(mainBorderPane != null) {
            mainBorderPane.setCenter(content);
        }
    }
}