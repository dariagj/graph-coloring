package ui.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SelectGraph {
    private Scene showSelectGraph() {
            // Create main scene components
            Button chooseGraphButton = new Button("Select Graph From File");
            chooseGraphButton.getStyleClass().add("menu-button");
            chooseGraphButton.setId("select-graph-button");
        
            Button randomGraphButton = new Button("Generate a Random Graph");
            randomGraphButton.getStyleClass().add("menu-button");
            randomGraphButton.setId("generate-graph-button");
            
            // Button actions
            chooseGraphButton.setOnAction(e -> {
                Scene fileSelectionScene = fileSelectionScene();
                primaryStage.setScene(fileSelectionScene);
            });
        
            randomGraphButton.setOnAction(e -> {
                Scene randomGraphScene = setupRandomSelectMenu();
                primaryStage.setScene(randomGraphScene);
            });
        
            // Set background image
            ImageView backgroundImage = new ImageView(new Image(getClass().getResourceAsStream("/images/Background_two_castles.png")));
            backgroundImage.setFitWidth(1440); // Make the image fit the scene dimensions
            backgroundImage.setFitHeight(850);
            backgroundImage.setPreserveRatio(false);
        
            // Layout for buttons
            HBox buttonContainer = new HBox(150, chooseGraphButton, randomGraphButton);
            buttonContainer.setAlignment(Pos.CENTER);
            buttonContainer.setPadding(new Insets(20));
            buttonContainer.setId("button-container");
        
            // Combine everything into the layout
            VBox contentLayout = new VBox(40, buttonContainer, backButton(gameModes())); // Back button returns to modes scene
            contentLayout.setAlignment(Pos.BOTTOM_LEFT);
            VBox.setMargin(backButton(gameModes()), new Insets(20));
        
            BorderPane BPRoot = new BorderPane(); 
            BorderPane.setAlignment(contentLayout, Pos.TOP_RIGHT);
            BPRoot.setCenter(contentLayout);

            // Root layout
            StackPane root = new StackPane();
            root.getChildren().addAll(backgroundImage, BPRoot);
        
            // Initialize scene
            mainScene = createSceneWithStyles(root, 1440, 850);
            addGlobalButtonSound(mainScene);
            BPRoot.setTop(createTopHBox(mainScene));
        
            return mainScene;
        }    
}
