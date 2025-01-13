import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.application.Application;
import javafx.application.Platform;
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

import java.io.File;
import java.util.*;

import java.lang.reflect.Modifier;
import java.net.URL;
import java.lang.reflect.Field;

public class App extends Application {

    private List<Integer> vertices = new ArrayList<>();
    private Map<Integer, Node> nodeMap;
    private List<Edge> edges;

    private final static int CIRCLE_RADIUS = 17;
    private final static int MIN_DISTANCE = CIRCLE_RADIUS * 3;
    private Stage primaryStage; 

    private static final String GRAPH_FOLDER_PATH = "graphs"; // "src/graphs if u are not in src folder"
    private Scene mainScene;
    private VBox mainVBox;
    private boolean isDarkMode = false; // Track dark mode state
    private Button modeToggleButton; // Dark/light mode button

    private ColorPalette colorPalette;
    private boolean showWarnings = true; // Set to false if you don't want warning messages
    private List<Color> usedColors; 

    private Scene menuScene;
    private StackPane centerPane;
    private int currentNodeNumber = 1;
    enum Mode {
        NO_MODE_SELECTED,
        NORMAL_MODE,
        RANDOM_ORDER,
        RANDOM_ORDER_UNDO
    }
    Mode currentMode;
    private MediaPlayer mediaPlayer;
    private boolean isMusicPlaying = false;
    private Region handle;
    private StackPane switchContainer;

    final String lightMode = getClass().getResource("/styles/light-mode.css").toExternalForm();
    final String darkMode = getClass().getResource("/styles/dark-mode.css").toExternalForm();
    final String generalStyles = getClass().getResource("/styles/styles.css").toExternalForm();

    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream("LuckiestGuy-Regular.ttf"), 12);

        this.primaryStage = stage;

        stage.setScene(createKingdomsScene());
        stage.setTitle("Random Graph Visualization");
        stage.show();


        String musicFile = "background.music.mp3"; // Simplified path since it's in the bin
        Media media = new Media(getClass().getResource(musicFile).toExternalForm());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); 
    }

    private Scene createSceneWithStyles(Parent root) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(generalStyles);
        applyCurrentMode(scene);
        return scene;
    }

    private Scene createSceneWithStyles(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(generalStyles);
        applyCurrentMode(scene);
        return scene;
    }

    private Scene createKingdomsScene() {
        // Root layout
        StackPane root = new StackPane();
    
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("kingdoms-background");
        URL imagePath = getClass().getResource("/images/Background_option_1.png");
        if (imagePath == null) {
            System.out.println("Image file not found! Ensure it's in src/images and correctly built to the output directory.");
            return new Scene(new Label("Background image not found"), 1440, 850);
        }
    
        backgroundPane.setStyle("-fx-background-image: url('" +
                imagePath.toExternalForm() + "'); "
            );
    
        // Add title
        Label kingdomTitle = new Label("KINGDOMS\nOF\nCHROMATICA");
        kingdomTitle.setId("kingdom-title");

        // Create a StackPane to hold the title label with padding and background
        StackPane kingdomTitleStack = new StackPane();
        kingdomTitleStack.setId("kingdom-title-stack");

        kingdomTitleStack.getChildren().add(kingdomTitle);

        // Wrap kingdomTitleStack in an HBox to center it and prevent stretching
        HBox titleContainer = new HBox(kingdomTitleStack);
        titleContainer.setAlignment(Pos.CENTER);
    
        // Add play button
        Button playButton = new Button("PLAY");
        playButton.setId("play-button");

        playButton.setOnMouseEntered(e -> {
            playButton.setStyle("-fx-background-color: rgba(39, 174, 96, 0.6);cursor:pointer;");
        });
        playButton.setOnMouseExited(e -> {
            playButton.setStyle("-fx-background-color: rgba(46, 204, 113, 0.6);cursor:normal;");
        });

        playButton.setOnAction(event -> {
            primaryStage.setScene(createRulesScene());
        });
        StackPane settingsButton = addSettingsButton();
        
        // Center layout for title and button
        VBox centerLayout = new VBox(30, settingsButton,titleContainer, playButton); // Adjust spacing between title and button
        centerLayout.setAlignment(Pos.CENTER);
    
        // Add components to root
        root.getChildren().addAll(backgroundPane, centerLayout);
        
        return createSceneWithStyles(root, 1440, 850);
    }

    private void toggleDarkMode(Scene scene) {
        isDarkMode = !isDarkMode;
        applyCurrentMode(scene);
    }

    private void applyCurrentMode(Scene scene) {   
        if (isDarkMode) {
            scene.getStylesheets().remove(lightMode);
            scene.getStylesheets().add(darkMode);
        } else {
            scene.getStylesheets().remove(darkMode);
            scene.getStylesheets().add(lightMode);
        }
    }

    private HBox createToggle(String labelText) {
        Label toggleText = new Label(labelText);
        toggleText.getStyleClass().add("toggle-button-label");
        
        ToggleButton toggleButton = new ToggleButton("ON");
        toggleButton.getStyleClass().add("toggle-button");
    
        // Check if the toggle is for music control
        if (labelText.equalsIgnoreCase("MUSIC")) {
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    if (mediaPlayer != null) {
                        mediaPlayer.play();
                        isMusicPlaying = true;
                    }
                } else {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white;");
                    if (mediaPlayer != null) {
                        mediaPlayer.pause();
                        isMusicPlaying = false;
                    }
                }
            });
        } else {
            // Existing toggle button behavior for other settings
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                } else {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white;");
                }
            });
        }
        HBox toggleBox = new HBox(10, toggleText, toggleButton);
        toggleBox.setAlignment(Pos.CENTER);
        return toggleBox;
    }

    private void moveToggleAndApply(Region handle, Scene scene) {
        toggleDarkMode(scene);
        if (isDarkMode) {
            handle.setTranslateX(0); // Move handle to the left for dark mode
        } else {
            handle.setTranslateX(9);  // Move handle to the right for light mode
        }
    }

    private HBox switchtoggle() {
        // Toggle switch for light/dark mode
        Label sunIcon = new Label("☀️");
        sunIcon.setMinHeight(30);
        Label moonIcon = new Label("🌙");
        moonIcon.setMinHeight(30);
        Region toggleSwitch = new Region();
        toggleSwitch.setId("toggle-switch");
        
        handle = new Region();
        handle.setId("handle");

        switchContainer = new StackPane(toggleSwitch, handle);
        switchContainer.setId("switch-container");
        
        HBox toggleContainer = new HBox(moonIcon, switchContainer, sunIcon);
        toggleContainer.setId("toggle-container");

        return toggleContainer;
    }

    public Scene gameModes() {        
        // Title
        Label pickGameModeLabel = new Label("PICK GAME MODE");
        pickGameModeLabel.getStyleClass().add("pick-game-mode-label");

        // Center the title within the layout
        VBox titleBox = new VBox(pickGameModeLabel);
        titleBox.setAlignment(Pos.CENTER);
        
        // Buttons with specific colors and styles
        Button buttonNormal = new Button("TO THE BITTER END");
        buttonNormal.getStyleClass().addAll("game-button", "purple");
    
        Button buttonUndo = new Button("I CHANGED MY MIND");
        buttonUndo.getStyleClass().addAll("game-button", "green");
    
        Button buttonRandomOrder = new Button("RANDOM ORDER");
        buttonRandomOrder.getStyleClass().addAll("game-button", "brown");
    
        Button buttonRandomMode = new Button("RANDOM MODE");
        buttonRandomMode.getStyleClass().addAll("game-button", "blue");
    
        // Set button actions
        buttonNormal.setOnAction(e -> {
            currentMode = Mode.NORMAL_MODE;
            primaryStage.setScene(showSelectGraph());
        });
    
        buttonUndo.setOnAction(e -> {
            currentMode = Mode.RANDOM_ORDER_UNDO;
            primaryStage.setScene(showSelectGraph());
        });
    
        buttonRandomOrder.setOnAction(e -> {
            currentMode = Mode.RANDOM_ORDER;
            primaryStage.setScene(showSelectGraph());
        });
    
        buttonRandomMode.setOnAction(e -> {
            primaryStage.setScene(showSelectGraph());
        });
    
        // Buttons arranged in a grid
        GridPane modesPane = new GridPane();
        modesPane.setId("modes-pane");

        modesPane.add(buttonNormal, 0, 0);
        modesPane.add(buttonUndo, 1, 0);
        modesPane.add(buttonRandomOrder, 0, 1);
        modesPane.add(buttonRandomMode, 1, 1);
    
        // Combine all elements
        BorderPane root = new BorderPane();
        root.setTop(switchtoggle());
        Button testButton = new Button("RUN ALGORITHM TEST");
testButton.getStyleClass().addAll("game-button", "blue");
testButton.setOnAction(e -> compareAlgorithms());
modesPane.add(testButton, 0, 2);
        
        root.setCenter(new VBox(30, titleBox, modesPane));
    
        menuScene = createSceneWithStyles(root, 1440, 850);
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, menuScene); // Trigger mode change on click
            // System.out.println("heeloo");
        });

        return menuScene;
    }

    private void showInGameSettingsPopup() {
        Stage popupStage = new Stage();
        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations

        // Settings Panel
        BorderPane settingsPanel = new BorderPane();
        settingsPanel.setPadding(new Insets(15));
        settingsPanel.setPrefSize(350, 250); // Adjust panel size to a rectangle
    
        // Title at the top of the panel
        Label title = new Label("SETTINGS");
        title.setFont(Font.font(30));
        title.setTextFill(Color.BLACK); // Default to black for light mode
    
        // Close Button ("X" in the top-right corner)
        Button closeButton = new Button("X");
        closeButton.setFont(Font.font(20));
        closeButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: black;");
        closeButton.setOnAction(e -> popupStage.close());
    
        // Top layout: BorderPane to center the title
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        topBar.setCenter(title); // Center the title
        topBar.setRight(closeButton); // Place the close button on the right
    
        // Add the top bar to the settings panel
        settingsPanel.setTop(topBar);
    
        // Create UI components
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(10));
    
        Button restartButton = new Button("RESTART");
        Button quitButton = new Button("QUIT GAME");
        //start
        Button rulesButton = new Button("RULES");
rulesButton.getStyleClass().add("settings-button");
rulesButton.setOnAction(e -> {
    Stage rulesStage = new Stage();
    rulesStage.initModality(Modality.APPLICATION_MODAL);
    rulesStage.initStyle(StageStyle.UNDECORATED);
    
    Scene rulesScene = createRulesScene();
    rulesStage.setScene(rulesScene);
    
    popupStage.close();
    rulesStage.show();
});
//end
        restartButton.getStyleClass().add("restart-quit-button");
        quitButton.getStyleClass().add("restart-quit-button");

        quitButton.setOnAction(e -> {
            System.out.println("==== QUIT BUTTON CLICKED ====");
            currentMode = Mode.NO_MODE_SELECTED;
            popupStage.close();
            Scene gameModeScene = gameModes();
            System.out.println("Switching to game modes scene");
            primaryStage.setScene(gameModeScene);
        });        

        restartButton.setOnAction(e -> {
            System.out.println("==== RESTART BUTTON CLICKED ====");
            restartGame();
            popupStage.close();
        });        

        HBox musicToggle = createToggle("MUSIC");
        HBox soundToggle = createToggle("SOUND");
        //settings button
        rulesButton.getStyleClass().add("settings-button");
rulesButton.setOnAction(e -> {
    Stage rulesStage = new Stage();
    rulesStage.initModality(Modality.APPLICATION_MODAL);
    rulesStage.initStyle(StageStyle.UNDECORATED);
    
    Scene rulesScene = createRulesScene();
    rulesStage.setScene(rulesScene);
    
    popupStage.close();
    rulesStage.show();
});
contentBox.getChildren().addAll(restartButton, quitButton, rulesButton, musicToggle, soundToggle);
        // Toggle Button for switching modes
        ToggleButton modeToggle = new ToggleButton("Switch to Dark Mode");
        contentBox.getChildren().add(modeToggle);
    
        // Add the content box to the settings panel
        settingsPanel.setCenter(contentBox);
    
        // Default to light mode initially
        // Create the popup scene with only the settings panel
        Scene popupScene = createSceneWithStyles(settingsPanel);

        modeToggle.setOnAction(e -> {
           toggleDarkMode(popupScene);
            if (isDarkMode) modeToggle.setText("Switch to Light Mode");
            else modeToggle.setText("Switch to Dark Mode");
        });

        popupStage.setScene(popupScene);
    
        // Show the popup
        popupStage.show();
    }

    public Graph getGraphFromFile(String file) {
        ReadGraph graphReader = new ReadGraph();
        return graphReader.getGraph(file);
    }

    private Scene showSelectGraph() {
        // Create the dark/light mode button
        modeToggleButton = new Button("Dark Mode");

        // Create the main scene components
        Button chooseGraphButton = new Button("Select a graph from file.");
        chooseGraphButton.setPrefHeight(50);
        Button randomGraphButton = new Button("Generate a random graph.");
        randomGraphButton.setPrefHeight(50);
        Button backButton = new Button("Back");
        backButton.setPrefHeight(50);
        
        // Button actions
        chooseGraphButton.setOnAction(e -> {
            Scene fileSelectionScene = fileSelectionScene();
            primaryStage.setScene(fileSelectionScene);
        });
        randomGraphButton.setOnAction(e -> {
            Scene randomGraphScene = setupRandomSelectMenu(); // Set up the random graph menu scene
            primaryStage.setScene(randomGraphScene); 
        });
        backButton.setOnAction(e -> {
            currentMode = Mode.NO_MODE_SELECTED;
            Scene gameModeScene = gameModes();
            primaryStage.setScene(gameModeScene);
        });
        
        // Layout for the main scene
        HBox buttonBox = new HBox(10, chooseGraphButton, randomGraphButton);
        buttonBox.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: #f0bbca; -fx-font-size: 18px");
        // hot pink Mikulas: #a10d74
        buttonBox.setAlignment(Pos.CENTER);
        
        HBox topBar = new HBox(modeToggleButton);
        topBar.setAlignment(Pos.TOP_RIGHT);
        topBar.setPadding(new Insets(10));
        
        mainVBox = new VBox(10, topBar, buttonBox);
        mainVBox.setStyle("-fx-padding: 20; -fx-alignment: center");
        mainVBox.setAlignment(Pos.CENTER);
        BorderPane root = new BorderPane();
        root.setCenter(mainVBox);
        root.setBottom(backButton);
        backButton.setTranslateX(950);
                
        // Initialize the grid for graph buttons
        mainScene = createSceneWithStyles(root, 1440, 850);

        modeToggleButton.setOnAction(e -> {
            toggleDarkMode(mainScene);            
        });

        return mainScene;
    }

    private StackPane addSettingsButton() {
        ImageView settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/resources/settings-icon.png")));
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(50);
        settingsIcon.setOnMouseClicked(event -> showInGameSettingsPopup());

        StackPane settingsPane = new StackPane();

        settingsPane.setPrefSize(50, 50);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(settingsIcon, new Insets(10));
        settingsPane.getChildren().add(settingsIcon);
        return settingsPane;
    }
    
    private Scene fileSelectionScene() {
        Button headerButton = new Button("Select a Graph From File");
        headerButton.setId("header-title");
    
        Button generateGraphButton = new Button("Generate a Random Graph");
        generateGraphButton.setId("header-button");
    
        HBox header = new HBox(headerButton, generateGraphButton);
        header.setSpacing(20);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 20, 10, 20));
        header.setId("header");
    
        // GridPane for file buttons
        GridPane filesGrid = new GridPane();
        filesGrid.setId("files-grid");
        filesGrid.setHgap(20);
        filesGrid.setVgap(20);
        filesGrid.setAlignment(Pos.CENTER);
    
        List<String> graphFiles = getGraphFileNames(GRAPH_FOLDER_PATH);
        if (graphFiles.isEmpty()) {
            Label noFilesLabel = new Label("No graph files found in the folder.");
            noFilesLabel.setId("no-files-label");
            filesGrid.add(noFilesLabel, 0, 0);
        } else {
            for (int i = 0; i < graphFiles.size(); i++) {
                String fileName = graphFiles.get(i);
                Button fileButton = new Button(fileName);
                fileButton.getStyleClass().add("file-button");
                fileButton.setOnAction(e -> {
                    Graph graph = getGraphFromFile(fileName);
                    primaryStage.setScene(gameScene(graph));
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
    
        Label pageIndicator = new Label("1/1");
        pageIndicator.setId("page-indicator");
    
        // Button nextPageButton = new Button("Next Page");
        // nextPageButton.setId("nav-button");
    
        // HBox footer = new HBox(previousPageButton, pageIndicator, nextPageButton);
        HBox footer = new HBox(pageIndicator);
        footer.setId("footer");
    
        Button backButton = new Button("Back");
        backButton.setId("back-button");
        backButton.setOnAction(e -> {
            Scene showSelectGraph = showSelectGraph();
            primaryStage.setScene(showSelectGraph);
        });
        
        VBox mainLayout = new VBox(switchtoggle(), background, footer);
        mainLayout.setAlignment(Pos.CENTER);
    
        BorderPane fullScreen = new BorderPane();
        fullScreen.setCenter(mainLayout);
        fullScreen.setBottom(backButton);
        BorderPane.setAlignment(backButton, Pos.BOTTOM_LEFT);
    
        Scene scene = createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, scene); 
        });
        return scene;
    } 
    
    private List<String> getGraphFileNames(String folderPath) {
        List<String> fileNames = new ArrayList<>();
        File folder = new File(folderPath);

        if (folder.isDirectory()) {
            File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));
            if (files != null) {
                for (File file : files) {
                    fileNames.add(file.getName());
                }
            }
        }

        fileNames.sort(new Comparator<String>() {
            @Override
            public int compare(String str1, String str2) {
                for(int i = 0; i < str1.length(); i++) {
                    if(str1.charAt(i) != str2.charAt(i)) return str1.charAt(i) - str2.charAt(i);
                }
                return str1.length() >= str2.length() ? 1 : -1;
            }
        });

        return fileNames;
    }

    private Scene gameScene(Graph graph) {
        BorderPane gameWindow = new BorderPane();
        addSettingsToGame(gameWindow);//new
        colorPalette = new ColorPalette();
        colorPalette.setAlignment(Pos.TOP_RIGHT);
        gameWindow.setLeft(colorPalette);

        Pane timerPane = new Pane();
        timerPane.setLayoutX(400);
        timerPane.setLayoutY(20);
        GameTimer timer = new GameTimer(timerPane);
        timer.start();
        gameWindow.getChildren().add(timerPane);

        // check if current scene requires computer order
        if(currentMode == Mode.RANDOM_ORDER_UNDO) {
            Button undoButton = new Button("UNDO");
            undoButton.setOnAction(e -> {
                //WIP
            });
            gameWindow.setBottom(undoButton);
            undoButton.setTranslateX(400);
            
        }

        boolean enableComputerOrder = (currentMode == Mode.RANDOM_ORDER) || (currentMode == Mode.RANDOM_ORDER_UNDO);
        Pane graphPane = createGraphPane(graph, enableComputerOrder, 600, 400);
        // gameWindow.getChildren().add(graphPane);
        centerPane = new StackPane();
        centerPane.getChildren().add(graphPane);

        gameWindow.setCenter(centerPane);
        Scene gameScene = createSceneWithStyles(gameWindow, 1440, 850);

        return gameScene;
    }

    public Pane createGraphPane(Graph graph, boolean enableComputerOrdering, double width, double height) {
        Pane graphPane = new Pane();

        usedColors = new ArrayList<Color>();
        nodeMap = new HashMap<>();
        edges = new ArrayList<>();

        // Added a Set to check for duplicate edges
        Set<Edge> edgeSet = new HashSet<>();

        for (ColEdge edge : graph.getEdges()) {
            Node sourceNode = createNode(edge.v);
            Node targetNode = createNode(edge.u);
            // Node sourceNode = nodeMap.computeIfAbsent(edge.u, Node::new);
            // Node targetNode = nodeMap.computeIfAbsent(edge.v, Node::new);
            sourceNode.adjacents.add(targetNode);
            targetNode.adjacents.add(sourceNode);

            Edge newEdge = new Edge(sourceNode, targetNode);
            if (!edgeSet.contains(newEdge)) {
                edges.add(newEdge);
                edgeSet.add(newEdge);
            }
        }

        List<Set<Node>> components = detectComponents();
        layoutComponents(components, width, height);

        //if there needs to be random  numbering
        int i = 0;
        int[] random_ints = new Random()
                .ints(1, nodeMap.size()+1)
                .distinct()
                .limit(nodeMap.size())
                .toArray();

        for (Node node : nodeMap.values()) {
            Pane paneNode = node.pane;
            paneNode.setLayoutX(node.x);
            paneNode.setLayoutY(node.y);
            if(enableComputerOrdering) {
                Circle circle = (Circle) paneNode.getChildren().get(0);
                node.numberInOrder = random_ints[i];
                Text nodeOrderText = new Text("" + node.numberInOrder);
                nodeOrderText.setMouseTransparent(true);

                nodeOrderText.xProperty().bind(circle.centerXProperty().subtract(nodeOrderText.layoutBoundsProperty().get().getWidth() / 2));
                nodeOrderText.yProperty().bind(circle.centerYProperty().add(nodeOrderText.layoutBoundsProperty().get().getHeight() / 4));
                
                paneNode.getChildren().add(nodeOrderText);
                i++;
            }
            graphPane.getChildren().add(paneNode);
        }

        for (Edge edge : edges) {
            Line line = connectNode(edge.source.pane, edge.target.pane);
            graphPane.getChildren().add(line);
            line.getStyleClass().add("node-line");
            line.toBack();
            edge.line = line;
        }

        return graphPane;
    }

    // Detect connected components in the graph
    private List<Set<Node>> detectComponents() {
        List<Set<Node>> components = new ArrayList<>();
        Set<Node> visited = new HashSet<>();

        for (Node node : nodeMap.values()) {
            if (!visited.contains(node)) {
                Set<Node> component = new HashSet<>();
                exploreComponent(node, visited, component);
                components.add(component);
            }
        }

        return components;
    }

    private void exploreComponent(Node node, Set<Node> visited, Set<Node> component) {
        Queue<Node> queue = new LinkedList<>();
        queue.add(node);
        visited.add(node);

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            component.add(current);

            for (Node neighbor : current.adjacents) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
    }

    private void layoutComponents(List<Set<Node>> components, double width, double height) {
        int numComponents = components.size();
        int gridSize = (int) Math.ceil(Math.sqrt(numComponents)); // Define a grid for components

        double componentWidth = width / gridSize;
        double componentHeight = height / gridSize;

        int row = 0;
        int col = 0;

        for (Set<Node> component : components) {
            double centerX = componentWidth * col + componentWidth / 2;
            double centerY = componentHeight * row + componentHeight / 2;
            layoutComponent(component, centerX, centerY, Math.min(componentWidth, componentHeight) / 2 - CIRCLE_RADIUS * 2);

            col++;
            if (col >= gridSize) {
                col = 0;
                row++;
            }
        }
    }

    // Layout each component within a bounded area
    private void layoutComponent(Set<Node> component, double centerX, double centerY, double radius) {
        int numNodes = component.size();
        double angleIncrement = 2 * Math.PI / numNodes;

        // Compute the minimal required radius to prevent overlapping
        double minRadius = (MIN_DISTANCE / (2 * Math.sin(Math.PI / numNodes)));
        radius = Math.max(radius, minRadius);

        // Initial circular layout for component nodes
        int i = 0;
        for (Node node : component) {
            node.x = centerX + radius * Math.cos(i * angleIncrement);
            node.y = centerY + radius * Math.sin(i * angleIncrement);
            i++;
        }

        // Apply force-directed layout to spread nodes within the component
        applyForceDirectedLayout(component, radius, centerX, centerY);
    }

    private void applyForceDirectedLayout(Set<Node> component, double radius, double centerX, double centerY) {
        double area = Math.PI * radius * radius;
        int numNodes = component.size();
        double k = Math.sqrt(area / numNodes);
        int iterations = 500;
        double temperature = radius / 2;

        for (int i = 0; i < iterations; i++) {
            for (Node v : component) {
                v.dx = 0;
                v.dy = 0;
            }

            // Repulsive forces within component
            for (Node v : component) {
                for (Node u : component) {
                    if (v != u) {
                        double deltaX = v.x - u.x;
                        double deltaY = v.y - u.y;
                        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;

                        double force = (k * k) / distance;
                        if (distance < MIN_DISTANCE) {
                            force *= 10;
                        }

                        v.dx += (deltaX / distance) * force;
                        v.dy += (deltaY / distance) * force;
                    }
                }
            }

            // Attractive forces between connected nodes
            for (Edge e : edges) {
                if (component.contains(e.source) && component.contains(e.target)) {
                    Node v = e.source;
                    Node u = e.target;
                    double deltaX = v.x - u.x;
                    double deltaY = v.y - u.y;
                    double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;
                    double force = (distance * distance) / k;

                    double fx = (deltaX / distance) * force;
                    double fy = (deltaY / distance) * force;
                    v.dx -= fx;
                    v.dy -= fy;
                    u.dx += fx;
                    u.dy += fy;
                }
            }

            // Update positions within bounds of the component's area
            for (Node v : component) {
                double dx = v.dx;
                double dy = v.dy;
                double displacement = Math.sqrt(dx * dx + dy * dy) + 0.01;
                double limitedDist = Math.min(displacement, temperature);
                v.x += (dx / displacement) * limitedDist;
                v.y += (dy / displacement) * limitedDist;

                // Keep nodes within the component's bounding circle
                double deltaX = v.x - centerX;
                double deltaY = v.y - centerY;
                double distFromCenter = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
                if (distFromCenter > radius) {
                    v.x = centerX + (v.x - centerX) * radius / distFromCenter;
                    v.y = centerY + (v.y - centerY) * radius / distFromCenter;
                }
            }
            temperature *= 0.95;
        }
    }

    private Node createNode(int id) {
        Circle circle = new Circle(CIRCLE_RADIUS);
        circle.getStyleClass().add("node-circle");

        Pane nodePane = new Pane(circle);
        nodePane.setLayoutX(0);
        nodePane.setLayoutY(0);
        nodePane.setId("node" + id);
        vertices.add(id);

        Node node = nodeMap.computeIfAbsent(id, Node::new);
        node.pane = nodePane;
        enableDragAndColoring(circle, node);

        return node;
    }

    private Line connectNode(Pane node1, Pane node2) {
        Circle circle1 = (Circle) node1.getChildren().get(0);
        Circle circle2 = (Circle) node2.getChildren().get(0);

        Line line = new Line();
        line.setStartX(node1.getLayoutX() + circle1.getTranslateX());
        line.setStartY(node1.getLayoutY() + circle1.getTranslateY());
        line.setEndX(node2.getLayoutX() + circle2.getTranslateX());
        line.setEndY(node2.getLayoutY() + circle2.getTranslateY());

        return line;
    }

    private void enableDragAndColoring(Circle circle, Node node) {
        final Delta dragDelta = new Delta();
        Pane nodePane = node.pane;
        circle.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown()) { // Left click for dragging
                dragDelta.x = nodePane.getLayoutX() - event.getSceneX();
                dragDelta.y = nodePane.getLayoutY() - event.getSceneY();
                
                showHint(giveHint(node));
                circle.setStroke(Color.BLUE);
                circle.setCursor(javafx.scene.Cursor.MOVE);
    
            } else if (event.isSecondaryButtonDown()) { // Right click for coloring
                Color[] adjacentColors = getAdjacentColors(node);
                Color selectedColor = colorPalette.getSelectedColor();
                
                System.out.println("Selected color: " + selectedColor);
                System.out.println("Node color: " + node.color);
                System.out.println("Adjacent colors: ");
                for (Color c : adjacentColors) {
                    System.out.println(" - " + c);
                }
                
                if(selectedColor == Color.WHITE) {
                    System.out.println("Warning: No color selected");
                    showWarning("Choose a color.");
                } else if(orderMatters() && node.numberInOrder != currentNodeNumber) {
                    System.out.println("Warning: Wrong node order");
                    showWarning("You need to color node " + currentNodeNumber);
                } else if (node.color != Color.WHITE) {
                    System.out.println("Warning: Node already colored");
                    showWarning("Node is already colored.");
                } else {
                    boolean isValidMove = true;
                    for (Color adjColor : adjacentColors) {
                        if (adjColor.equals(selectedColor)) {
                            isValidMove = false;
                            break;
                        }
                    }
                    
                    if (isValidMove) {
                        System.out.println("Coloring node with: " + selectedColor);
                        circle.setFill(selectedColor);
                        node.color = selectedColor;
                        currentNodeNumber++;
                        if (!usedColors.contains(selectedColor))
                            usedColors.add(selectedColor);
                    } else {
                        System.out.println("Warning: Invalid move - color conflict");
                        showWarning("Invalid move! Adjacent nodes cannot share the same color.");
                    }
                }
            }
        });
    
        circle.setOnMouseDragged((MouseEvent event) -> {
            double newX = event.getSceneX() + dragDelta.x;
            double newY = event.getSceneY() + dragDelta.y;
    
            nodePane.setLayoutX(newX);
            nodePane.setLayoutY(newY);
            updateEdges();
        });
    
        circle.setOnMouseReleased((MouseEvent event) -> {
            circle.setCursor(javafx.scene.Cursor.HAND);
            circle.setStroke(Color.BLACK);
        });
    
        circle.setCursor(javafx.scene.Cursor.HAND);
    }

    private boolean orderMatters() {
        return currentMode == Mode.RANDOM_ORDER || currentMode == Mode.RANDOM_ORDER_UNDO;
    }

    private void updateEdges() {
        for (Edge edge : edges) {
            Line line = edge.line;
            line.setStartX(edge.source.pane.getLayoutX());
            line.setStartY(edge.source.pane.getLayoutY());
            line.setEndX(edge.target.pane.getLayoutX());
            line.setEndY(edge.target.pane.getLayoutY());
        }
    }

    private Scene setupRandomSelectMenu() {
        BorderPane root = new BorderPane();
        FlowPane menuPane = new FlowPane();
        menuPane.setAlignment(Pos.CENTER);
        menuPane.setHgap(10);
    
        Button backButton = new Button("Back");
        backButton.setOnAction(e -> primaryStage.setScene(showSelectGraph()));
    
        Button modeToggleButton = new Button("Dark Mode");
        modeToggleButton.setOnAction(e -> {
            isDarkMode = !isDarkMode;
            modeToggleButton.setText(isDarkMode ? "Light Mode" : "Dark Mode");
            String cssFile = isDarkMode ? "dark-mode.css" : "light-mode.css";
            root.getScene().getStylesheets().clear();
            root.getScene().getStylesheets().add(getClass().getResource(cssFile).toExternalForm());
        });
    
        Label verticesLabel = new Label("Number of Vertices:");
        TextField verticesField = new TextField();
        verticesField.setPrefWidth(50);
    
        Label edgesLabel = new Label("Number of Edges:");
        TextField edgesField = new TextField();
        edgesField.setPrefWidth(50);
    
        Button generateButton = new Button("Generate Graph");
        generateButton.setOnAction(e -> {
            try {
                int vertices = Integer.parseInt(verticesField.getText());
                int edges = Integer.parseInt(edgesField.getText());
    
                if (edges < vertices - 1 || edges > vertices * (vertices - 1) / 2) {
                    showAlert("Invalid number of edges", "Must be between " +
                            (vertices - 1) + " and " + (vertices * (vertices - 1) / 2) + ".");
                    return;
                }
                Graph graph = new Graph(vertices, edges);
                graph.generateRandomConnectedGraph();
                Scene game = gameScene(graph);
                primaryStage.setScene(game);
            } catch (NumberFormatException ex) {
                showAlert("Input Error", "Please enter valid numbers for vertices and edges.");
            }
        });
    
        menuPane.getChildren().addAll(verticesLabel, verticesField, edgesLabel, edgesField, generateButton, backButton, modeToggleButton);
        root.setTop(menuPane);
        root.setPrefSize(1000, 700);
    
        Scene scene = new Scene(root);
        String initialCss = isDarkMode ? "dark-mode.css" : "light-mode.css";
        scene.getStylesheets().add(getClass().getResource(initialCss).toExternalForm());
        return scene;
    }
    
    
    // Display an alert for errors or validation messages
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private Color[] getAdjacentColors(Node node) {
        ArrayList<Color> colors = new ArrayList<>();
 
        for(Node neighbourNode : node.adjacents)
            colors.add(neighbourNode.color);
                
        return colors.toArray(new Color[0]);
    }

    private void showWarning(String message) {
        Label warning = new Label(message);
        warning.getStyleClass().add("warning-label");
       
        centerPane.getChildren().add(warning);

        new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> centerPane.getChildren().remove(warning));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private String giveHint(Node selectedNode) {
        List<Color> availableColors = new ArrayList<>(usedColors); // proper copy, not same reference
        List<Color> unavailableColors = new ArrayList<Color>();    

        for(Node neighbour : selectedNode.adjacents) {
            if(neighbour.color == Color.WHITE) continue; 
            if(!unavailableColors.contains(neighbour.color)) unavailableColors.add(neighbour.color);
        }
        availableColors.removeIf(unavailableColors::contains); // remove color only if it's in the unavailable list

        String colors = "";
        if(!availableColors.isEmpty()) {
            if(Math.round(Math.random()) == 0 || unavailableColors.isEmpty()) {
                for(Color color : availableColors) 
                    colors += getColorName(color) + " or ";

                return "You can use " + colors.substring(0, colors.length() - 4) + ".";
            } 

            int randomInt = (int) Math.random()*unavailableColors.size();
            return "You shouldn't use " + getColorName(unavailableColors.get(randomInt)); 
        } else if(!unavailableColors.isEmpty()){
            if(Math.round(Math.random()) == 0) {
                return "You should use a new color";
            }
            for(Color color : unavailableColors) {
                colors += getColorName(color) + " or ";
            }
            return "You can't use " + colors.substring(0, colors.length()-4); 
        } 

        return "You should use a new color";  
    }

    private static String getColorName(Color color) {
        // Use reflection to find the field name corresponding to the color
        Field[] fields = Color.class.getDeclaredFields();
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType().equals(Color.class)) {
                try {
                    if (color.equals(field.get(null))) {
                        return field.getName();
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }
        return "Unknown Color";
    }

    private void showHint(String message) {
        Label hint = new Label(message);
        hint.setStyle("-fx-background-color: #ffebee; -fx-padding: 5px; -fx-border-color: #a10d74; -fx-font-size: 24");
        hint.setLayoutX(225);
        hint.setLayoutY(350);

        centerPane.getChildren().add(hint);

        new Thread(() -> {
            try {
                Thread.sleep(1200);
                Platform.runLater(() -> centerPane.getChildren().remove(hint));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
    //start
    private void restartGame() {
        // Clear all colors from nodes
        for (Node node : nodeMap.values()) {
            Circle circle = (Circle) node.pane.getChildren().get(0);
            circle.setFill(Color.WHITE);
            node.color = Color.WHITE;
            
            // If in random order mode, also clear the numbers
            if (currentMode == Mode.RANDOM_ORDER || currentMode == Mode.RANDOM_ORDER_UNDO) {
                // Remove the number text if it exists (it should be the second child)
                if (node.pane.getChildren().size() > 1) {
                    node.pane.getChildren().remove(1);
                }
            }
        }
        
        // Reset game state
        currentNodeNumber = 1;
        usedColors = new ArrayList<>();
        colorPalette.resetSelectedColor();  // Reset the color palette selection
    }
    
    private void showGameSettingsPopup() {
        Stage popupStage = new Stage();
        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initStyle(StageStyle.UNDECORATED);
    
        BorderPane settingsPanel = new BorderPane();
        settingsPanel.setPadding(new Insets(15));
        settingsPanel.setPrefSize(350, 250);
    
        Label title = new Label("SETTINGS");
        title.setFont(Font.font(30));
        title.setTextFill(Color.BLACK);
    
        Button closeButton = new Button("X");
        closeButton.setFont(Font.font(20));
        closeButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: black;");
        closeButton.setOnAction(e -> popupStage.close());
    
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        topBar.setCenter(title);
        topBar.setRight(closeButton);
    
        settingsPanel.setTop(topBar);
    
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(10));
    
        Button restartButton = new Button("RESTART");
        Button quitButton = new Button("QUIT GAME");
        restartButton.getStyleClass().add("settings-button");
        quitButton.getStyleClass().add("settings-button");
    
        // Updated quit button action
        quitButton.setOnAction(e -> {
            System.out.println("Quit clicked"); // Debug print
            currentMode = Mode.NO_MODE_SELECTED; // Reset the mode
            popupStage.close(); // Close settings window
            primaryStage.setScene(gameModes()); // Return to game modes
        });
    
        // Updated restart button action
        restartButton.setOnAction(e -> {
            System.out.println("Restart clicked"); // Debug print
            restartGame();
            popupStage.close();
        });
    
        HBox musicToggle = createToggle("MUSIC");
        HBox soundToggle = createToggle("SOUND");
    
        Button rulesButton = new Button("RULES");
rulesButton.getStyleClass().add("settings-button");
rulesButton.setOnAction(e -> {
    popupStage.close();
    Stage rulesStage = new Stage();
    rulesStage.initOwner(primaryStage);
    rulesStage.initModality(Modality.APPLICATION_MODAL);
    rulesStage.setScene(createRulesScene());
    rulesStage.showAndWait();
});
contentBox.getChildren().addAll(restartButton, quitButton, rulesButton, musicToggle, soundToggle);
    
        ToggleButton modeToggle = new ToggleButton("Switch to Dark Mode");
        modeToggle.setOnAction(e -> {
            toggleDarkMode(popupStage.getScene());
            if (isDarkMode) modeToggle.setText("Switch to Light Mode");
            else modeToggle.setText("Switch to Dark Mode");
        });
        contentBox.getChildren().add(modeToggle);
    
        settingsPanel.setCenter(contentBox);
    
        Scene popupScene = createSceneWithStyles(settingsPanel);
        popupStage.setScene(popupScene);
    
        popupStage.show();
    }
    
    // 2. Modify your gameScene method by adding this line after creating the BorderPane:
    void addSettingsToGame(BorderPane gameWindow) {
        ImageView settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/resources/settings-icon.png")));
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(50);
        settingsIcon.setOnMouseClicked(event -> showInGameSettingsPopup());
    
        StackPane settingsPane = new StackPane(settingsIcon);
        settingsPane.setPrefSize(50, 50);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(settingsIcon, new Insets(10));
        
        gameWindow.setTop(settingsPane);
    }
    //end
    //start
    private Scene createRulesScene() {
        BorderPane root = new BorderPane();
        root.setId("rules-background");
    
        // Title
        Label rulesTitle = new Label("GAME RULES");
        rulesTitle.setId("rules-title");
        rulesTitle.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-padding: 20px;");
    
        // Rules content
        VBox rulesContent = new VBox(15);
        rulesContent.setStyle("-fx-padding: 30px; -fx-max-width: 800px; -fx-background-color: #07A0AB; -fx-background-radius: 20; -fx-alignment: center;");
        rulesContent.setPadding(new Insets(40));
        rulesContent.setAlignment(Pos.CENTER);
    
        // Objective
        Label objectiveTitle = new Label("Objective:");
        objectiveTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label objective = new Label("Color the graph using as few colors as possible, ensuring no neighboring nodes share the same color.");
        objective.setWrapText(true);
        objective.setStyle("-fx-font-size: 18px;");
    
        // Game modes
        Label modesTitle = new Label("Game Modes:");
        modesTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding-top: 20px;");
        
        VBox modes = new VBox(10);
        modes.getChildren().addAll(
            createRuleItem("To the Bitter End:", "Color the graph as fast as possible within the given limit (2 minutes)"),
            createRuleItem("Random Order:", "Color the nodes of the graph in their numbered order. Once you make a move, it is final so tread lightly."),
            createRuleItem("I Changed My Mind:", "Here you also have to color the nodes according to their number order but there are the options of 'undo' and 'redo' in case you make a mistake.")
        );
    
        // Controls
        Label controlsTitle = new Label("Controls:");
        controlsTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding-top: 20px;");
        VBox controls = new VBox(10);
        controls.getChildren().addAll(
            createRuleItem("", "Left-click a color, then right-click a node to color it"),
            createRuleItem("", "To drag nodes and reposition them, left-click, hold and move your desired node"),
            createRuleItem("Hints:", "If you're feeling stuck, simply select an uncolored node and click the hint button")
        );
    
        // Scoring
        Label scoringTitle = new Label("Scoring:");
        scoringTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding-top: 20px;");
        Label scoringText = new Label("You start off with 100%. Points are deducted for:\n• 5 points for every extra color\n• 5 points for every 20 seconds over the time limit");
        scoringText.setWrapText(true);
        scoringText.setStyle("-fx-font-size: 18px;");
    
        // Continue button
        Button continueButton = new Button("CONTINUE");
continueButton.getStyleClass().add("continue-button");
continueButton.setOnAction(e -> {
    Stage stage = (Stage) continueButton.getScene().getWindow();
    if (stage == primaryStage) {
        // If called from initial start
        primaryStage.setScene(gameModes());
    } else {
        // If called from settings
        stage.close();
        Scene currentGameScene = primaryStage.getScene();
        primaryStage.setScene(currentGameScene);
    }
});
        // Add all components
        rulesContent.getChildren().addAll(
            objectiveTitle, objective,
            modesTitle, modes,
            controlsTitle, controls,
            scoringTitle, scoringText
        );
    
        // Layout
        VBox topContent = new VBox(20);
        topContent.setAlignment(Pos.CENTER);
        topContent.getChildren().addAll(rulesTitle, rulesContent);
    
        root.setCenter(topContent);
        root.setBottom(continueButton);
        BorderPane.setAlignment(continueButton, Pos.BOTTOM_RIGHT);
        BorderPane.setMargin(continueButton, new Insets(20, 100, 20, 20));

    
        Scene scene = createSceneWithStyles(root, 1440, 850);
        return scene;
    }
    
    private HBox createRuleItem(String title, String content) {
        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);
    
        Text titleText = new Text(title + " ");
        titleText.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    
        Text contentText = new Text(content);
        contentText.setStyle("-fx-font-size: 18px;");
        contentText.setWrappingWidth(600);
    
        item.getChildren().addAll(titleText, contentText);
        return item;
    }
    //end
    private void compareAlgorithms() {
        // Test small graphs (backtracking and brute force are exponential)
        int[][] testCases = {
            {8, 13},
            {7, 11},    
            {6, 10},   
            {10, 12},
            {15, 22} 
        };
        
        for (int[] test : testCases) {
            System.out.println("\nTesting graph with " + test[0] + " vertices and " + test[1] + " edges");
            Graph g = new Graph(test[0], test[1]);
            g.generateRandomConnectedGraph();
            testIntervalColoring(g);
            g.testBacktrackingVsBruteforce();
        }
    }

    private void testIntervalColoring(Graph graph) {
        IntervalGraphColoring intervalColoring = new IntervalGraphColoring();
        intervalColoring.testAlgorithm(graph);
    }
    
    public static void main(String[] args) {      
        launch(args);
    }

    class Node {
        int id;
        double x, y;
        double dx, dy;
        List<Node> adjacents;
        Pane pane;
        Color color;
        int numberInOrder;

        public Node(int id) {
            this.id = id;
            adjacents = new ArrayList<>();
            this.color = Color.WHITE;
        }
    }

    class Edge {
        Node source;
        Node target;
        Line line;

        public Edge(Node source, Node target) {
            // Ensure consistent ordering of nodes for comparison
            if (source.id < target.id) {
                this.source = source;
                this.target = target;
            } else {
                this.source = target;
                this.target = source;
            }
        }
    }

    private class Delta {
        double x, y;
    }
}
