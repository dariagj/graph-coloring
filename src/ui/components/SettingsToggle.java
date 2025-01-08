package ui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.media.MediaPlayer;
import ui.scenes.Game;
import ui.scenes.Scenes;
import util.ClickSound;

public class SettingsToggle extends HBox {
    public SettingsToggle(String labelText) {
        Label toggleText = new Label(labelText);
        toggleText.getStyleClass().add("toggle-button-label");
        
        ToggleButton toggleButton = new ToggleButton("OFF");
        // System.out.println("creating toggle");
        toggleButton.getStyleClass().add("toggle-button");
    
        // Check if the toggle is for music control
        if (labelText.equalsIgnoreCase("MUSIC")) { // Music toggle functionality
            toggleButton.setOnAction(e -> {
                ClickSound.play();
                MediaPlayer mediaPlayer = Scenes.getMediaPlayer();
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    if (mediaPlayer != null) {
                        mediaPlayer.play(); // Start music
                    }
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    if (mediaPlayer != null) {
                        mediaPlayer.pause(); // Pause music
                    }
                }
            });
        }else if (labelText.equalsIgnoreCase("SOUND")) { // Sound toggle functionality
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    Game.isSoundOn = true; // Enable sound
                    ClickSound.play();
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    ClickSound.play();
                    Game.isSoundOn = false; // Disable sound
                }
            });
        }
        // Layout for toggle components
        this.setSpacing(10);
        this.getChildren().addAll(toggleText, toggleButton);
        this.setAlignment(Pos.CENTER);
    }
}
