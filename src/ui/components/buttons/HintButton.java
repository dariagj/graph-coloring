package ui.components.buttons;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import graph.Graph;
import graph.Node;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import ui.components.GraphComponent;
import util.GetColorName;

public class HintButton extends Button{
    public HintButton() {
        this.setText("HINT");
        this.getStyleClass().addAll("game-scene-button", "hint-button");
        this.setOnAction(e -> {
                GraphComponent.showHint(giveHint());
            });
    }
      // Provide a hint for the player based on the current graph state
    private String giveHint() {
        GraphComponent gc = GraphComponent.getInstance();
        if (gc.getSelectedNode() == null) // Ensure a node is selected
            return "Select a node";
        if (gc.getNodeMap().isEmpty()) // Make sure there are used colors to provide hints
            return "Seriously?";
        if (gc.getSelectedNode().getColor() != Color.WHITE)
            return "Select an uncolored node";
        
        HashMap<Color, Integer> availableColors = new HashMap<>(gc.getUsedColors()); // Initialize available colors as a copy of used colors
        List<Color> unavailableColors = new ArrayList<Color>();    

        // Check adjacent nodes and collect their colors as unavailable
        for (Node neighbour : gc.getSelectedNode().getAdjacents()) {
            if(neighbour.getColor() == Color.WHITE) continue; // Skip uncolored neighbors
            if(!unavailableColors.contains(neighbour.getColor())) unavailableColors.add(neighbour.getColor()); // Add different unavailable color
        }

        // Remove unavailable colors from the available colors 
        for (Color color : unavailableColors) 
            if(availableColors.containsKey(color)) {
                int newValue = availableColors.get(color) - 1;
                if(newValue > 0) availableColors.put(color, newValue);
                else availableColors.remove(color);
        }

        // Construct the hint message
        String colors = "";
        if (!availableColors.isEmpty()) {
            if (Math.round(Math.random()) == 0 || unavailableColors.isEmpty()) { // There are available colors to suggest
                for (Color color : availableColors.keySet()) 
                    colors += GetColorName.of(color) + " or ";

                return "You can use " + colors.substring(0, colors.length() - 4) + ".";
            } 

            // Randomly pick an unavailable color to avoid
            int randomInt = (int) Math.random()*unavailableColors.size();
            return "You shouldn't use " + GetColorName.of(unavailableColors.get(randomInt)); 
        } else if (!unavailableColors.isEmpty()){
            if (Math.round(Math.random()) == 0) { // No available colors, suggest using a new color or avoiding specific ones
                return "You should use a new color";
            }
            for (Color color : unavailableColors) {
                colors += GetColorName.of(color) + " or ";
            }
            return "You can't use " + colors.substring(0, colors.length()-4); 
        } 

        return "You should use a new color";  
    }
}
