package com.belife.report_app;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class ReportingFxApplication extends Application {

    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() {
        // 1. On démarre Spring Boot MANUELLEMENT ici
        applicationContext = new SpringApplicationBuilder(ReportAppApplication.class)
                .run();
    }

    @Override
    public void start(Stage stage) {
        // 2. Quand JavaFX est prêt, on émet un événement que Spring va écouter
        applicationContext.publishEvent(new ReportAppApplication.StageReadyEvent(stage));
    }

    @Override
    public void stop() {
        // 3. Quand on ferme la fenêtre, on tue Spring proprement
        applicationContext.close();
        Platform.exit();
    }
}
