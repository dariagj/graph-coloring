package util;

import javafx.application.Platform;

public class ShowWarning {
    
    // Show a temporary warning message on the center pane
    private void showWarning(String message) {
        Label warning = new Label(message);
        warning.getStyleClass().add("warning-label");
       
        centerPane.getChildren().add(warning);

        // Remove the warning after 3 seconds
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> centerPane.getChildren().remove(warning));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
