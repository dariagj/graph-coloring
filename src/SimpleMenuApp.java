import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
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
    private Label selectionLabel;
    private VBox mainVBox;

    @Override
    public void start(Stage primaryStage) {
        // Create the main scene components
        Button chooseGraphButton = new Button("Select a graph from file.");
        chooseGraphButton.setPrefHeight(50);
        Button randomGraphButton = new Button("Generate a random graph.");
        randomGraphButton.setPrefHeight(50);
        selectionLabel = new Label("No graph selected yet.");
        selectionLabel.setStyle("-fx-font-family: 'Times New Roman'; -fx-font-size: 13px");

        // Button actions
        chooseGraphButton.setOnAction(e -> {
            primaryStage.setScene(createGraphSelectionScene(primaryStage));
            moveToTop();
        });
        randomGraphButton.setOnAction(e -> {
            selectionLabel.setText("Selected: Random Graph");
            moveToTop();
        });

        // Layout for the main scene
        HBox buttonBox = new HBox(10, chooseGraphButton, randomGraphButton);
        buttonBox.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-font-family: 'Times New Roman'; -fx-background-color: lightblue; -fx-font-size: 18px");
        buttonBox.setAlignment(Pos.CENTER);

        mainVBox = new VBox(10, buttonBox, selectionLabel);
        mainVBox.setStyle("-fx-padding: 20; -fx-alignment: center");
        mainVBox.setAlignment(Pos.CENTER);

        mainScene = new Scene(mainVBox, 500, 300);
        primaryStage.setTitle("Group 16 graphs");
        primaryStage.setScene(mainScene);
        primaryStage.show();
    }

    private Scene createGraphSelectionScene(Stage primaryStage) {
    // Create a GridPane for displaying graph buttons in a 4x5 layout
    GridPane gridPane = new GridPane();
    gridPane.setHgap(10);
    gridPane.setVgap(10);
    gridPane.setPadding(new Insets(10));
    gridPane.setAlignment(Pos.CENTER);

    // Get list of graph file names from the folder
    List<String> graphFiles = getGraphFileNames(GRAPH_FOLDER_PATH);
    if (graphFiles.isEmpty()) {
        Label noFilesLabel = new Label("No graph files found in the folder.");
        VBox noFilesBox = new VBox(noFilesLabel);
        noFilesBox.setAlignment(Pos.CENTER);
        return new Scene(noFilesBox, 500, 300);
    } else {
        // Create buttons for each graph and add them to the grid in a 4x5 layout
        for (int i = 0; i < graphFiles.size(); i++) {
            String fileName = graphFiles.get(i);
            Button graphButton = new Button(fileName);
            graphButton.setStyle("-fx-padding: 25; -fx-font-family: 'Times New Roman'; -fx-font-size: 18px");
            graphButton.setOnAction(e -> {
                selectionLabel.setText("Selected: " + fileName);
                primaryStage.setScene(mainScene); // Switch back to the main scene
                moveToTop();
            });
            // Add button to the grid at row (i / 5) and column (i % 5)
            gridPane.add(graphButton, i % 5, i / 5);
        }
    }

    // Add a back button to return to the main scene
    Button backButton = new Button("Back");
    backButton.setOnAction(e -> {
        primaryStage.setScene(mainScene);
    });
    HBox backBox = new HBox(backButton);
    backButton.setPrefWidth(100); // Set the desired width
    backButton.setPrefHeight(40); // Set the desired height
    backBox.setStyle("-fx-padding: 30; -fx-font-family: 'Times New Roman'; -fx-font-size: 16px");
    backBox.setAlignment(Pos.CENTER);

    VBox layout = new VBox(10, gridPane, backBox);
    layout.setAlignment(Pos.CENTER);

    return new Scene(layout, 500, 300);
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

    public static void main(String[] args) {
        launch(args);
    }
}
