package ui.components.buttons;

import javafx.scene.Scene;
import javafx.scene.control.Button;

public class BackButton {
    private Button backButton(Scene scene){
        Button backButton = new Button("Back");
        backButton.setId("back-button");

        backButton.setOnAction(e -> {
            
            currentMode = Mode.NO_MODE_SELECTED; // Reset game mode
            primaryStage.setScene(scene); // Switch to previous scene
        });

        return backButton;
    }
}
