package ui.components.buttons;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class UndoButton {
    // Undo the last coloring action in the game
    private void undoMove() {
        if(currentGraph.currentNodeNumber == 1) { // If no actions were taken yet show message
            showWarning("First color something");
            return;
        }
        // Iterate over all nodes to find the last colored node
        for(Node node : nodeMap.values()) {
            if(node.numberInOrder == currentGraph.currentNodeNumber - 1) { //last colored node
                Node nodeCopy = new Node(node.id); // Create a copy of the node
                nodeCopy.pane = node.pane;
                nodeCopy.color = node.color; //we only care about ID, pane and color
                decrementOrRemove(usedColors, nodeCopy.color); // Update color usage count
                undoneNodes.add(nodeCopy);
                Circle circle = (Circle) node.pane.getChildren().get(0);
                circle.setFill(Color.WHITE); // Reset the visual color to white
                node.color = Color.WHITE;
                //number of that color = number of that color - 1
                //if 0 then remove
            }
        }
        currentGraph.currentNodeNumber--; // Decrement the current node count
        if(DEBUG) {
            System.out.println("Colors after undo:");
            for(Color color : usedColors.keySet()) 
                System.out.println(color + ": " + usedColors.get(color));
        }
    }
}
