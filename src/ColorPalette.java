import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import java.util.Arrays;

public class ColorPalette extends VBox {
    private static final Color[] BASE_COLORS = {
        Color.RED,
        Color.BLUE,
        Color.GREEN,
        Color.ORANGE,
        Color.PURPLE,
        Color.YELLOW,
        Color.CYAN,
        Color.MAGENTA,
        Color.OLIVE,
        Color.TEAL
    };
    
    private Color selectedColor;
    private Rectangle[] colorRectangles;
    private final int NUM_COLORS = 10; 
    
    public ColorPalette() {
        this.selectedColor = Color.WHITE;
        setupPalette();
    }
    
    private void setupPalette() {
        // Create title label
        Label titleLabel = new Label("Color Palette");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // Create color squares container
        HBox colorContainer = new HBox(5);  // 5 pixels spacing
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
            colorContainer.getChildren().add(rect);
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
                rect.setStrokeWidth(3);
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

