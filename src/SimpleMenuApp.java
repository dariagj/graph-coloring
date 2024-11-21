import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SimpleMenuApp extends Application {

    private static final String GRAPH_FOLDER_PATH = "src/graphs";
    private Scene mainScene;
    private Scene menuScene;
    private Label selectionLabel;
    private VBox mainVBox;
    private VBox menuVBox;
    private GridPane gridPane;
    private boolean graphSelectionVisible = false; // Track if graph selection is visible
    private boolean isDarkMode = false; // Track dark mode state
    private Button modeToggleButton; // Dark/light mode button
    private Stage primaryStage;

    private int x = 0;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // Create the dark/light mode button

        modeToggleButton = new Button("Dark Mode");
        modeToggleButton.setOnAction(e -> {
            toggleMode();
            
        });

        selectionLabel = new Label("No graph selected yet.");
        selectionLabel.setStyle("-fx-font-family: 'Times New Roman'; -fx-font-size: 13px");

        //addig the buttons for the 3 different modes

        Button buttonNormal = new Button("Normal mode");
        Button buttonUndo = new Button("Undo");
        Button buttonTimer = new Button("Timer");
        buttonNormal.setOnAction(e ->  { x = 1; primaryStage.setScene(mainScene);});
        buttonUndo.setOnAction(e -> { x = 2; primaryStage.setScene(mainScene);});
        buttonTimer.setOnAction(e -> { x = 3; primaryStage.setScene(mainScene);});

        menuVBox = new VBox(10, modeToggleButton, buttonNormal, buttonUndo, buttonTimer);
        menuVBox.setAlignment(Pos.CENTER);
        menuVBox.setPadding(new Insets(20));
        menuScene = new Scene(menuVBox, 500, 300);
        applyCurrentMode(menuScene);


        // Create the main scene components
        Button chooseGraphButton = new Button("Select a graph from file.");
        chooseGraphButton.setPrefHeight(50);
        Button randomGraphButton = new Button("Generate a random graph.");
        randomGraphButton.setPrefHeight(50);
        selectionLabel = new Label("No graph selected yet.");
        selectionLabel.setStyle("-fx-font-family: 'Times New Roman'; -fx-font-size: 13px");

        // Button actions
        chooseGraphButton.setOnAction(e -> {
            graphSelectionVisible = !graphSelectionVisible; // Toggle visibility
            updateGraphSelectionVisibility();
            moveToTop();
            System.out.println(x);
        });
        randomGraphButton.setOnAction(e -> {
            selectionLabel.setText("Selected: Random Graph");
            graphSelectionVisible = false; // Hide graph selection
            updateGraphSelectionVisibility();
            moveToTop();
            System.out.println(x);
        });

        // Layout for the main scene
        HBox buttonBox = new HBox(10, chooseGraphButton, randomGraphButton);
        buttonBox.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-font-family: 'Times New Roman'; -fx-background-color: #f0bbca; -fx-font-size: 18px");
        // hot pink Mikulas: #a10d74
        buttonBox.setAlignment(Pos.CENTER);

        HBox topBar = new HBox(modeToggleButton);
        topBar.setAlignment(Pos.TOP_RIGHT);
        topBar.setPadding(new Insets(10));

        mainVBox = new VBox(10, topBar, buttonBox, selectionLabel);
        mainVBox.setStyle("-fx-padding: 20; -fx-alignment: center");
        mainVBox.setAlignment(Pos.CENTER);

        mainScene = new Scene(mainVBox, 500, 300);
        applyCurrentMode(mainScene);

        // Initialize the grid for graph buttons
        gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(10));
        gridPane.setAlignment(Pos.CENTER);
        updateGraphSelectionVisibility(); // Update visibility based on initial state

        primaryStage.setTitle("Group 16 graphs");
        primaryStage.setScene(menuScene);
        primaryStage.show();
    }

    private void updateGraphSelectionVisibility() {
        if (graphSelectionVisible) {
            List<String> graphFiles = getGraphFileNames(GRAPH_FOLDER_PATH);
            if (graphFiles.isEmpty()) {
                Label noFilesLabel = new Label("No graph files found in the folder.");
                VBox noFilesBox = new VBox(noFilesLabel);
                noFilesBox.setAlignment(Pos.CENTER);
                gridPane.getChildren().clear();
                gridPane.add(noFilesBox, 0, 0);
            } else {
                gridPane.getChildren().clear(); // Clear previous buttons
                for (int i = 0; i < graphFiles.size(); i++) {
                    String fileName = graphFiles.get(i);
                    Button graphButton = new Button(fileName);
                    graphButton.setStyle("-fx-padding: 25; -fx-font-family: 'Times New Roman'; -fx-font-size: 18px");

                    /* graphButton.setOnAction(e -> {
                        selectionLabel.setText("Selected: " + fileName);
                        graphSelectionVisible = false; // Hide graph selection after selection
                        updateGraphSelectionVisibility();
                    }); */

                    graphButton.setOnAction(e -> {Scene newScene = holdValueX(); primaryStage.setScene(newScene);});
                    // Add button to the grid at row (i / 5) and column (i % 5)
                    gridPane.add(graphButton, i % 5, i / 5);
                }
            }
            mainVBox.getChildren().add(gridPane);
        } else {
            mainVBox.getChildren().remove(gridPane);
        }
    }

    private List<String> getGraphFileNames(String folderPath) {
        List<String> fileNames = new ArrayList<>();
        File folder = new File(folderPath);

        if (folder.isDirectory()) {
            File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt") || name.endsWith(".graph"));
            if (files != null) {
                for (File file : files) {
                    fileNames.add(file.getName());
                }
            }
        }
        return fileNames;
    }

    private void moveToTop() {
        mainVBox.setAlignment(Pos.TOP_CENTER);
    }

    private void toggleMode() {
        isDarkMode = !isDarkMode;
        modeToggleButton.setText(isDarkMode ? "Light Mode" : "Dark Mode");
        applyCurrentMode(mainScene);
        applyCurrentMode(menuScene);
        applyCurrentMode(gridPane); // Apply mode to gridPane as well
    }

    private void applyCurrentMode(Scene scene) {
        if (scene != null) {
            scene.getRoot().setStyle(isDarkMode ? "-fx-background-color: #333333; -fx-text-fill: white;" : "-fx-background-color: white; -fx-text-fill: black;");
            selectionLabel.setStyle(isDarkMode ? "-fx-font-family: 'Times New Roman'; -fx-font-size: 13px; -fx-text-fill: white;" : "-fx-font-family: 'Times New Roman'; -fx-font-size: 13px; -fx-text-fill: black;");
        }
    }

    private void applyCurrentMode(GridPane gridPane) {
        if (gridPane != null) {
            gridPane.setStyle(isDarkMode ? "-fx-background-color: #333333;" : "-fx-background-color: white;");
            for (var node : gridPane.getChildren()) {
                if (node instanceof Button) {
                    node.setStyle(isDarkMode ? "-fx-padding: 25; -fx-font-family: 'Times New Roman'; -fx-font-size: 18px; -fx-text-fill: black;" : "-fx-padding: 25; -fx-font-family: 'Times New Roman'; -fx-font-size: 18px; -fx-text-fill: black;");
                }
            }
        }
    }

    //depending on the value of x go to a different mode
    
    private Scene holdValueX() {
        Label label = new Label("mode: " + x);
        label.setStyle("-fx-font-family: 'Times New Roman'; -fx-font-size: 20px;");
        VBox layout = new VBox(20, label);
        layout.setAlignment(Pos.CENTER);
        return new Scene(layout, 500, 300);
    } 

    public static void main(String[] args) {
        launch(args);
    }
}

