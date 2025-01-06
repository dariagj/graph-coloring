package ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class ShowFinishPopup {
     // start finish game popup
    private void showFinishPopup(int score) {
        Stage popupStage = new Stage();
        popupStage.initOwner(primaryStage); // Set the primary stage as the owner
        popupStage.initModality(Modality.APPLICATION_MODAL); // Make the popup modal
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        // Finish Panel
        BorderPane finishPanel = new BorderPane();
        //finishPanel.setPadding(new Insets(15));
        finishPanel.setPrefSize(350, 250);
        finishPanel.getStyleClass().add("finish-panel");
    
        // Title and Score at the top of the panel
        Label title = new Label("GAME FINISHED!");
        title.getStyleClass().add("finish-title");
    
        // Show stats (time penalty, colors used, colors needed)
        Label usedColorsLabel = new Label("Used colors: " + usedColors.size());
        usedColorsLabel.getStyleClass().addAll("finish-label", "small-label");
        Label neededColorsLabel = new Label("Needed colors: " + currentGraph.getChromaticNumber());
        neededColorsLabel.getStyleClass().addAll("finish-label", "small-label");
        Label finishTimeLabel = new Label(gameTimer.getTimeText());
        finishTimeLabel.getStyleClass().addAll("finish-label", "small-label");
        Label timePenaltiesLabel = new Label("Time penalties: " + scoreManager.getTimePenaltyCount());
        timePenaltiesLabel.getStyleClass().addAll("finish-label", "small-label");

        Label scoreLabel = new Label("Score: " + score);
        scoreLabel.getStyleClass().add("finish-label");
    
        VBox topSection = new VBox(10, title, usedColorsLabel, neededColorsLabel, finishTimeLabel, timePenaltiesLabel, scoreLabel);
        topSection.setAlignment(Pos.CENTER);
        finishPanel.setTop(topSection);
    
        // Create UI components
        HBox buttonBox = new HBox(6);
        buttonBox.setAlignment(Pos.CENTER);
    
        Button restartButton = new Button("RESTART");
        Button newGameButton = new Button("NEW GAME");
    
        // Apply CSS classes for buttons
        restartButton.getStyleClass().add("restart-quit-button");
        newGameButton.getStyleClass().add("restart-quit-button");
    
        // Button actions
        restartButton.setOnAction(e -> {
            
            System.out.println("Restart clicked");
            restartGame(); // Restart the same game
            popupStage.close();
        });
    
        newGameButton.setOnAction(e -> {
            
            System.out.println("New Game clicked");
            currentMode = Mode.NO_MODE_SELECTED;
            popupStage.close();
            primaryStage.setScene(gameModes()); // Go to game modes page
        });
    
        buttonBox.getChildren().addAll(restartButton, newGameButton);
        finishPanel.setBottom(buttonBox);
        BorderPane.setMargin(buttonBox, new Insets(10, 0, 0, 0));
    
        // Apply current mode (light/dark)
        Scene popupScene = new Scene(finishPanel);
        popupScene.getStylesheets().add(generalStyles); // Add general styles to the scene
        applyCurrentMode(popupScene); // Current mode (D/L)
        addGlobalButtonSound(popupScene);
    
        popupStage.setScene(popupScene);
        popupStage.show();
    }
    // end finish game popup
}
