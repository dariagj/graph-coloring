package ui.components.buttons;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import ui.scenes.Game;
import ui.scenes.SceneManager;

public class BackButton extends Button {
    public BackButton(Scene scene){
        this.setText("Back");
        this.setId("back-button");

        this.setOnAction(e -> {
            Game.currentMode = Game.Mode.NO_MODE_SELECTED; // Reset game mode
            SceneManager.getInstance().switchScene(scene); // Switch to previous scene
        });
    }
}
