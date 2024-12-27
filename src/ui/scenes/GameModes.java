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

public class GameModes {
private Scene gameModes() {    // Scene for selecting game modes
        StackPane root = new StackPane();
        
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("images-background");
        URL imagePath = getClass().getResource("/images/Background_four_castles.png");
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
            
            currentMode = Mode.NORMAL_MODE;
            primaryStage.setScene(showSelectGraph());
        });
    
        buttonUndo.setOnAction(e -> {
            
            currentMode = Mode.RANDOM_ORDER_UNDO;
            primaryStage.setScene(showSelectGraph());
        });
    
        buttonRandomOrder.setOnAction(e -> {
            
            currentMode = Mode.RANDOM_ORDER;
            primaryStage.setScene(showSelectGraph());
        });
    
        buttonRandomMode.setOnAction(e -> {
            primaryStage.setScene(showSelectGraph());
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
        menuScene = createSceneWithStyles(root, 1440, 850);
        BPRoot.setTop(createTopHBox(menuScene));

        return menuScene;
    }    
    private void calculateChromaticNumber() {
         Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return currentGraph.backtrackingExact();
            }
        };

        Thread thread = new Thread(task);
        thread.setDaemon(true); // Ensure the thread doesn't prevent the application from exiting
        thread.start();
    }
}
