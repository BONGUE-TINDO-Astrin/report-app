package com.belife.report_app.gui.system;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Cette classe est notre "Usine à Vues".
 * Elle charge les fichiers FXML et connecte les contrôleurs à Spring.
 */
@Component
public class SpringFXMLLoader {

    private final ApplicationContext context;

    // Injection du contexte Spring (là où vivent tous tes services)
    public SpringFXMLLoader(ApplicationContext context) {
        this.context = context;
    }

    /**
     * Charge une vue FXML.
     * @param fxmlPath Le chemin vers le fichier (ex: "/fxml/public/login.fxml")
     * @return L'objet graphique (Parent) prêt à être affiché.
     */
    // Ta méthode existante (gardons-la)
    public Parent load(String fxmlPath) {
        return loadAndGetLoader(fxmlPath).getRoot();
    }

    // NOUVELLE MÉTHODE : Retourne le FXMLLoader complet
    // Cela nous permet de faire loader.getController() après le chargement
    public FXMLLoader loadAndGetLoader(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setControllerFactory(context::getBean); // Spring manage les beans
            loader.setLocation(new ClassPathResource(fxmlPath).getURL());
            loader.load(); // On charge ici
            return loader;
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger la vue : " + fxmlPath, e);
        }
    }
}