import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import java.util.Arrays;

public class ColorPalette extends VBox {
    private static final Color[]BASE_COLORS = {
        Color.PINK, Color.LIGHTPINK, Color.HOTPINK, Color.DEEPPINK, Color.PALEVIOLETRED,
        Color.RED, Color.INDIANRED, Color.CRIMSON, Color.FIREBRICK, Color.DARKRED,
        Color.ORANGE, Color.DARKORANGE, Color.CORAL, Color.TOMATO, Color.SALMON,
        Color.MOCCASIN,Color.YELLOW, Color.GOLD, Color.DARKGOLDENROD, Color.GOLDENROD, 
        Color.LIME,Color.SPRINGGREEN, Color.SEAGREEN, Color.FORESTGREEN, Color.DARKSEAGREEN, 
        Color.PALETURQUOISE, Color.AQUA, Color.AQUAMARINE, Color.MEDIUMAQUAMARINE, Color.DARKTURQUOISE, 
        Color.DEEPSKYBLUE, Color.DODGERBLUE, Color.ROYALBLUE, Color.BLUE,Color.NAVY, 
        Color.ORCHID, Color.DARKVIOLET, Color.PURPLE, Color.INDIGO, Color.DARKSLATEBLUE,
        Color.BURLYWOOD, Color.TAN, Color.PERU, Color.SANDYBROWN, Color.SIENNA, 
        Color.LIGHTGRAY, Color.SILVER, Color.DIMGRAY, Color.SLATEGRAY, Color.DARKSLATEGRAY
    };
    
    private Color selectedColor;
    private Rectangle[] colorRectangles;
    private final int NUM_COLORS = 50; 
    
    public ColorPalette() {
        this.selectedColor = Color.WHITE;
        setupPalette();
    }
    
    private void setupPalette() {
        // Create title label
        Label titleLabel = new Label("Color Palette");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // Create color squares container
        GridPane colorContainer = new GridPane();  // 5 pixels spacing
        colorContainer.setHgap(3);
        colorContainer.setVgap(3);
        colorContainer.setPadding(new Insets(5));
        
        // Get available colors and create rectangles
        Color[] availableColors = getAvailableColors();
        colorRectangles = new Rectangle[availableColors.length];
        
        for (int i = 0; i < availableColors.length; i++) {
            Rectangle rect = new Rectangle(30, 30, availableColors[i]);
            rect.setStroke(Color.BLACK);
            rect.setStrokeWidth(1);
            
            // Add click handler
            final int colorIndex = i;
            rect.setOnMouseClicked(e -> selectColor(availableColors[colorIndex]));
            
            colorRectangles[i] = rect;
            colorContainer.add(rect, i%5, i/5);
        }
        
        // Add everything to the palette
        this.getChildren().addAll(titleLabel, colorContainer);
        this.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-border-color: gray; -fx-border-width: 1;");
    }
    
    private void selectColor(Color color) {
        // Reset all rectangles' borders
        for (Rectangle rect : colorRectangles) {
            rect.setStrokeWidth(1);
        }
        
        // Highlight selected color
        for (Rectangle rect : colorRectangles) {
            if (rect.getFill().equals(color)) {
                // rect.setStrokeWidth(3);
                break;
            }
        }
        
        this.selectedColor = color;
    }
    
    public Color[] getAvailableColors() {
        int colorCount = NUM_COLORS;
        return Arrays.copyOf(BASE_COLORS, colorCount);
    }
    
    public Color getSelectedColor() {
        return selectedColor;
    }
    
    public boolean isValidMove(Color nodeColor, Color[] adjacentColors) {
        return !Arrays.asList(adjacentColors).contains(selectedColor);
    }
}

