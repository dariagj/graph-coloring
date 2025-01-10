package ui.scenes;

import java.util.HashMap;
import java.util.Map;

import graph.Graph;
import graph.Node;
import graph.NodePos;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import ui.components.ColorPalette;
import ui.components.GameTimer;
import ui.components.GraphComponent;
import ui.components.buttons.HintButton;
import ui.components.buttons.RedoButton;
import ui.components.buttons.UndoButton;
import util.FinishGame;
import util.ScoreManager;
import util.Warning;

public class Game {

    public final static double GRAPH_PANE_WIDTH = 800;
    public final static double GRAPH_PANE_HEIGHT = 700;

    private static GameTimer gameTimer;
    public static GameTimer getGameTimer() {
        return gameTimer;
    }
    private static Map<Integer, NodePos> initialNodePositions;
    public static Map<Integer, NodePos> getInitialNodePositions() {
        return initialNodePositions;
    }
    public static enum Mode { // Represents different app modes
        NO_MODE_SELECTED,
        NORMAL_MODE,
        RANDOM_ORDER,
        RANDOM_ORDER_UNDO
    }
    public static Mode currentMode = Mode.NO_MODE_SELECTED;
    public static boolean isSoundOn = false;
    private static StackPane centerPane;
    public static StackPane getCenterPane() {
        return centerPane;
    }

    public static Scene init(Graph graph) {
        BorderPane gameWindow = new BorderPane();
        GraphComponent.getInstance().setGraph(graph);

        ColorPalette colorPalette = ColorPalette.getInstance();
        colorPalette.getStyleClass().add("color-palette");
        gameWindow.setLeft(colorPalette);

        // Show game timer
        Pane timerPane = new Pane();
        timerPane.setLayoutX(55);
        timerPane.setLayoutY(20);
        
        ScoreManager scoreManager = ScoreManager.getInstance();
        Pane scoreBox = new Pane(scoreManager.getLabel()); 
        scoreBox.setLayoutX(285);
        scoreBox.setLayoutY(20);
        scoreManager.getLabel().getStyleClass().add("score-pane-label");

        gameTimer = new GameTimer(timerPane, scoreManager);
        gameTimer.start();
        gameTimer.timerLabel.getStyleClass().add("game-timer");
        
        gameWindow.getChildren().add(scoreBox);
        BorderPane.setAlignment(scoreBox, Pos.TOP_CENTER);
        gameWindow.getChildren().add(timerPane);
        BorderPane.setAlignment(timerPane, Pos.TOP_LEFT);

        // Create pane to render graph
        Graph currentGraph = GraphComponent.getInstance().getGraph();
        Pane graphPane = GraphComponent.getInstance().createGraphPane(graph, orderMatters(), GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);

        // Save initial position of nodes for re-setting later
        initialNodePositions = new HashMap<Integer, NodePos>();
        for(Node node : GraphComponent.getInstance().getNodeMap().values()) {
            NodePos pos = new NodePos();
            pos.x = node.getX(); 
            pos.y = node.getY();
            initialNodePositions.put(node.id, pos);
        }

        centerPane = new StackPane();
        centerPane.getStyleClass().add("game-center-pane");
        centerPane.getChildren().add(graphPane); // Add graph pane to the center

        gameWindow.setCenter(centerPane);

        // Bottom button section (Hint and optional Undo/Redo)
        HBox bottomButtons = new HBox(10); // Container for bottom buttons
        bottomButtons.setAlignment(Pos.CENTER_RIGHT); // Align
        bottomButtons.setPadding(new Insets(10));

        // check if current scene requires computer order
        if(currentMode == Mode.RANDOM_ORDER_UNDO) {
            Button undoButton = new UndoButton();
            Button redoButton = new RedoButton();
            Button finishButton = new Button("FINISH");
            finishButton.getStyleClass().addAll("game-scene-button", "finish-button");
            finishButton.setOnAction(e -> {
                if(currentGraph.currentNodeNumber != currentGraph.getVertexCount() + 1) {
                    Warning warning = new Warning("To finish the game, first color every node");
                }
                else {
                    // :D
                    FinishGame finishGame = new FinishGame();
                    finishGame.finishGame();
                    //finishes game
                }
            });
            bottomButtons.getChildren().addAll(undoButton, redoButton, finishButton);
        } else {
            GraphComponent.getInstance().getNodeNumberListener().addListener((obs, oldVal, newVal) -> {
                if (newVal.intValue() == currentGraph.getVertexCount() + 1) {
                    FinishGame finishGame = new FinishGame();
                    finishGame.finishGame();
                }
            });
        }

        // Add the Hint button
        Button hintButton = new HintButton();
      
        bottomButtons.getChildren().add(hintButton);

        // Reset positions button
        Button resetPositionButton = new Button("RESET");
        resetPositionButton.setOnAction(e -> {
            GraphComponent.getInstance().resetGraphPosition(GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);
        });
        resetPositionButton.getStyleClass().addAll("game-scene-button", "reset-position-button");
        bottomButtons.getChildren().add(resetPositionButton);

        gameWindow.setBottom(bottomButtons);

        calculateChromaticNumber();
        // int chromaticNumber = currentGraph.backtrackingExact()
        // Create scene with styling
        Scene gameScene = new Scenes().createSceneWithStyles(gameWindow, 1440, 850);
        return gameScene;
    }    
        
    public static boolean orderMatters() {
        return currentMode == Mode.RANDOM_ORDER || currentMode == Mode.RANDOM_ORDER_UNDO;
    }
        
    private static void calculateChromaticNumber() {
        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return GraphComponent.getInstance().getGraph().backtrackingExact();
            }
        };

        Thread thread = new Thread(task);
        thread.setDaemon(true); // Ensure the thread doesn't prevent the application from exiting
        thread.start();
    }
}
