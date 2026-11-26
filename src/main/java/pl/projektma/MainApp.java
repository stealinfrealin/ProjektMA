package pl.projektma;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pl.projektma.controller.MainController;
import pl.projektma.view.MainView;

public class MainApp extends Application {

    private MainController controller;

    private boolean darkMode = false;

    @Override
    public void start(Stage stage) {

        MainView mainView = new MainView();
        controller = new MainController(mainView);

        Scene scene = new Scene(mainView.getRoot(), 600, 700);

        applyTheme(scene);

        mainView.getThemeButton().setOnAction(event -> {

            darkMode = !darkMode;

            applyTheme(scene);

            mainView.getThemeButton().setText(
                    darkMode ? "☀ Tryb jasny" : "🌙 Tryb ciemny"
            );
        });

        stage.setTitle("ProjektMA - Konwerter walut");
        stage.setScene(scene);

        stage.setMinWidth(480);
        stage.setMinHeight(550);

        stage.setOnCloseRequest(event -> controller.stop());

        stage.show();
    }

    private void applyTheme(Scene scene) {

        String stylesheet = darkMode
                ? "/css/dark-theme.css"
                : "/css/light-theme.css";

        var resource = getClass().getResource(stylesheet);

        if (resource == null) {
            throw new IllegalStateException(
                    "Nie znaleziono arkusza stylów: " + stylesheet
            );
        }

        scene.getStylesheets().setAll(
                resource.toExternalForm()
        );
    }

    @Override
    public void stop() {

        if (controller != null) {
            controller.stop();
        }
    }
}
