package com.belife.report_app;

import com.belife.report_app.config.RepportAppConfig;
import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(RepportAppConfig.class)
public class ReportAppApplication {

    public static void main(String[] args) {
        // Au lieu de SpringApplication.run, on lance JavaFX
        Application.launch(ReportingFxApplication.class, args);
    }

    // Une petite classe interne pour porter l'événement "Prêt"
    public static class StageReadyEvent extends ApplicationEvent {
        public StageReadyEvent(Stage stage) {
            super(stage);
        }
        public Stage getStage() {
            return (Stage) getSource();
        }
    }

}
