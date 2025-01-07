package ui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;

public class SettingsToggle {
    private HBox settingsToggle(String labelText) {
        Label toggleText = new Label(labelText);
        toggleText.getStyleClass().add("toggle-button-label");
        
        ToggleButton toggleButton = new ToggleButton("OFF");
        // System.out.println("creating toggle");
        toggleButton.getStyleClass().add("toggle-button");
    
        // Check if the toggle is for music control
        if (labelText.equalsIgnoreCase("MUSIC")) { // Music toggle functionality
            toggleButton.setOnAction(e -> {
                playClickSound();
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    if (mediaPlayer != null) {
                        mediaPlayer.play(); // Start music
                        isMusicPlaying = true;
                    }
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    if (mediaPlayer != null) {
                        mediaPlayer.pause(); // Pause music
                        isMusicPlaying = false;
                    }
                }
            });
        }else if (labelText.equalsIgnoreCase("SOUND")) { // Sound toggle functionality
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    isSoundOn = true; // Enable sound
                    playClickSound();
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    playClickSound();
                    isSoundOn = false; // Disable sound
                }
            });
        }
        // Layout for toggle components
        HBox toggleBox = new HBox(10, toggleText, toggleButton);
        toggleBox.setAlignment(Pos.CENTER);
        return toggleBox;
    }
}
