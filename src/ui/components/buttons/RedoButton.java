package ui.components.buttons;

import java.util.HashMap;
import java.util.List;

import app.App;
import graph.Node;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import ui.components.GraphComponent;
import util.Warning;

public class RedoButton extends Button {

    public RedoButton() {
        this.setText("REDO");
        this.getStyleClass().addAll("game-scene-button", "redo-button");
        this.setOnAction(e -> {
                redoMove();
            });
    }
    // Redo the last undone coloring action
    private void redoMove() {
        List<Node> undoneNodes = GraphComponent.getInstance().getUndoneNodes();
        if (undoneNodes.isEmpty()) { // If no moves are available to redo, show message
            Warning warning = new Warning("Redo is empty");
            return;
        }
        Node lastNode = undoneNodes.remove(undoneNodes.size() - 1); // Retrieve the last undone node
        Circle circle = (Circle) lastNode.getPane().getChildren().get(0);
        circle.setFill(lastNode.getColor()); // Restore the visual color

        GraphComponent.getInstance().getGraph().currentNodeNumber++;
        //add color to colors map, if doesnt exist, create one
        HashMap<Color, Integer> usedColors = GraphComponent.getInstance().getUsedColors();
        usedColors.put(lastNode.getColor(), usedColors.getOrDefault(lastNode.getColor(), 0) + 1);

        //change back the color of the specific node
        for (Node node : GraphComponent.getInstance().getNodeMap().values())
            if (node.id == lastNode.id) 
                node.setColor(lastNode.getColor());

            if (App.DEBUG) {
                System.out.println("Colors after undo:");
                for (Color color : usedColors.keySet()) 
                    System.out.println(color + ": " + usedColors.get(color));
            }
        
    }
}
