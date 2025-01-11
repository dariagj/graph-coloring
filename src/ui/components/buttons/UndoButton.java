package ui.components.buttons;

import java.util.HashMap;

import app.App;
import graph.Node;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import ui.components.GraphComponent;
import util.Warning;

public class UndoButton extends Button {

    public UndoButton() {
        this.setText("UNDO");
        this.getStyleClass().addAll("game-scene-button", "undo-button");
        this.setOnAction(e -> {
                undoMove();
            });
    }
    // Undo the last coloring action in the game
    private void undoMove() {
        GraphComponent gc = GraphComponent.getInstance(); //to avoid repeating
        if (gc.getGraph().currentNodeNumber == 1) { // If no actions were taken yet show message
            Warning warning = new Warning("First color something");
            return;
        }
        // Iterate over all nodes to find the last colored node
        for (Node node : gc.getNodeMap().values()) {
            if (node.getNumberInOrder() == gc.getGraph().currentNodeNumber - 1) { //last colored node
                Node nodeCopy = new Node(node.id); // Create a copy of the node
                nodeCopy.setPane(node.getPane());
                nodeCopy.setColor(node.getColor()); //we only care about ID, pane and color
                
                Color color = nodeCopy.getColor(); 
                if (gc.getUsedColors().containsKey(color)) {
                    int newValue = gc.getUsedColors().get(color) - 1;
                    if(newValue > 0) gc.getUsedColors().put(color, newValue);
                    else gc.getUsedColors().remove(color);
                }
                GraphComponent.getInstance().getUndoneNodes().add(nodeCopy);
                Circle circle = (Circle) node.getPane().getChildren().get(0);
                circle.setFill(Color.WHITE); // Reset the visual color to white
                node.setColor(Color.WHITE);
                //number of that color = number of that color - 1
                //if 0 then remove
            }
        }
        gc.getGraph().currentNodeNumber--; // Decrement the current node count
        if (App.DEBUG) {
            System.out.println("Colors after undo:");
            for(Color color : gc.getUsedColors().keySet()) 
                System.out.println(color + ": " + gc.getUsedColors().get(color));
        }
    }
}
