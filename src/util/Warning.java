package util;

import javafx.application.Platform;
import javafx.scene.control.Label;
import ui.scenes.Game;

public class Warning {
    
    // Show a temporary warning message on the center pane
    public Warning(String message) {
        Label warning = new Label(message);
        warning.getStyleClass().add("warning-label");
       
        Game.getCenterPane().getChildren().add(warning);

        // Remove the warning after 3 seconds
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> Game.getCenterPane().getChildren().remove(warning));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
