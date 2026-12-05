package org.example.bioquest;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.bioquest.util.AudioManager;

import java.io.IOException;
import java.net.URL;

/**
 * Aplicación principal JavaFX de "BioQuest: Descubriendo la fauna de Colombia".
 */
public class BioQuestApp extends Application {

    public static final double DEFAULT_WIDTH = 1280;
    public static final double DEFAULT_HEIGHT = 760;

    private static Stage primaryStage;
    private static Scene mainScene;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        stage.setTitle("BioQuest · Descubriendo la fauna de Colombia");
        stage.setMinWidth(1040);
        stage.setMinHeight(660);

        Parent root = loadFxml("fxml/title-view.fxml");
        mainScene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        URL css = BioQuestApp.class.getResource("styles/bioquest.css");
        if (css != null) {
            mainScene.getStylesheets().add(css.toExternalForm());
        }

        stage.setScene(mainScene);
        stage.show();
    }

    @Override
    public void stop() {
        AudioManager.getInstance().stopAll();
    }

    public static void showTitleScreen() {
        switchView("fxml/title-view.fxml");
    }

    public static void showGameScreen() {
        switchView("fxml/game-view.fxml");
    }

    private static void switchView(String fxmlPath) {
        try {
            Parent nextRoot = loadFxml(fxmlPath);
            nextRoot.setOpacity(0.0);
            mainScene.setRoot(nextRoot);
            FadeTransition fade = new FadeTransition(Duration.millis(280), nextRoot);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.play();
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar la vista: " + fxmlPath, e);
        }
    }

    private static Parent loadFxml(String relativePath) throws IOException {
        FXMLLoader loader = new FXMLLoader(BioQuestApp.class.getResource(relativePath));
        return loader.load();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
