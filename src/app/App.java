package app;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import util.GameTimer;
import util.ScoreManager;

import java.io.File;
import java.util.*;

import graph.ColEdge;
import graph.Graph;
import graph.ReadGraph;

import java.lang.reflect.Modifier;
import java.net.URL;
import java.lang.reflect.Field;

public class App extends Application {

    private List<Integer> vertices = new ArrayList<>();
    private Map<Integer, Node> nodeMap;
    private List<Edge> edges;
    private Map<Integer, NodePos> initialNodePositions;
    private Graph currentGraph;

    // Layout of dimensions and behaviours of the graphs
    public final static boolean DEBUG = false;
    public final static boolean showWarnings = true; // Set to false if you don't want warning messages

    private Stage primaryStage; 

    private static final String GRAPH_FOLDER_PATH = "graphs"; // "src/graphs if u are not in src folder"
    private Scene mainScene;
    
    private HashMap<Color, Integer> usedColors; // Tracks used colors and frequency
    private List<Node> undoneNodes;
    private IntegerProperty nodeNumberListener = new SimpleIntegerProperty();

    private Scene menuScene;
    private Scene gameScene;
    private StackPane centerPane;
    enum Mode { // Represents different app modes
        NO_MODE_SELECTED,
        NORMAL_MODE,
        RANDOM_ORDER,
        RANDOM_ORDER_UNDO
    }
    Mode currentMode;
    private MediaPlayer mediaPlayer; // Background music player
    private boolean isMusicPlaying = false;
    private boolean isSoundOn = false; // Default to OFF
    // UI components for light/dark mode toggle
    private Region handle;
    private StackPane switchContainer;
    private Scene popupScene;
    private Stage popupStage;

    // CSS file paths for styling modes

    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream("LuckiestGuy-Regular.ttf"), 12); // Custom font

        this.primaryStage = stage;
        setupSettings();
        // Graph graph = getGraphFromFile("graph05.txt");
        // currentMode = Mode.NORMAL_MODE;
        // stage.setScene(gameScene(graph));
        // Main scene and stage setup
        stage.setScene(createKingdomsScene());
        stage.setTitle("Random Graph Visualization");
        stage.show();

        // Background music (path, looping)
      
    }

    public static void main(String[] args) {      
        launch(args);
    }
}