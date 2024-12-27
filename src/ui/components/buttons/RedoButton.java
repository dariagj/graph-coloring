package ui.components.buttons;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class RedoButton {
    // Redo the last undone coloring action
    private void redoMove() {
        if(undoneNodes.isEmpty()) { // If no moves are available to redo, show message
            showWarning("Redo is empty");
            return;
        }
        Node lastNode = undoneNodes.remove(undoneNodes.size() - 1); // Retrieve the last undone node
        Circle circle = (Circle) lastNode.pane.getChildren().get(0);
        circle.setFill(lastNode.color); // Restore the visual color

        currentGraph.currentNodeNumber++;
        //add color to colors map, if doesnt exist, create one
        usedColors.put(lastNode.color, usedColors.getOrDefault(lastNode.color, 0) + 1);

        //change back the color of the specific node
        for(Node node : nodeMap.values())
            if(node.id == lastNode.id) 
                node.color = lastNode.color;

            if(DEBUG) {
                System.out.println("Colors after undo:");
                for(Color color : usedColors.keySet()) 
                    System.out.println(color + ": " + usedColors.get(color));
            }
        
    }
}
