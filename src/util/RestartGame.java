package util;

import java.util.HashMap;

import graph.Graph;
import graph.Node;
import graph.NodePos;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import ui.components.GraphComponent;
import ui.scenes.Game;
import ui.scenes.Kingdom;
import ui.scenes.SceneManager;

public class RestartGame {
     // Restarts the game by resetting the graph and game state
    public void restart() {
        System.out.println("==== RESTART METHOD CALLED ===="); // Changed debug print
    
        if(GraphComponent.getInstance().getNodeMap() == null) { SceneManager.getInstance().switchScene(Kingdom.init()); return;} //graph hasn't been created yet

        // Clear all colors from nodes and reset node numbers if in random order mode
        for (Node node : GraphComponent.getInstance().getNodeMap().values()) 
            node.setColor(Color.WHITE);
        
        Game.getCenterPane().getChildren().remove(0); //remove graph pane
       
        // New graph pane
        Pane newGraphPane = GraphComponent.getInstance().createGraphPane(GraphComponent.getInstance().getGraph(), Game.orderMatters(), Game.GRAPH_PANE_WIDTH, Game.GRAPH_PANE_HEIGHT);
        Game.getCenterPane().getChildren().add(newGraphPane);

        // Initailize pos. of nodes
        for(Node node : GraphComponent.getInstance().getNodeMap().values()) {
            NodePos pos = new NodePos();
            pos.x = node.getX(); 
            pos.y = node.getY();
            Game.getInitialNodePositions().put(node.id, pos);
        }

        // Reset game state
        GraphComponent.getInstance().getGraph().currentNodeNumber = 1;
        Game.getGameTimer().restartTimer();
        ScoreManager.getInstance().resetScore();
        GraphComponent.getInstance().getUsedColors().clear();
        System.out.println("Restart completed"); // Debug print
    }
    // end graph displaying, moving, and restarting methods
}
