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
import ui.components.buttons.BackButton;
import util.ResourceLoader;

public class SelectGraph {
    public static Scene init() {
            // Create main scene components
            Button chooseGraphButton = new Button("Select Graph From File");
            chooseGraphButton.getStyleClass().add("menu-button");
            chooseGraphButton.setId("select-graph-button");
        
            Button randomGraphButton = new Button("Generate a Random Graph");
            randomGraphButton.getStyleClass().add("menu-button");
            randomGraphButton.setId("generate-graph-button");
            
            // Button actions
            chooseGraphButton.setOnAction(e -> {
                Scene fileSelectionScene = FileSelection.init();
                SceneManager.getInstance().switchScene(fileSelectionScene);
            });
        
            randomGraphButton.setOnAction(e -> {
                Scene randomGraphScene = RandomGraph.init();
                SceneManager.getInstance().switchScene(randomGraphScene);
            });
        
            // Set background image
            ImageView backgroundImage = new ImageView(new Image(ResourceLoader.getInstance().getSelectgraphBackgroundImage()));
            backgroundImage.setFitWidth(1440); // Make the image fit the scene dimensions
            backgroundImage.setFitHeight(850);
            backgroundImage.setPreserveRatio(false);
        
            // Layout for buttons
            HBox buttonContainer = new HBox(150, chooseGraphButton, randomGraphButton);
            buttonContainer.setAlignment(Pos.CENTER);
            buttonContainer.setPadding(new Insets(20));
            buttonContainer.setId("button-container");
        
            // Combine everything into the layout
            Button backButton = new BackButton(GameModes.init());
            VBox contentLayout = new VBox(40, buttonContainer, backButton); // Back button returns to modes scene
            contentLayout.setAlignment(Pos.BOTTOM_LEFT);
            VBox.setMargin(backButton, new Insets(20));
        
            BorderPane BPRoot = new BorderPane(); 
            BorderPane.setAlignment(contentLayout, Pos.TOP_RIGHT);
            BPRoot.setCenter(contentLayout);

            // Root layout
            BorderPane root = new BorderPane();
            root.getChildren().addAll(backgroundImage, BPRoot);
        
            // Initialize scene
            Scene mainScene = new Scenes().createSceneWithStyles(root, 1440, 850);
            return mainScene;
        }    
}
