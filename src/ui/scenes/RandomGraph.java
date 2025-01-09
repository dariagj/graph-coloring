package ui.scenes;

import graph.Graph;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.components.buttons.BackButton;

public class RandomGraph {
    //setupRandomSelectMenu()
    public static Scene init() {
            // Top Buttons
            Button selectFileButton = new Button("Select a Graph from File");
            selectFileButton.setId("header-button");
        
            selectFileButton.setOnAction(e -> {
                SceneManager.getInstance().switchScene(FileSelection.init());
            });
        
            Button randomGraphButton = new Button("Generate a Random Graph");
            randomGraphButton.setId("header-title");
            
            // Header layout for top 2 buttons
            HBox header = new HBox(selectFileButton, randomGraphButton);
            header.setSpacing(20);
            header.setAlignment(Pos.CENTER);
            header.setPadding(new Insets(20, 20, 10, 20));
            header.setId("header");
        
            // Input Section layout
            GridPane inputGrid = new GridPane();
            inputGrid.setHgap(10);
            inputGrid.setVgap(10);
            inputGrid.setAlignment(Pos.CENTER);
        
            Label verticesLabel = new Label("Number of Vertices:");
            TextField verticesField = new TextField();
            verticesField.setId("text-input");
        
            Label edgesLabel = new Label("Number of Edges:");
            TextField edgesField = new TextField();
            edgesField.setId("text-input");
        
            // Add labels and input fields to grid
            inputGrid.add(verticesLabel, 0, 0);
            inputGrid.add(verticesField, 1, 0);
            inputGrid.add(edgesLabel, 0, 1);
            inputGrid.add(edgesField, 1, 1);
        
            // Generate Button
            Button generateButton = new Button("Generate Graph");
            generateButton.setId("generate-button");
            generateButton.setOnAction(e -> {
                
                try {
                    int vertices = Integer.parseInt(verticesField.getText());
                    int edges = Integer.parseInt(edgesField.getText());
        
                    // Validate edges based on the num. of vertices
                    if (edges < vertices - 1 || edges > vertices * (vertices - 1) / 2) {
                        showAlert("Invalid number of edges", "Must be between " +
                                (vertices - 1) + " and " + (vertices * (vertices - 1) / 2) + ".");
                        return;
                    }
                    // Generate and display the graph
                    Graph graph = new Graph(vertices, edges);
                    graph.generateRandomConnectedGraph();
                    Scene game = Game.init(graph);
                    SceneManager.getInstance().switchScene(game);
                } catch (NumberFormatException ex) {
                    showAlert("Input Error", "Please enter valid numbers for vertices and edges."); // Show error if invalid input
                }
            });
            
            // Add Teal Rectangle to the Center
            VBox background = new VBox(header, inputGrid);
            background.setId("background");
            background.setLayoutX(90);
            background.setLayoutY(135);
        
            // Main layout combining toggle, input section and generate button
            VBox mainLayout = new VBox(20, background, generateButton);
            mainLayout.setAlignment(Pos.CENTER);
        
            // Border pane structures entire scene
            BorderPane fullScreen = new BorderPane();
            fullScreen.setCenter(mainLayout); // Place main layout to center
            fullScreen.setBottom(new BackButton(SelectGraph.init())); // Back button at the bottom
            BorderPane.setAlignment(new BackButton(SelectGraph.init()), Pos.BOTTOM_LEFT);

            // Creates scene and applies styles
            Scene menuScene = new Scenes().createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
            
        return menuScene;
    }    
       // start coloring hint and error methods
    private static void showAlert(String title, String content) { // Display an alert for errors or validation messages
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content); // Set content of alert
        alert.showAndWait(); // Show the alert and wait for user response
    }
}
