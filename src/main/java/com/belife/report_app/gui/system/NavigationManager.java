package com.belife.report_app.gui.system;

import com.belife.report_app.gui.controller.MainLayoutController;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

/**
 * Le "Router" de l'application.
 * Il gère les transitions entre les pages publiques et privées.
 */
@Component
public class NavigationManager {

    private final SpringFXMLLoader loader;

    // On garde une référence à la fenêtre principale (Stage)
    private Stage mainStage;

    // On garde une référence au contrôleur du Layout Principal pour changer son centre
    private MainLayoutController mainLayoutController;

    public NavigationManager(SpringFXMLLoader loader) {
        this.loader = loader;
    }

    // Initialisation du Stage (appelé au démarrage)
    public void setStage(Stage stage) {
        this.mainStage = stage;
    }

    /**
     * MÉTHODE 1 : Aller vers l'interface Publique (Login)
     * Remplace toute la fenêtre.
     */
    public void showLoginScreen() {
        Parent view = loader.load("/fxml/public/login.fxml");
        Scene scene = new Scene(view, 800, 600); // Taille par défaut login
        mainStage.setScene(scene);
        mainStage.setTitle("Reporting App - Connexion");
        mainStage.centerOnScreen();
        mainStage.show();
    }

    /**
     * MÉTHODE 2 : Aller vers l'interface Privée (L'application principale)
     * Charge le Layout (Sidebar + Header) et affiche le Dashboard par défaut.
     */
    public void showPrivateInterface() {
        // 1. On charge le squelette (Main Layout)
        // Note: Le loader va instancier MainLayoutController automatiquement
        Parent rootLayout = loader.load("/fxml/shared/main-layout.fxml");

        // 2. On configure la scène principale
        Scene scene = new Scene(rootLayout, 1200, 800); // Plus grand pour l'app
        mainStage.setScene(scene);
        mainStage.setTitle("Reporting App - Administration");
        mainStage.centerOnScreen();
        mainStage.show();

        // 3. Par défaut, on affiche le Dashboard au centre
        navigateInternal("dashboard");
    }

    /**
     * MÉTHODE 3 : Navigation Interne (Router Outlet)
     * Change uniquement le contenu central sans recharger Sidebar/Header.
     * @param viewName le nom du fichier fxml dans /fxml/private/ (ex: "users")
     */
    public void navigateInternal(String viewName) {
        // On construit le chemin complet
        String path = "/fxml/private/" + viewName + ".fxml";

        // On charge la vue
        Parent view = loader.load(path);

        // On demande au LayoutController de mettre cette vue au centre
        if (mainLayoutController != null) {
            mainLayoutController.setCenterContent(view);
        } else {
            System.err.println("ERREUR : Le MainLayoutController n'est pas encore initialisé !");
        }
    }

    // Permet au MainLayoutController de s'enregistrer ici quand il est chargé
    public void registerMainLayoutController(MainLayoutController controller) {
        this.mainLayoutController = controller;
    }
}
