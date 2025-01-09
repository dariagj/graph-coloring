package app;

import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import ui.components.Settings;
import ui.scenes.Game;
import ui.scenes.Kingdom;
import ui.scenes.RandomGraph;
import ui.scenes.SceneManager;
import ui.scenes.SelectGraph;
import util.ResourceLoader;

public class App extends Application {
    // Layout of dimensions and behaviours of the graphs
    public final static boolean DEBUG = false;
    public final static boolean showWarnings = true; // Set to false if you don't want warning messages
    public static final String GRAPH_FOLDER_PATH = "graphs"; // "src/graphs if u are not in src folder"


    @Override
    public void start(Stage stage) {
        Font.loadFont(ResourceLoader.getInstance().getFont(), 12); // Custom font
        Settings.getInstance().setupSettings();
        SceneManager.getInstance().setPrimaryStage(stage);
        // Graph graph = getGraphFromFile("graph05.txt");
        // currentMode = Mode.NORMAL_MODE;
        // stage.setScene(gameScene(graph));
        // Main scene and stage setup
        // Game.currentMode = Game.Mode.RANDOM_ORDER_UNDO;
        stage.setScene(Kingdom.init());
        stage.setTitle("Random Graph Visualization");
        stage.show();

        // Background music (path, looping)
      
    }

    public static void main(String[] args) {      
        launch(args);
    }
}