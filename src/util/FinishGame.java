package util;
import graph.Graph;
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
import ui.components.GraphComponent;
import ui.scenes.Game;
import ui.scenes.GameModes;
import ui.scenes.SceneManager;
import ui.scenes.Scenes;

public class FinishGame {
   
    public void finishGame() {
        int numColorsUsed = GraphComponent.getInstance().getUsedColors().size();
        Graph graph = GraphComponent.getInstance().getGraph();
        System.out.println("Used " + numColorsUsed + " colors, needed to use " + graph.getChromaticNumber() + " colors");
        ScoreManager.getInstance().applyExtraColorPenalty(numColorsUsed - graph.getChromaticNumber());
        ScoreManager.getInstance().updateLabel();
        Game.getGameTimer().stop();
        showFinishPopup(ScoreManager.getInstance().getFinalScore());
    }    

    private void showFinishPopup(int score) {
        Stage popupStage = new Stage();
        popupStage.initOwner(SceneManager.getInstance().getPrimaryStage()); // Set the primary stage as the owner
        popupStage.initModality(Modality.APPLICATION_MODAL); // Make the popup modal
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        // Finish Panel
        BorderPane finishPanel = new BorderPane();
        finishPanel.getStyleClass().add("finish-panel");
    
        // Title and Score at the top of the panel
        Label title = new Label("GAME FINISHED!");
        title.getStyleClass().add("finish-title");
    
        // Show stats (time penalty, colors used, colors needed)
        GraphComponent gc = GraphComponent.getInstance();
        Label usedColorsLabel = new Label("Used colors: " + gc.getUsedColors().size());
        usedColorsLabel.getStyleClass().addAll("finish-label", "small-label");
        Label neededColorsLabel = new Label("Needed colors: " + gc.getGraph().getChromaticNumber());
        neededColorsLabel.getStyleClass().addAll("finish-label", "small-label");
        Label algoUsedLabel = new Label("Used algorithm: " + gc.getGraph().chromaticAlgoUsed);
        algoUsedLabel.getStyleClass().addAll("finish-label", "small-label");
        Label finishTimeLabel = new Label(Game.getGameTimer().getTimeText());
        finishTimeLabel.getStyleClass().addAll("finish-label", "small-label");
        Label timePenaltiesLabel = new Label("Time penalties: " + ScoreManager.getInstance().getTimePenaltyCount());
        timePenaltiesLabel.getStyleClass().addAll("finish-label", "small-label");

        Label scoreLabel = new Label("Score: " + score);
        scoreLabel.getStyleClass().add("finish-label");
    
        VBox topSection = new VBox(10, title, usedColorsLabel, neededColorsLabel, algoUsedLabel, finishTimeLabel, timePenaltiesLabel, scoreLabel);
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
            RestartGame restartGame = new RestartGame();
            restartGame.restart(); // Restart the same game
            popupStage.close();
        });
    
        newGameButton.setOnAction(e -> {
            Game.currentMode = Game.Mode.NO_MODE_SELECTED;
            popupStage.close();
            // GraphComponent.getInstance().getGraph().currentNodeNumber = 1;
            // Game.getGameTimer().restartTimer();
            ScoreManager.getInstance().resetScore();
            GraphComponent.getInstance().getUsedColors().clear();
            SceneManager.getInstance().switchScene(GameModes.init()); // Go to game modes page
        });
    
        buttonBox.getChildren().addAll(restartButton, newGameButton);
        finishPanel.setBottom(buttonBox);
        BorderPane.setMargin(buttonBox, new Insets(10, 0, 0, 0));
    
        // Apply current mode (light/dark)
        
        Scene popupScene = new Scenes().createSceneWithStyles(finishPanel);
    
        popupStage.setScene(popupScene);
        popupStage.show();
    }
}
