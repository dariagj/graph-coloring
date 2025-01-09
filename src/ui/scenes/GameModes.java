package ui.scenes;

import java.net.URL;

import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import util.ResourceLoader;

public class GameModes {
    public static Scene init() {    // Scene for selecting game modes
        StackPane root = new StackPane();
        
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("images-background");
        URL imagePath = ResourceLoader.getInstance().getGamemodesBackgroundImage();
        if (imagePath == null) {
            System.out.println("Image file not found! Ensure it's in src/images and correctly built to the output directory.");
            return new Scene(new Label("Background image not found"), 1440, 850);
        }
     
        backgroundPane.setStyle("-fx-background-image: url('" +
                imagePath.toExternalForm() + "'); "
            );
         
        // Title
        Label pickGameModeLabel = new Label("PICK GAME MODE");
        pickGameModeLabel.getStyleClass().add("pick-game-mode-label");

        // Center the title within the layout
        VBox titleBox = new VBox(pickGameModeLabel);
        titleBox.setAlignment(Pos.CENTER);
        
        // Buttons
        Button buttonNormal = new Button("TO THE BITTER END");
        buttonNormal.getStyleClass().addAll("game-button", "purple");
    
        Button buttonUndo = new Button("I CHANGED MY MIND");
        buttonUndo.getStyleClass().addAll("game-button", "green");
    
        Button buttonRandomOrder = new Button("RANDOM ORDER");
        buttonRandomOrder.getStyleClass().addAll("game-button", "brown");
        
    
        Button buttonRandomMode = new Button("RANDOM MODE");
        buttonRandomMode.getStyleClass().addAll("game-button", "blue");
    
        // Set button actions
        buttonNormal.setOnAction(e -> {
            
            Game.currentMode = Game.Mode.NORMAL_MODE;
            SceneManager.getInstance().switchScene(SelectGraph.init());
        });
    
        buttonUndo.setOnAction(e -> {
            
            Game.currentMode = Game.Mode.RANDOM_ORDER_UNDO;
            SceneManager.getInstance().switchScene(SelectGraph.init());
        });
    
        buttonRandomOrder.setOnAction(e -> {
            
            Game.currentMode = Game.Mode.RANDOM_ORDER;
            SceneManager.getInstance().switchScene(SelectGraph.init());
        });
    
        buttonRandomMode.setOnAction(e -> {
            SceneManager.getInstance().switchScene(SelectGraph.init());
        });
    
        // Buttons arranged in a grid
        GridPane modesPane = new GridPane();
        modesPane.setId("modes-pane");

        modesPane.add(buttonNormal, 0, 0);
        modesPane.add(buttonUndo, 1, 0);
        modesPane.add(buttonRandomOrder, 0, 1);
        modesPane.add(buttonRandomMode, 1, 1);
    
        // Combine all elements (title, buttons)-int the center
        BorderPane BPRoot = new BorderPane();
        VBox centerLayout = new VBox(30, titleBox, modesPane);     
        BorderPane.setAlignment(centerLayout, Pos.TOP_RIGHT);
        BPRoot.setCenter(centerLayout);

        // Add elements to the root stack pane
        root.getChildren().addAll(backgroundPane, BPRoot);
    
        // Configure the scene with styles and interactivity
        Scene menuScene = new Scenes().createSceneWithStyles(root, 1440, 850);

        return menuScene;
    }    
}
