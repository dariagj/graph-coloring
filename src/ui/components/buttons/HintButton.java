package ui.components.buttons;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javafx.scene.paint.Color;

public class HintButton {
      // Provide a hint for the player based on the current graph state
    private String giveHint() {
        if (selectedNode == null) // Ensure a node is selected
            return "Select a node";
        if (usedColors.isEmpty()) // Make sure there are used colors to provide hints
            return "Seriously?";
        if (selectedNode.color != Color.WHITE)
            return "Select an uncolored node";
        
        HashMap<Color, Integer> availableColors = new HashMap<>(usedColors); // Initialize available colors as a copy of used colors
        List<Color> unavailableColors = new ArrayList<Color>();    

        // Check adjacent nodes and collect their colors as unavailable
        for(Node neighbour : selectedNode.adjacents) {
            if(neighbour.color == Color.WHITE) continue; // Skip uncolored neighbors
            if(!unavailableColors.contains(neighbour.color)) unavailableColors.add(neighbour.color); // Add different unavailable color
        }

        // Remove unavailable colors from the available colors 
        for(Color color : unavailableColors) 
            decrementOrRemove(availableColors, color);

        // Construct the hint message
        String colors = "";
        if(!availableColors.isEmpty()) {
            if(Math.round(Math.random()) == 0 || unavailableColors.isEmpty()) { // There are available colors to suggest
                for(Color color : availableColors.keySet()) 
                    colors += getColorName(color) + " or ";

                return "You can use " + colors.substring(0, colors.length() - 4) + ".";
            } 

            // Randomly pick an unavailable color to avoid
            int randomInt = (int) Math.random()*unavailableColors.size();
            return "You shouldn't use " + getColorName(unavailableColors.get(randomInt)); 
        } else if(!unavailableColors.isEmpty()){
            if(Math.round(Math.random()) == 0) { // No available colors, suggest using a new color or avoiding specific ones
                return "You should use a new color";
            }
            for(Color color : unavailableColors) {
                colors += getColorName(color) + " or ";
            }
            return "You can't use " + colors.substring(0, colors.length()-4); 
        } 

        return "You should use a new color";  
    }
    //remove color if there are 0 of this color
    public static void decrementOrRemove(HashMap<Color, Integer> map, Color key) {
        if(map.containsKey(key)) {
            int newValue = map.get(key) - 1;
            if(newValue > 0) map.put(key, newValue);
            else map.remove(key);
        }
    }
    // end
}
