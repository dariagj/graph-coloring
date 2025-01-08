package ui.scenes;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import app.App;
import graph.Graph;
import graph.ReadGraph;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.components.buttons.BackButton;

public class FileSelection {
    public static Scene init() {
        Button headerButton = new Button("Select a Graph From File");
        headerButton.setId("header-title");

        Button generateGraphButton = new Button("Generate a Random Graph");
        generateGraphButton.setId("header-button");

        generateGraphButton.setOnAction(e -> {
            SceneManager.getInstance().switchScene(RandomGraph.init());
        });
    
        // Header layout container for the 2 buttons
        HBox header = new HBox(headerButton, generateGraphButton);
        header.setSpacing(20);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 20, 10, 20));
        header.setId("header");
    
        // GridPane to display graph file buttons
        GridPane filesGrid = new GridPane();
        filesGrid.setId("files-grid");
        filesGrid.setHgap(20);
        filesGrid.setVgap(20);
        filesGrid.setAlignment(Pos.CENTER);
    
        // Retrieve graph name from specified folder
        List<String> graphFiles = getGraphFileNames(App.GRAPH_FOLDER_PATH);
                // Display message if no graph is found
                if (graphFiles.isEmpty()) {
                    Label noFilesLabel = new Label("No graph files found in the folder.");
                    noFilesLabel.setId("no-files-label");
                    filesGrid.add(noFilesLabel, 0, 0);
                } else {
                    for (int i = 0; i < graphFiles.size(); i++) {
                        String fileName = graphFiles.get(i);
                        Button fileButton = new Button(fileName);
                        fileButton.getStyleClass().add("file-button");
                        // Load the graph from file and switch to game scene where it is dislayed
                        fileButton.setOnAction(e -> {
                            Graph graph = getGraphFromFile(fileName);
                            SceneManager.getInstance().switchScene(Game.init(graph));
                        });
                        filesGrid.add(fileButton, i % 5, i / 5); // 5 columns
                    }
                }
        
                VBox background = new VBox(header, filesGrid);
                background.setId("background");
                background.setLayoutX(90);
                background.setLayoutY(135);
            
                // Button previousPageButton = new Button("Previous Page");
                // previousPageButton.setId("nav-button");
                // Page indicator
                Label pageIndicator = new Label("1/1");
                pageIndicator.setId("page-indicator");
            
                // Button nextPageButton = new Button("Next Page");
                // nextPageButton.setId("nav-button");
            
                // HBox footer = new HBox(previousPageButton, pageIndicator, nextPageButton);
                HBox footer = new HBox(pageIndicator);
                footer.setId("footer");
        
                // Main layout combining background and footer
                VBox mainLayout = new VBox(background, footer);
                mainLayout.setAlignment(Pos.CENTER);
            
                // Border pane structuring entire screen
                BorderPane fullScreen = new BorderPane();
                fullScreen.setCenter(mainLayout); // Place main layout to center
                fullScreen.setBottom(new BackButton(SelectGraph.init())); // Back button at the bottom
                BorderPane.setAlignment(new BackButton(SelectGraph.init()), Pos.BOTTOM_LEFT);
        
                // Creates scene and applies styles
                Scene menuScene = new Scenes().createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
                
                return menuScene;
            }
                // start getting files and names methods 
            public static Graph getGraphFromFile(String file) {
                ReadGraph graphReader = new ReadGraph();
                return graphReader.getGraph(file); // Read and return graph from file
            }
                // Get the name of graph files from a specific folder
            private static List<String> getGraphFileNames(String folderPath) {
        List<String> fileNames = new ArrayList<>(); // List to store file names
        File folder = new File(folderPath);

        if (folder.isDirectory()) {
            File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt")); // Filter to only show .txt files
            if (files != null) {
                for (File file : files) {
                    fileNames.add(file.getName());
                }
            }
        }

        // Sort file names based on lexicographical order
        fileNames.sort(new Comparator<String>() {
            @Override
            public int compare(String str1, String str2) {
                for(int i = 0; i < str1.length(); i++) {
                    if(str1.charAt(i) != str2.charAt(i)) return str1.charAt(i) - str2.charAt(i); // COmpare characters
                }
                return str1.length() >= str2.length() ? 1 : -1; // Compare lengths if characters are the same
            }
        });

        return fileNames;
    }
}
