package ui.scenes;

import java.util.Stack;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import ui.components.Settings;
import ui.components.SwitchToggle;
import util.ClickSound;
import util.ResourceLoader;

public class Scenes {

    private static MediaPlayer mediaPlayer;
    public static MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }
    public static boolean isDarkMode = false;

    public Scene createSceneWithStyles(Parent root, double width, double height) {
         // Simplified path since it's in the bin
        Media media = new Media(ResourceLoader.getInstance().getMusicFile());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); 

        SwitchToggle switchToggle = new SwitchToggle();
        HBox topHBox = new HBox(5, switchToggle, Settings.getInstance().addSettingsToGame());
        topHBox.setAlignment(Pos.TOP_RIGHT);
        topHBox.setPadding(new Insets(5, 10, 5, 5));
        topHBox.setMaxHeight(50);
    
        StackPane newRoot = new StackPane(root, topHBox);
        StackPane.setAlignment(topHBox, Pos.TOP_CENTER);
        
        Scene scene = new Scene(newRoot, width, height);

        StackPane switchContainer = (StackPane) switchToggle.getChildren().get(1);
        switchContainer.setOnMouseClicked(e -> {toggleDarkMode(scene);ClickSound.play();});
        scene.getStylesheets().add(ResourceLoader.getInstance().getGeneralStyles());
        applyCurrentMode(scene);
        addGlobalButtonSound(scene);
        return scene;
    }

    public Scene createSceneWithStyles(Parent root) {
        // Simplified path since it's in the bin
       Media media = new Media(ResourceLoader.getInstance().getMusicFile());
       mediaPlayer = new MediaPlayer(media);
       mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); 


       // BorderPane rootPane = (BorderPane) root;
       // SwitchToggle switchToggle = new SwitchToggle();
       // HBox topHBox = new HBox(5, switchToggle, Settings.getInstance().addSettingsToGame());
       // topHBox.setAlignment(Pos.CENTER_RIGHT);
       // topHBox.setPadding(new Insets(5, 10, 5, 5));
   
       // // Add functionality for dark mode toggle
       // rootPane.setTop(topHBox);
       
       Scene scene = new Scene(root);
       // StackPane switchContainer = (StackPane) switchToggle.getChildren().get(1);
       // switchContainer.setOnMouseClicked(e -> {toggleDarkMode(scene);ClickSound.play();});
       scene.getStylesheets().add(ResourceLoader.getInstance().getGeneralStyles());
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
                ClickSound.play(); // Play the click sound
            }
        });
    }
        // Method to apply selected stylesheet to scene
    public void applyCurrentMode(Scene scene) {   
        ResourceLoader rLoader = ResourceLoader.getInstance();
        if (isDarkMode) {
            if (!scene.getStylesheets().isEmpty()) scene.getStylesheets().remove(ResourceLoader.getInstance().getLightMode());
            scene.getStylesheets().add(rLoader.getDarkMode());
        } else {
            scene.getStylesheets().remove(rLoader.getDarkMode());
            scene.getStylesheets().add(rLoader.getLightMode());
        }
    }
        // topHBox (mode change and setting panel)
    
    // start Dark Mode methods
    // Toggle between dark and light modes
    private void toggleDarkMode(Scene scene) {
        isDarkMode = !isDarkMode; // Switch modes
        applyCurrentMode(scene); // Apply style sheet of selected mode
    }
}
