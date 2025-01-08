package ui.scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class RulesScene {
    public static Scene init() {
            BorderPane BPRoot = new BorderPane();
            BPRoot.setId("rules-background");
        
            // Title
            Label rulesTitle = new Label("GAME RULES");
            rulesTitle.setId("rules-title");
            rulesTitle.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-padding: 20px;");
        
            // Rules content
            VBox rulesContent = new VBox(15);
            // rulesContent.setStyle("-fx-padding: 30px; -fx-max-width: 800px; -fx-background-radius: 20; -fx-alignment: center;");
            rulesContent.setPadding(new Insets(20));
            rulesContent.setAlignment(Pos.CENTER);
        
            // Objective
            Label objectiveTitle = new Label("Objective:");
            objectiveTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
            Text objective = new Text("Color the graph using as few colors as possible, ensuring no neighboring nodes share the same color.");
            objective.setWrappingWidth(600);
            objective.setStyle("-fx-font-size: 18px;");
        
            // Game modes
            Label modesTitle = new Label("Game Modes:");
            modesTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding-top: 20px;");
            
            VBox modes = new VBox(10);
            modes.getChildren().addAll(
                createRuleItem("To the Bitter End:", "Color the graph as fast as possible within the given limit (2 minutes)"),
                createRuleItem("Random Order:", "Color the nodes of the graph in their numbered order. Once you make a move, it is final so tread lightly."),
                createRuleItem("I Changed My Mind:", "Here you also have to color the nodes according to their number order but there are the options of 'undo' and 'redo' in case you make a mistake.")
            );
        
            // Controls
            Label controlsTitle = new Label("Controls:");
            controlsTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding-top: 20px;");
            VBox controls = new VBox(10);
            controls.getChildren().addAll(
                createRuleItem("", "Left-click a color, then right-click a node to color it"),
                                createRuleItem("", "To drag nodes and reposition them, left-click, hold and move your desired node"),
                                createRuleItem("Hints:", "If you're feeling stuck, simply select an uncolored node and click the hint button")
                            );
                        
                            // Scoring
                            Label scoringTitle = new Label("Scoring:");
                            scoringTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding-top: 20px;");
                            Text scoringText = new Text("You start off with 100%. Points are deducted for:\n " + 
                                                            "• 5 points for every extra color\n" + 
                                                            "• 5 points for every 20 seconds over the time limit.");
                            scoringText.setWrappingWidth(600);
                            scoringText.setStyle("-fx-font-size: 18px;");
                        
                            // Add all components
                            rulesContent.getChildren().addAll(
                                objectiveTitle, objective,
                                modesTitle, modes,
                                controlsTitle, controls,
                                scoringTitle, scoringText
                            );
                
                            // Continue button
                            Button continueButton = new Button("CONTINUE");
                            continueButton.getStyleClass().add("continue-button");
                            continueButton.setOnAction(e -> {
                                
                                Stage stage = (Stage) continueButton.getScene().getWindow();
                                if (stage == SceneManager.getInstance().getPrimaryStage()) {
                                    // If called from initial start
                                    SceneManager.getInstance().switchScene(GameModes.init());
                                } else {
                                    // If called from settings
                                    stage.close();
                                    Scene currentGameScene = SceneManager.getInstance().getPrimaryStage().getScene();
                                    Scenes scenes = new Scenes();
                                    scenes.applyCurrentMode(currentGameScene);
                                    SceneManager.getInstance().switchScene(currentGameScene);
                                }
                            });
                            
                            // Layout
                            VBox topContent = new VBox(20);
                            topContent.setAlignment(Pos.CENTER);
                            topContent.getChildren().addAll(rulesTitle, rulesContent);
                        
                            BPRoot.setCenter(topContent);
                
                            BorderPane fullScreen = new BorderPane();
                            fullScreen.setBottom(continueButton);
                            BorderPane.setAlignment(continueButton, Pos.BOTTOM_RIGHT);
                            BorderPane.setMargin(continueButton, new Insets(20, 100, 20, 20));
                            fullScreen.setCenter(BPRoot);
                
                            // Creates scene and applies styles
                            Scene menuScene = new Scenes().createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
                            return menuScene;
                        }
                    private static HBox createRuleItem(String title, String content) {
        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);
    
        Text titleText = new Text(title + " ");
        titleText.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    
        Text contentText = new Text(content);
        contentText.setStyle("-fx-font-size: 18px;");
        contentText.setWrappingWidth(600);
    
        item.getChildren().addAll(titleText, contentText);
        return item;
    }
}
