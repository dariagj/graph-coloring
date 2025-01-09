package ui.scenes;

import java.net.URL;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import util.ResourceLoader;

public class Kingdom {
    public static Scene init() {
        // Root layout
        StackPane root = new StackPane();
    
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("images-background");
        URL imagePath = ResourceLoader.getInstance().getKingdomBackgroundImage();
        if (imagePath == null) {
            System.out.println("Image file not found! Ensure it's in src/images and correctly built to the output directory.");
            return new Scene(new Label("Background image not found"), 1440, 850);
        }
    
        backgroundPane.setStyle("-fx-background-image: url('" +
                imagePath.toExternalForm() + "'); "
            );
    
        // Add title
        Label kingdomTitle = new Label("KINGDOMS\nOF\nCHROMATICA");
        kingdomTitle.setId("kingdom-title");

        // Create a StackPane to hold the title label with padding and background
        StackPane kingdomTitleStack = new StackPane();
        kingdomTitleStack.setId("kingdom-title-stack");

        kingdomTitleStack.getChildren().add(kingdomTitle);

        // Wrap kingdomTitleStack in an HBox to center it and prevent stretching
        HBox titleContainer = new HBox(kingdomTitleStack);
        titleContainer.setAlignment(Pos.CENTER);
    
        // Add play button
        Button playButton = new Button("PLAY");
        playButton.setId("play-button");

        playButton.setOnMouseEntered(e -> {
            playButton.setStyle("-fx-background-color: rgba(39, 174, 96, 0.6); cursor:pointer;");
        });
        playButton.setOnMouseExited(e -> {
            playButton.setStyle("-fx-background-color: rgba(46, 204, 113, 0.6); cursor:normal;");
        });

        playButton.setOnAction(event -> {
            event.consume();
            // System.out.println("Play button clicked!");
            // Change to the scene for the menus
            SceneManager.getInstance().switchScene(RulesScene.init());
        });
        
        // Center layout for title and button
        VBox centerLayout = new VBox(30, titleContainer, playButton); 
        centerLayout.setAlignment(Pos.CENTER);
        
        BorderPane BPRoot = new BorderPane();
        BorderPane.setAlignment(centerLayout, Pos.CENTER);
        BPRoot.setCenter(centerLayout);
        

        // Add components to root
        root.getChildren().addAll(backgroundPane, BPRoot);
        BorderPane actualRoot = new BorderPane(root);

        Scene menuScene = new Scenes().createSceneWithStyles(actualRoot, 1440, 850);
        return menuScene;
    }        
}
