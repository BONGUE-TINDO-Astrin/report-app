package com.belife.report_app.gui.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class DialogUtil {

    public static void showConfirmation(String title, String message, Runnable onConfirm) {
        try {
            FXMLLoader loader = new FXMLLoader(DialogUtil.class.getResource("/fxml/shared/confirmation-dialog.fxml"));
            // Comme on n'a pas de contrôleur dédié pour ce petit popup, on peut définir le contrôleur ici anonymement ou manipuler le graphe directement
            // Pour faire simple et robuste, manipulons le graphe chargé
            Parent root = loader.load();

            // Récupération manuelle des éléments (Alternative: créer un Controller dédié)
            Label titleLbl = (Label) root.lookup("#titleLabel");
            Label msgLbl = (Label) root.lookup("#messageLabel");
            Button btnConfirm = (Button) root.lookup("#confirmBtn");
            Button btnCancel = (Button) root.lookup("#cancelBtn");

            titleLbl.setText(title);
            msgLbl.setText(message);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL); // Bloque la fenêtre derrière
            stage.initStyle(StageStyle.TRANSPARENT); // Pas de barre de titre Windows/Mac

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT); // Important pour les coins arrondis
            stage.setScene(scene);

            // Actions
            btnCancel.setOnAction(e -> stage.close());
            btnConfirm.setOnAction(e -> {
                stage.close();
                onConfirm.run(); // Exécute l'action de suppression/logout
            });

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}