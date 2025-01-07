package ui.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class Scenes {
    
    private Scene createSceneWithStyles(Parent root, double width, double height) {
        String musicFile = "/sounds/background.music.mp3"; // Simplified path since it's in the bin
        Media media = new Media(getClass().getResource(musicFile).toExternalForm());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); 
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(generalStyles);
        applyCurrentMode(scene);
        addGlobalButtonSound(scene);
        return scene;
    }
        // Add global sound effect for all buttons clicks in a scene
    private void addGlobalButtonSound(Scene scene) {
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            Object target = event.getTarget();

            // Traverse up to find the button if the target is inside a button
            while (target instanceof javafx.scene.Node && !(target instanceof Button)) {
                target = ((javafx.scene.Node) target).getParent();
            }
            
            if (target instanceof Button ) { // Check if clicked target is a button
                playClickSound(); // Play the click sound
            }
        });
    }
        // Method to apply selected stylesheet to scene
    private void applyCurrentMode(Scene scene) {   
        if (isDarkMode) {
            if (!scene.getStylesheets().isEmpty()) scene.getStylesheets().remove(lightMode);
            scene.getStylesheets().add(darkMode);
        } else {
            scene.getStylesheets().remove(darkMode);
            scene.getStylesheets().add(lightMode);
        }
    }
        // topHBox (mode change and setting panel)
    private HBox createTopHBox(Scene targetScene) {
        HBox topHBox;
        if (targetScene == gameScene) topHBox = new HBox(5, switchToggle(), addSettingsToGame());
        else topHBox = new HBox(5, switchToggle(), addSettingsButton());
        topHBox.setAlignment(Pos.CENTER_RIGHT);
        topHBox.setPadding(new Insets(5, 10, 5, 5));
    
        // Add functionality for dark mode toggle
        switchContainer.setOnMouseClicked(e -> {toggleDarkMode(targetScene);playClickSound();});
    
        return topHBox;
    }
    
    // start Dark Mode methods
    // Toggle between dark and light modes
    private void toggleDarkMode(Scene scene) {
        isDarkMode = !isDarkMode; // Switch modes
        applyCurrentMode(scene); // Apply style sheet of selected mode
    }
}
