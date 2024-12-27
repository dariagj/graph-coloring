package util;

import java.util.HashMap;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

public class RestartGame {
     // Restarts the game by resetting the graph and game state
    private void restartGame() {
        System.out.println("==== RESTART METHOD CALLED ===="); // Changed debug print

        if(nodeMap == null) { primaryStage.setScene(createKingdomsScene()); return;} //graph hasn't been created yet

        // Clear all colors from nodes and reset node numbers if in random order mode
        for (Node node : nodeMap.values()) 
            node.color = Color.WHITE;
        
        centerPane.getChildren().remove(0); //remove graph pane
       
        // New graph pane
        Pane newGraphPane = createGraphPane(currentGraph, orderMatters(), GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);
        centerPane.getChildren().add(newGraphPane);

        // Initailize pos. of nodes
        initialNodePositions = new HashMap<Integer, NodePos>();
        for(Node node : nodeMap.values()) {
            NodePos pos = new NodePos();
            pos.x = node.x; 
            pos.y = node.y;
            initialNodePositions.put(node.id, pos);
        }

        // Reset game state
        currentGraph.currentNodeNumber = 1;
        gameTimer.restartTimer();
        scoreManager.resetScore();
        usedColors.clear();
        System.out.println("Restart completed"); // Debug print
    }
    // end graph displaying, moving, and restarting methods
}
