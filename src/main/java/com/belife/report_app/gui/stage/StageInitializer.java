package com.belife.report_app.gui.stage;

import com.belife.report_app.ReportAppApplication;
import com.belife.report_app.gui.system.NavigationManager;
import javafx.stage.Stage;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class StageInitializer implements ApplicationListener<ReportAppApplication.StageReadyEvent> {

    private final NavigationManager navigationManager;

    // Injection du NavigationManager
    public StageInitializer(NavigationManager navigationManager) {
        this.navigationManager = navigationManager;
    }

    @Override
    public void onApplicationEvent(ReportAppApplication.StageReadyEvent event) {
        // 1. On récupère le Stage (la fenêtre) créé par JavaFX
        Stage stage = event.getStage();

        // 2. On configure le NavigationManager avec ce Stage
        navigationManager.setStage(stage);

        // 3. On demande d'afficher l'écran de Login par défaut
        navigationManager.showLoginScreen();
    }
}