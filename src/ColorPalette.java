// import java.awt.Color;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import java.util.Arrays;


public class ColorPalette extends VBox {
    private static final Color[] BASE_COLORS = {
        Color.PINK, Color.LIGHTPINK, Color.HOTPINK, Color.DEEPPINK, Color.PALEVIOLETRED,
        Color.RED, Color.INDIANRED, Color.CRIMSON, Color.FIREBRICK, Color.DARKRED,
        Color.ORANGE, Color.DARKORANGE, Color.CORAL, Color.TOMATO, Color.SALMON,
        Color.BURLYWOOD, Color.TAN, Color.SANDYBROWN, Color.PERU, Color.SIENNA,
        Color.MOCCASIN,Color.YELLOW, Color.GOLD, Color.GOLDENROD, Color.DARKGOLDENROD,
        Color.LIME, Color.SPRINGGREEN, Color.DARKSEAGREEN, Color.SEAGREEN, Color.FORESTGREEN, 
        Color.PALETURQUOISE, Color.AQUAMARINE, Color.AQUA, Color.MEDIUMAQUAMARINE, Color.DARKTURQUOISE, 
        Color.DEEPSKYBLUE, Color.DODGERBLUE, Color.ROYALBLUE, Color.BLUE,Color.NAVY, 
        Color.ORCHID, Color.DARKVIOLET, Color.PURPLE, Color.INDIGO, Color.DARKSLATEBLUE,
        Color.LIGHTGRAY, Color.SILVER, Color.DIMGRAY, Color.SLATEGRAY, Color.DARKSLATEGRAY
    };

    private Color selectedColor;
    private Rectangle[] colorRectangles;
    private final int NUM_COLORS = 50; 
    private boolean isDarkMode = false;
    
    public ColorPalette() {
        this.selectedColor = Color.WHITE;
        setupPalette();
    }

    private void setupPalette() {
        Font.loadFont(getClass().getResourceAsStream("LuckiestGuy-Regular.ttf"), 12);

        // Create title label
        Label titleLabel = new Label("COLORS");
        titleLabel.setStyle("-fx-text-stroke: #FFFFFF; -fx-text-stroke-weight: 2; -fx-alignment: center");
        titleLabel.setLayoutX(90);
        titleLabel.setLayoutY(157);
        titleLabel.setMaxSize(280, 65);
        
        // Create color picker button
        VBox buttonContainer = new VBox(5);
        buttonContainer.setPadding(new Insets(5));
        
        Label pickColorLabel = new Label("PICK COLOR");
        pickColorLabel.setStyle("-fx-padding: 10; -fx-background-color: #E8E8E8; -fx-background-radius: 5; -fx-alignment: center");
        pickColorLabel.setMaxSize(250, 35);
        pickColorLabel.setLayoutY(244);
        
        // Create color squares container
        GridPane colorContainer = new GridPane();
        colorContainer.setStyle("-fx-background-color: #E8E8E8; -fx-padding: 18 17 32 13; -fx-background-radius: 5;");
        colorContainer.setHgap(10);
        colorContainer.setVgap(16);
        colorContainer.setLayoutX(104);
        colorContainer.setLayoutY(301);
        colorContainer.setMaxSize(250, 486);
                    
        // Get available colors and create rectangles
        Color[] availableColors = getAvailableColors();
        colorRectangles = new Rectangle[availableColors.length];
        
        for (int i = 0; i < availableColors.length; i++) {
            Rectangle rect = new Rectangle(35, 30, availableColors[i]);
            rect.setArcHeight(5);
            rect.setArcWidth(5);
            rect.setStroke(Color.BLACK);
            rect.setStrokeWidth(1);
            
            // Add click handler
            final int colorIndex = i;
            rect.setOnMouseClicked(e -> selectColor(availableColors[colorIndex]));
            rect.hoverProperty().addListener(e -> {
                rect.setCursor(javafx.scene.Cursor.HAND);
            });
            
            colorRectangles[i] = rect;
            colorContainer.add(rect, i % 5, i / 5);
        }
        
        buttonContainer.getChildren().addAll(pickColorLabel, colorContainer);
        
        // Add everything to the palette
        this.getChildren().addAll(titleLabel, buttonContainer);
        this.setStyle("-fx-background-color: #07A0AB; -fx-padding: 10; -fx-background-radius: 20;");
        this.setMaxSize(280, 700);
        this.setLayoutX(90); 
        this.setLayoutY(140);
        
        String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";
        // Add the selected stylesheet
        this.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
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
                rect.setStrokeType(StrokeType.INSIDE);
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
    public void resetSelectedColor() {
        this.selectedColor = Color.WHITE;
        // Reset all rectangles' borders to default
        for (Rectangle rect : colorRectangles) {
            rect.setStrokeWidth(1);
            rect.setStrokeType(StrokeType.CENTERED);
        }
    }
}