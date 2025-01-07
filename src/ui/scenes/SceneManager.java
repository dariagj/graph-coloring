package ui.scenes;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    private static SceneManager instance = new SceneManager();
    private Stage primaryStage;

    public static SceneManager getInstance() {
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public void switchScene(Scene scene) {
        primaryStage.setScene(scene);
    }
}
