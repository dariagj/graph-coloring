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

import java.io.File;
import java.util.*;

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
    private final static int CIRCLE_RADIUS = 17;
    private final static int MIN_DISTANCE = CIRCLE_RADIUS * 3;
    private final static double GRAPH_PANE_WIDTH = 800;
    private final static double GRAPH_PANE_HEIGHT = 700;
    private final static boolean DEBUG = false;

    private Stage primaryStage; 

    private static final String GRAPH_FOLDER_PATH = "graphs"; // "src/graphs if u are not in src folder"
    private Scene mainScene;
    private boolean isDarkMode = false; // Track dark mode state
    private GameTimer gameTimer;
    private ScoreManager scoreManager;
    private Node selectedNode; // currently selected graph node

    private ColorPalette colorPalette;
    private boolean showWarnings = true; // Set to false if you don't want warning messages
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
    final String lightMode = getClass().getResource("./../bin/styles/light-mode.css").toExternalForm();
    final String darkMode = getClass().getResource("./../bin/styles/dark-mode.css").toExternalForm();
    final String generalStyles = getClass().getResource("./../bin/styles/styles.css").toExternalForm();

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
        String musicFile = "/sounds/background.music.mp3"; // Simplified path since it's in the bin
        Media media = new Media(getClass().getResource(musicFile).toExternalForm());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); 
    }

    private Scene createSceneWithStyles(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(generalStyles);
        applyCurrentMode(scene);
        addGlobalButtonSound(scene);
        return scene;
    }

    private Scene createKingdomsScene() {
        // Root layout
        StackPane root = new StackPane();
    
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("images-background");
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
            playButton.setStyle("-fx-background-color: rgba(39, 174, 96, 0.6); cursor:pointer;");
        });
        playButton.setOnMouseExited(e -> {
            playButton.setStyle("-fx-background-color: rgba(46, 204, 113, 0.6); cursor:normal;");
        });

        playButton.setOnAction(event -> {
            event.consume();
            // System.out.println("Play button clicked!");
            // Change to the scene for the menus
            primaryStage.setScene(createRulesScene());
        });
        
        // Center layout for title and button
        VBox centerLayout = new VBox(30, titleContainer, playButton); 
        centerLayout.setAlignment(Pos.CENTER);
        
        BorderPane BPRoot = new BorderPane();
        BorderPane.setAlignment(centerLayout, Pos.CENTER);
        BPRoot.setCenter(centerLayout);

        // Add components to root
        root.getChildren().addAll(backgroundPane, BPRoot);

        menuScene = createSceneWithStyles(root, 1440, 850);
        BPRoot.setTop(createTopHBox(menuScene));
        return menuScene;
    }
    
    private Scene createRulesScene() {
        BorderPane BPRoot = new BorderPane();
        BPRoot.setId("rules-background");
    
        // Title
        Label rulesTitle = new Label("GAME RULES");
        rulesTitle.setId("rules-title");
        rulesTitle.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-padding: 20px;");
    
        // Rules content
        VBox rulesContent = new VBox(15);
        // rulesContent.setStyle("-fx-padding: 30px; -fx-max-width: 800px; -fx-background-radius: 20; -fx-alignment: center;");
        rulesContent.setPadding(new Insets(20));
        rulesContent.setAlignment(Pos.CENTER);
    
        // Objective
        Label objectiveTitle = new Label("Objective:");
        objectiveTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Text objective = new Text("Color the graph using as few colors as possible, ensuring no neighboring nodes share the same color.");
        objective.setWrappingWidth(600);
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
        Text scoringText = new Text("You start off with 100%. Points are deducted for:\n " + 
                                        "• 5 points for every extra color\n" + 
                                        "• 5 points for every 20 seconds over the time limit.");
        scoringText.setWrappingWidth(600);
        scoringText.setStyle("-fx-font-size: 18px;");
    
        // Add all components
        rulesContent.getChildren().addAll(
            objectiveTitle, objective,
            modesTitle, modes,
            controlsTitle, controls,
            scoringTitle, scoringText
        );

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
                applyCurrentMode(currentGameScene);
                primaryStage.setScene(currentGameScene);
            }
        });
        
        // Layout
        VBox topContent = new VBox(20);
        topContent.setAlignment(Pos.CENTER);
        topContent.getChildren().addAll(rulesTitle, rulesContent);
    
        BPRoot.setCenter(topContent);

        BorderPane fullScreen = new BorderPane();
        fullScreen.setBottom(continueButton);
        BorderPane.setAlignment(continueButton, Pos.BOTTOM_RIGHT);
        BorderPane.setMargin(continueButton, new Insets(20, 100, 20, 20));
        fullScreen.setCenter(BPRoot);

        // Creates scene and applies styles
        menuScene = createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
        fullScreen.setTop(createTopHBox(menuScene));

        return menuScene;
    }
    
    private Scene gameModes() {    // Scene for selecting game modes
        StackPane root = new StackPane();
        
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("images-background");
        URL imagePath = getClass().getResource("/images/Background_four_castles.png");
        if (imagePath == null) {
            System.out.println("Image file not found! Ensure it's in src/images and correctly built to the output directory.");
            return new Scene(new Label("Background image not found"), 1440, 850);
        }
     
        backgroundPane.setStyle("-fx-background-image: url('" +
                imagePath.toExternalForm() + "'); "
            );
         
        // Title
        Label pickGameModeLabel = new Label("PICK GAME MODE");
        pickGameModeLabel.getStyleClass().add("pick-game-mode-label");

        // Center the title within the layout
        VBox titleBox = new VBox(pickGameModeLabel);
        titleBox.setAlignment(Pos.CENTER);
        
        // Buttons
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
    
        // Combine all elements (title, buttons)-int the center
        BorderPane BPRoot = new BorderPane();
        VBox centerLayout = new VBox(30, titleBox, modesPane);     
        BorderPane.setAlignment(centerLayout, Pos.TOP_RIGHT);
        BPRoot.setCenter(centerLayout);

        // Add elements to the root stack pane
        root.getChildren().addAll(backgroundPane, BPRoot);
    
        // Configure the scene with styles and interactivity
        menuScene = createSceneWithStyles(root, 1440, 850);
        BPRoot.setTop(createTopHBox(menuScene));

        return menuScene;
    }

    private Scene showSelectGraph() {
        // Create main scene components
        Button chooseGraphButton = new Button("Select Graph From File");
        chooseGraphButton.getStyleClass().add("menu-button");
        chooseGraphButton.setId("select-graph-button");
    
        Button randomGraphButton = new Button("Generate a Random Graph");
        randomGraphButton.getStyleClass().add("menu-button");
        randomGraphButton.setId("generate-graph-button");
        
        // Button actions
        chooseGraphButton.setOnAction(e -> {
            Scene fileSelectionScene = fileSelectionScene();
            primaryStage.setScene(fileSelectionScene);
        });
    
        randomGraphButton.setOnAction(e -> {
            Scene randomGraphScene = setupRandomSelectMenu();
            primaryStage.setScene(randomGraphScene);
        });
    
        // Set background image
        ImageView backgroundImage = new ImageView(new Image(getClass().getResourceAsStream("/images/Background_two_castles.png")));
        backgroundImage.setFitWidth(1440); // Make the image fit the scene dimensions
        backgroundImage.setFitHeight(850);
        backgroundImage.setPreserveRatio(false);
    
        // Layout for buttons
        HBox buttonContainer = new HBox(150, chooseGraphButton, randomGraphButton);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPadding(new Insets(20));
        buttonContainer.setId("button-container");
    
        // Combine everything into the layout
        VBox contentLayout = new VBox(40, buttonContainer, backButton(gameModes())); // Back button returns to modes scene
        contentLayout.setAlignment(Pos.BOTTOM_LEFT);
        VBox.setMargin(backButton(gameModes()), new Insets(20));
    
        BorderPane BPRoot = new BorderPane(); 
        BorderPane.setAlignment(contentLayout, Pos.TOP_RIGHT);
        BPRoot.setCenter(contentLayout);

        // Root layout
        StackPane root = new StackPane();
        root.getChildren().addAll(backgroundImage, BPRoot);
    
        // Initialize scene
        mainScene = createSceneWithStyles(root, 1440, 850);
        addGlobalButtonSound(mainScene);
        BPRoot.setTop(createTopHBox(mainScene));
    
        return mainScene;
    }
    
    private Scene fileSelectionScene() {
        Button headerButton = new Button("Select a Graph From File");
        headerButton.setId("header-title");

        Button generateGraphButton = new Button("Generate a Random Graph");
        generateGraphButton.setId("header-button");

        generateGraphButton.setOnAction(e -> {
            
            primaryStage.setScene(setupRandomSelectMenu());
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
        List<String> graphFiles = getGraphFileNames(GRAPH_FOLDER_PATH);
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
        fullScreen.setBottom(backButton(showSelectGraph())); // Back button at the bottom
        BorderPane.setAlignment(backButton(showSelectGraph()), Pos.BOTTOM_LEFT);

        // Creates scene and applies styles
        menuScene = createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
        fullScreen.setTop(createTopHBox(menuScene));
        
        return menuScene;
    } 
    
    private Scene setupRandomSelectMenu() {
        // Top Buttons
        Button selectFileButton = new Button("Select a Graph from File");
        selectFileButton.setId("header-button");
    
        selectFileButton.setOnAction(e -> {
            
            primaryStage.setScene(fileSelectionScene());
        });
    
        Button randomGraphButton = new Button("Generate a Random Graph");
        randomGraphButton.setId("header-title");
        
        // Header layout for top 2 buttons
        HBox header = new HBox(selectFileButton, randomGraphButton);
        header.setSpacing(20);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 20, 10, 20));
        header.setId("header");
    
        // Input Section layout
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.setAlignment(Pos.CENTER);
    
        Label verticesLabel = new Label("Number of Vertices:");
        TextField verticesField = new TextField();
        verticesField.setId("text-input");
    
        Label edgesLabel = new Label("Number of Edges:");
        TextField edgesField = new TextField();
        edgesField.setId("text-input");
    
        // Add labels and input fields to grid
        inputGrid.add(verticesLabel, 0, 0);
        inputGrid.add(verticesField, 1, 0);
        inputGrid.add(edgesLabel, 0, 1);
        inputGrid.add(edgesField, 1, 1);
    
        // Generate Button
        Button generateButton = new Button("Generate Graph");
        generateButton.setId("generate-button");
        generateButton.setOnAction(e -> {
            
            try {
                int vertices = Integer.parseInt(verticesField.getText());
                int edges = Integer.parseInt(edgesField.getText());
    
                // Validate edges based on the num. of vertices
                if (edges < vertices - 1 || edges > vertices * (vertices - 1) / 2) {
                    showAlert("Invalid number of edges", "Must be between " +
                            (vertices - 1) + " and " + (vertices * (vertices - 1) / 2) + ".");
                    return;
                }
                // Generate and display the graph
                Graph graph = new Graph(vertices, edges);
                graph.generateRandomConnectedGraph();
                Scene game = gameScene(graph);
                primaryStage.setScene(game);
            } catch (NumberFormatException ex) {
                showAlert("Input Error", "Please enter valid numbers for vertices and edges."); // Show error if invalid input
            }
        });
        
        // Add Teal Rectangle to the Center
        VBox background = new VBox(header, inputGrid);
        background.setId("background");
        background.setLayoutX(90);
        background.setLayoutY(135);
    
        // Main layout combining toggle, input section and generate button
        VBox mainLayout = new VBox(20, background, generateButton);
        mainLayout.setAlignment(Pos.CENTER);
    
        // Border pane structures entire scene
        BorderPane fullScreen = new BorderPane();
        fullScreen.setCenter(mainLayout); // Place main layout to center
        fullScreen.setBottom(backButton(showSelectGraph())); // Back button at the bottom
        BorderPane.setAlignment(backButton(showSelectGraph()), Pos.BOTTOM_LEFT);

        // Creates scene and applies styles
        menuScene = createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
        fullScreen.setTop(createTopHBox(menuScene));
        
        return menuScene;
    } 

    private Scene gameScene(Graph graph) {
        currentGraph = graph;
        
        BorderPane gameWindow = new BorderPane();

        colorPalette = new ColorPalette(); // Initialize color palette for game
        gameWindow.setLeft(colorPalette);

        // Show game timer
        Pane timerPane = new Pane();
        timerPane.setLayoutX(400);
        timerPane.setLayoutY(20);
        timerPane.setPrefSize(180, 60);
        // timerPane.setStyle("-fx-background-color: #7A42F4; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 20; -fx-pref-width: 180; -fx-pref-height: 60; -fx-text-fill: #FFFFFF; -fx-font-family: \"Luckiest Guy\"; -fx-font-size: 24; -fx-alignment: center; ");
        timerPane.getStyleClass().add("timer-pane");

        scoreManager = new ScoreManager();
        Pane scoreBox = new Pane(scoreManager.getLabel()); 
        scoreBox.setPrefSize(180, 60);
        scoreBox.setLayoutX(700);
        scoreBox.setLayoutY(20);
        scoreBox.getStyleClass().add("score-pane");

        // Label scorePaneLabel = new Label("Score: " + scoreManager.getFinalScore());
        // scoreBox.setStyle("-fx-background-color: #78DFFF; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10; -fx-pref-width: 180; -fx-pref-height: 60; -fx-text-fill: #FFFFFF; -fx-font-family: \"Luckiest Guy\"; -fx-font-size: 24; -fx-alignment: center;");
        // scorePaneLabel.getStyleClass().add("score-pane");

        // scoreBox.getChildren().add(scorePaneLabel);

        gameTimer = new GameTimer(timerPane, scoreManager);
        gameTimer.start();
        
        gameWindow.getChildren().add(scoreBox);
        BorderPane.setAlignment(scoreBox, Pos.TOP_CENTER);
        gameWindow.getChildren().add(timerPane);
        BorderPane.setAlignment(timerPane, Pos.TOP_LEFT);
    
        // Create pane to render graph
        Pane graphPane = createGraphPane(graph, orderMatters(), GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);

        // Save initial position of nodes for re-setting later
        initialNodePositions = new HashMap<Integer, NodePos>();
        for(Node node : nodeMap.values()) {
            NodePos pos = new NodePos();
            pos.x = node.x; 
            pos.y = node.y;
            initialNodePositions.put(node.id, pos);
        }

        centerPane = new StackPane();
        centerPane.getStyleClass().add("game-center-pane");
        centerPane.getChildren().add(graphPane); // Add graph pane to the center

        gameWindow.setCenter(centerPane);

        // Bottom button section (Hint and optional Undo/Redo)
        HBox bottomButtons = new HBox(10); // Container for bottom buttons
        bottomButtons.setAlignment(Pos.CENTER_RIGHT); // Align
        bottomButtons.setPadding(new Insets(10));

        // check if current scene requires computer order
        if(currentMode == Mode.RANDOM_ORDER_UNDO) {
            Button undoButton = new Button("UNDO");
            undoButton.getStyleClass().addAll("game-scene-button", "undo-button");
            undoButton.setOnAction(e -> {
                undoMove();
            });
            Button redoButton = new Button("REDO");
            redoButton.getStyleClass().addAll("game-scene-button", "redo-button");
            redoButton.setOnAction(e -> {
                redoMove();
            });
            Button finishButton = new Button("FINISH");
            finishButton.getStyleClass().addAll("game-scene-button", "finish-button");
            finishButton.setOnAction(e -> {
                if(currentGraph.currentNodeNumber != currentGraph.getVertexCount() + 1) 
                    showWarning("To finish the game, first color every node");
                    // finishGame();
                else {
                    finishGame();
                }
            });
            bottomButtons.getChildren().addAll(undoButton, redoButton, finishButton);
        } else {
            nodeNumberListener.addListener((obs, oldVal, newVal) -> {
                if (newVal.intValue() == currentGraph.getVertexCount() + 1) {
                    finishGame();
                }
            });
        }

        // Add the Hint button
        Button hintButton = new Button("HINT");
        hintButton.getStyleClass().addAll("game-scene-button", "hint-button");
        bottomButtons.getChildren().add(hintButton);

        hintButton.setOnAction(e -> {
            showHint(giveHint());
        });

        // Reset positions button
        Button resetPositionButton = new Button("RESET");
        resetPositionButton.setOnAction(e -> {
            resetGraphPosition(GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);
        });
        resetPositionButton.getStyleClass().addAll("game-scene-button", "reset-position-button");
        bottomButtons.getChildren().add(resetPositionButton);

        gameWindow.setBottom(bottomButtons);

        calculateChromaticNumber();
        // int chromaticNumber = currentGraph.backtrackingExact()
        // Create scene with styling
        gameScene = createSceneWithStyles(gameWindow, 1440, 850);
        gameWindow.setTop(createTopHBox(gameScene));

        return gameScene;
    }
    
    private void finishGame() {
        int numColorsUsed = usedColors.size();
        System.out.println("Used " + numColorsUsed + " colors, needed to use " + currentGraph.getChromaticNumber() + " colors");
        scoreManager.applyExtraColorPenalty(usedColors.size() - currentGraph.getChromaticNumber());
        scoreManager.updateLabel();
        gameTimer.stop();
        showFinishPopup(scoreManager.getFinalScore());
    }

    // rules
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

    // backButton method
    private Button backButton(Scene scene){
        Button backButton = new Button("Back");
        backButton.setId("back-button");

        backButton.setOnAction(e -> {
            
            currentMode = Mode.NO_MODE_SELECTED; // Reset game mode
            primaryStage.setScene(scene); // Switch to previous scene
        });

        return backButton;
    }

    // topHBox (mode change and setting panel)
    private HBox createTopHBox(Scene targetScene) {
        HBox topHBox;
        if (targetScene == gameScene) topHBox = new HBox(5, switchToggle(), addSettingsToGame());
        else topHBox = new HBox(5, switchToggle(), addSettingsButton());
        topHBox.setAlignment(Pos.CENTER_RIGHT);
        topHBox.setPadding(new Insets(5, 10, 5, 5));
    
        // Add functionality for dark mode toggle
        switchContainer.setOnMouseClicked(e -> {toggleDarkMode(targetScene);playClickSound();});
    
        return topHBox;
    }

    // start Dark Mode methods
    // Toggle between dark and light modes
    private void toggleDarkMode(Scene scene) {
        isDarkMode = !isDarkMode; // Switch modes
        applyCurrentMode(scene); // Apply style sheet of selected mode
    }

    // Method to apply selected stylesheet to scene
    private void applyCurrentMode(Scene scene) {   
        if (isDarkMode) {
            if (!scene.getStylesheets().isEmpty()) scene.getStylesheets().remove(lightMode);
            scene.getStylesheets().add(darkMode);
        } else {
            scene.getStylesheets().remove(darkMode);
            scene.getStylesheets().add(lightMode);
        }
    }

    // Create the toggle switch
    private HBox switchToggle() {
        // Toggle switch for light/dark mode
        Label sunIcon = new Label("☀️");
        sunIcon.setStyle("-fx-font-size: 20;");
        Label moonIcon = new Label("🌙");
        moonIcon.setStyle("-fx-font-size: 20;");

        Region toggleSwitch = new Region(); // Switch background
        toggleSwitch.setId("toggle-switch");
        
        handle = new Region();
        handle.setId("handle");

        switchContainer = new StackPane(toggleSwitch, handle);
        switchContainer.setId("switch-container");
        
        HBox toggleContainer = new HBox(10, moonIcon, switchContainer, sunIcon); // Arrangement of icons and switch 
        toggleContainer.setId("toggle-container");
        //toggleContainer.setPadding(new Insets(5));

        return toggleContainer;
    }
    // end Dark Mode methods

    // start settings panel methods
    private void playClickSound() { // Sound effect when clicking button
        if (isSoundOn) { // Play only if enabled
            try {
                String clickSoundPath = getClass().getResource("/sounds/clicking-sound.wav").toExternalForm();
                Media clickSound = new Media(clickSoundPath);
                MediaPlayer clickPlayer = new MediaPlayer(clickSound); // Create media player for sound
                clickPlayer.setOnEndOfMedia(clickPlayer::dispose); // Get rid of media player after playing
                clickPlayer.play();
                System.out.println("playClickSound called, isSoundOn = " + isSoundOn); //Trying to see when it is not being called but can't find it even when you can't hear it
            } catch (Exception e) {
                System.err.println("Error playing click sound: " + e.getMessage());
            }
        } 
    }

    // Add global sound effect for all buttons clicks in a scene
    private void addGlobalButtonSound(Scene scene) {
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            Object target = event.getTarget();

            // Traverse up to find the button if the target is inside a button
            while (target instanceof javafx.scene.Node && !(target instanceof Button)) {
                target = ((javafx.scene.Node) target).getParent();
            }
            
            if (target instanceof Button ) { // Check if clicked target is a button
                playClickSound(); // Play the click sound
            }
        });
    }
  
    private HBox createToggle(String labelText) {
        Label toggleText = new Label(labelText);
        toggleText.getStyleClass().add("toggle-button-label");
        
        ToggleButton toggleButton = new ToggleButton("OFF");
        // System.out.println("creating toggle");
        toggleButton.getStyleClass().add("toggle-button");
    
        // Check if the toggle is for music control
        if (labelText.equalsIgnoreCase("MUSIC")) { // Music toggle functionality
            toggleButton.setOnAction(e -> {
                playClickSound();
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    if (mediaPlayer != null) {
                        mediaPlayer.play(); // Start music
                        isMusicPlaying = true;
                    }
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    if (mediaPlayer != null) {
                        mediaPlayer.pause(); // Pause music
                        isMusicPlaying = false;
                    }
                }
            });
        }else if (labelText.equalsIgnoreCase("SOUND")) { // Sound toggle functionality
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    isSoundOn = true; // Enable sound
                    playClickSound();
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    playClickSound();
                    isSoundOn = false; // Disable sound
                }
            });
        }
        // Layout for toggle components
        HBox toggleBox = new HBox(10, toggleText, toggleButton);
        toggleBox.setAlignment(Pos.CENTER);
        return toggleBox;
    }

    // Add settings button to scenes
    private StackPane addSettingsButton() {
        ImageView settingsIcon;
        if (isDarkMode) {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-dark-mode.png")));
        } else {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-light-mode.png")));
        }
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(40);
        
        StackPane settingsPane = new StackPane();
        
        settingsPane.setOnMouseClicked(event -> {playClickSound(); showInGameSettingsPopup();}); // Open settings on click
        settingsPane.getStyleClass().add("settings-pane"); 
        settingsPane.setPrefSize(50, 40);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT); // Align icon to top right
        StackPane.setMargin(settingsIcon, new Insets(10));
        settingsPane.getChildren().add(settingsIcon); // Add settings icon to the pane
        return settingsPane;
    }

    // Add settings button to the game scene
    private StackPane addSettingsToGame() {
        ImageView settingsIcon;
        if (isDarkMode) { // Load appropriate settings icon base on mode (D/L)
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-dark-mode.png")));
        } else {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-light-mode.png")));
        }
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(40);
    
        StackPane settingsPane = new StackPane(settingsIcon);
        settingsPane.setPrefSize(50, 40);

        // Open settings popup and stop timer when pane is open
        settingsPane.setOnMouseClicked(e -> {
            
            showInGameSettingsPopup();
            if(gameTimer != null) gameTimer.stop();
        });
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT); // Align setting icon to the top right of the game
        StackPane.setMargin(settingsIcon, new Insets(10));
        // gameWindow.setTop(settingsPane);

        return settingsPane;
    }

    // Config settings UI components and layout
    private void setupSettings() {
        // Settings Panel
        BorderPane settingsPanel = new BorderPane();
        settingsPanel.setPadding(new Insets(15));
        settingsPanel.setPrefSize(350, 250);
        
        // Title at the top of the panel
        Label title = new Label("SETTINGS");
        title.getStyleClass().add("settings-title");
    
        // Close Button ("X" in the top-right corner)
        Button closeButton = new Button("X");
        closeButton.getStyleClass().add("settings-close-button");
        closeButton.setOnAction(e -> {
            
            popupStage.close(); // Close pupup when X is clicked
            if(gameTimer != null) gameTimer.start(); // Resume game timer
        });

    
        // Top layout: BorderPane to center the title
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        topBar.setCenter(title);
        topBar.setRight(closeButton);
    
        // Add the top bar to the settings panel
        settingsPanel.setTop(topBar);
        settingsPanel.getStyleClass().add("settings-popup");
    
        // Create UI components
        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(10));
    
        Button restartButton = new Button("RESTART");
        Button quitButton = new Button("QUIT GAME");
        HBox musicToggle = createToggle("MUSIC");
        HBox soundToggle = createToggle("SOUND");

        Button rulesButton = new Button("RULES");
        rulesButton.getStyleClass().add("settings-button");
        rulesButton.setOnAction(e -> {
            
            popupStage.close(); // CLose settings popup
            Stage rulesStage = new Stage(); // Create new stage for rules
            rulesStage.initOwner(primaryStage); // Set primary stage as the owner
            rulesStage.initModality(Modality.APPLICATION_MODAL); // Make rules window modal
            rulesStage.setScene(createRulesScene()); 
            rulesStage.showAndWait(); // SHow rules window until closed
        });
    
        // ToggleButton modeToggle = new ToggleButton("Switch to Dark Mode");
        // modeToggle.setOnAction(e -> {
        //     toggleDarkMode(popupStage.getScene());
        //     if (isDarkMode) modeToggle.setText("Switch to Light Mode");
        //     else modeToggle.setText("Switch to Dark Mode");
        // });
        // contentBox.getChildren().add(modeToggle);
    
        // Apply CSS classes for buttons
        restartButton.getStyleClass().add("restart-quit-button");
        quitButton.getStyleClass().add("restart-quit-button");
        rulesButton.getStyleClass().add("restart-quit-button");

        // Button actions
        quitButton.setOnAction(e -> {
            
            System.out.println("Quit clicked"); // Log action
            currentMode = Mode.NO_MODE_SELECTED; // Reset game mode
            popupStage.close();
            primaryStage.setScene(gameModes()); // Resturn to game modes scene
        });
    
        restartButton.setOnAction(e -> {
            
            System.out.println("Restart clicked"); // Log action
            restartGame(); // Restart the game 
            popupStage.close();
        });
    
        // Add components to the content box
        contentBox.getChildren().addAll(restartButton, quitButton, rulesButton, musicToggle, soundToggle);
    
        // Add the content box to the settings panel
        settingsPanel.setCenter(contentBox);
    
        // Apply current mode (light/dark)
        popupScene = new Scene(settingsPanel);
        popupScene.getStylesheets().add(generalStyles);
        applyCurrentMode(popupScene); // Apply current mode to the scene
        addGlobalButtonSound(popupScene); // Add click sound for buttons
    
    }
    // Show the in game settins popup
    private void showInGameSettingsPopup() {
        popupStage = new Stage();
        popupStage.initOwner(primaryStage); // Set the primary stage as the owner
        popupStage.initModality(Modality.APPLICATION_MODAL); // Make the popup modal
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        
        popupStage.setScene(popupScene);
    
        popupStage.show();
    } 
    // end settings panel methods

    // start finish game popup
    private void showFinishPopup(int score) {
        Stage popupStage = new Stage();
        popupStage.initOwner(primaryStage); // Set the primary stage as the owner
        popupStage.initModality(Modality.APPLICATION_MODAL); // Make the popup modal
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        // Finish Panel
        BorderPane finishPanel = new BorderPane();
        //finishPanel.setPadding(new Insets(15));
        finishPanel.setPrefSize(350, 250);
        finishPanel.getStyleClass().add("finish-panel");
    
        // Title and Score at the top of the panel
        Label title = new Label("GAME FINISHED!");
        title.getStyleClass().add("finish-title");
    
        // Show stats (time penalty, colors used, colors needed)
        Label usedColorsLabel = new Label("Used colors: " + usedColors.size());
        usedColorsLabel.getStyleClass().addAll("finish-label", "small-label");
        Label neededColorsLabel = new Label("Needed colors: " + currentGraph.getChromaticNumber());
        neededColorsLabel.getStyleClass().addAll("finish-label", "small-label");
        Label finishTimeLabel = new Label(gameTimer.getTimeText());
        finishTimeLabel.getStyleClass().addAll("finish-label", "small-label");
        Label timePenaltiesLabel = new Label("Time penalties: " + scoreManager.getTimePenaltyCount());
        timePenaltiesLabel.getStyleClass().addAll("finish-label", "small-label");

        Label scoreLabel = new Label("Score: " + score);
        scoreLabel.getStyleClass().add("finish-label");
    
        VBox topSection = new VBox(10, title, usedColorsLabel, neededColorsLabel, finishTimeLabel, timePenaltiesLabel, scoreLabel);
        topSection.setAlignment(Pos.CENTER);
        finishPanel.setTop(topSection);
    
        // Create UI components
        HBox buttonBox = new HBox(6);
        buttonBox.setAlignment(Pos.CENTER);
    
        Button restartButton = new Button("RESTART");
        Button newGameButton = new Button("NEW GAME");
    
        // Apply CSS classes for buttons
        restartButton.getStyleClass().add("restart-quit-button");
        newGameButton.getStyleClass().add("restart-quit-button");
    
        // Button actions
        restartButton.setOnAction(e -> {
            
            System.out.println("Restart clicked");
            restartGame(); // Restart the same game
            popupStage.close();
        });
    
        newGameButton.setOnAction(e -> {
            
            System.out.println("New Game clicked");
            currentMode = Mode.NO_MODE_SELECTED;
            popupStage.close();
            primaryStage.setScene(gameModes()); // Go to game modes page
        });
    
        buttonBox.getChildren().addAll(restartButton, newGameButton);
        finishPanel.setBottom(buttonBox);
        BorderPane.setMargin(buttonBox, new Insets(10, 0, 0, 0));
    
        // Apply current mode (light/dark)
        Scene popupScene = new Scene(finishPanel);
        popupScene.getStylesheets().add(generalStyles); // Add general styles to the scene
        applyCurrentMode(popupScene); // Current mode (D/L)
        addGlobalButtonSound(popupScene);
    
        popupStage.setScene(popupScene);
        popupStage.show();
    }
    // end finish game popup

    // start getting files and names methods 
    public Graph getGraphFromFile(String file) {
        ReadGraph graphReader = new ReadGraph();
        return graphReader.getGraph(file); // Read and return graph from file
    }

    // Get the name of graph files from a specific folder
    private List<String> getGraphFileNames(String folderPath) {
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
    // end getting files and names methods 

    // start game modes methods
    // Check if the current mode requires ordering of actions
    private boolean orderMatters() {
        return currentMode == Mode.RANDOM_ORDER || currentMode == Mode.RANDOM_ORDER_UNDO;
    }

    // Undo the last coloring action in the game
    private void undoMove() {
        if(currentGraph.currentNodeNumber == 1) { // If no actions were taken yet show message
            showWarning("First color something");
            return;
        }
        // Iterate over all nodes to find the last colored node
        for(Node node : nodeMap.values()) {
            if(node.numberInOrder == currentGraph.currentNodeNumber - 1) { //last colored node
                Node nodeCopy = new Node(node.id); // Create a copy of the node
                nodeCopy.pane = node.pane;
                nodeCopy.color = node.color; //we only care about ID, pane and color
                decrementOrRemove(usedColors, nodeCopy.color); // Update color usage count
                undoneNodes.add(nodeCopy);
                Circle circle = (Circle) node.pane.getChildren().get(0);
                circle.setFill(Color.WHITE); // Reset the visual color to white
                node.color = Color.WHITE;
                //number of that color = number of that color - 1
                //if 0 then remove
            }
        }
        currentGraph.currentNodeNumber--; // Decrement the current node count
        if(DEBUG) {
            System.out.println("Colors after undo:");
            for(Color color : usedColors.keySet()) 
                System.out.println(color + ": " + usedColors.get(color));
        }
    }
    
    // Redo the last undone coloring action
    private void redoMove() {
        if(undoneNodes.isEmpty()) { // If no moves are available to redo, show message
            showWarning("Redo is empty");
            return;
        }
        Node lastNode = undoneNodes.remove(undoneNodes.size() - 1); // Retrieve the last undone node
        Circle circle = (Circle) lastNode.pane.getChildren().get(0);
        circle.setFill(lastNode.color); // Restore the visual color

        currentGraph.currentNodeNumber++;
        //add color to colors map, if doesnt exist, create one
        usedColors.put(lastNode.color, usedColors.getOrDefault(lastNode.color, 0) + 1);

        //change back the color of the specific node
        for(Node node : nodeMap.values())
            if(node.id == lastNode.id) 
                node.color = lastNode.color;

            if(DEBUG) {
                System.out.println("Colors after undo:");
                for(Color color : usedColors.keySet()) 
                    System.out.println(color + ": " + usedColors.get(color));
            }
        
    }
    // end game modes methods

    // start coloring hint and error methods
    private void showAlert(String title, String content) { // Display an alert for errors or validation messages
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content); // Set content of alert
        alert.showAndWait(); // Show the alert and wait for user response
    }
    
    private Color[] getAdjacentColors(Node node) {
        ArrayList<Color> colors = new ArrayList<>(); // List to store adjacent node colors
 
        for(Node neighbourNode : node.adjacents)
            colors.add(neighbourNode.color);
                
        return colors.toArray(new Color[0]); // Return the colors as an arra
    }

    // Show a temporary warning message on the center pane
    private void showWarning(String message) {
        Label warning = new Label(message);
        warning.getStyleClass().add("warning-label");
       
        centerPane.getChildren().add(warning);

        // Remove the warning after 3 seconds
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> centerPane.getChildren().remove(warning));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private static String getColorName(Color color) {
        // Use reflection to find the field name corresponding to the color
        Field[] fields = Color.class.getDeclaredFields();
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType().equals(Color.class)) {
                try {
                    if (color.equals(field.get(null))) { // Compare the color with the field value
                        return field.getName(); // Return the name of the matching color
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }
        return "Unknown Color"; // Return a default name if no match is found
    }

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

    // Display a hint message temporarily on the screen
    private void showHint(String message) {
        Label hint = new Label(message);
        hint.setStyle("-fx-background-color: #ffebee; -fx-padding: 5px; -fx-border-color: #a10d74; -fx-font-size: 24");
        hint.setLayoutX(225);
        hint.setLayoutY(350);

        centerPane.getChildren().add(hint);

        // Remove the hint after a delay
        new Thread(() -> {
            try {
                Thread.sleep(1200);
                Platform.runLater(() -> centerPane.getChildren().remove(hint));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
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

    // start graph displaying, moving, and restarting methods
    public Pane createGraphPane(Graph graph, boolean enableComputerOrdering, double width, double height) {
        Pane graphPane = new Pane();

        usedColors = new HashMap<Color, Integer>();
        nodeMap = new HashMap<>();
        edges = new ArrayList<>();
        undoneNodes = new ArrayList<>();

        // Added a Set to check for duplicate edges
        Set<Edge> edgeSet = new HashSet<>();

        // Create nodes nd edges based on graph's structure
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

        // Find and layout connected components
        List<Set<Node>> components = detectComponents();
        layoutComponents(components, width, height);

        //if necessary, assign random numbering to nodes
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
            if(enableComputerOrdering) { // Check if random numbering is enabled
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

        // Draw edges between nodes
        for (Edge edge : edges) {
            if(edge.line != null) {
                graphPane.getChildren().remove(edge.line); //Remove old edges if they exist
            }
            Line line = connectNode(edge.source.pane, edge.target.pane); // Create line
            graphPane.getChildren().add(line); // Add line to graph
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

        // Check unvidited noded to find connected ones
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

            // Add unvisited neighbors to queue
            for (Node neighbor : current.adjacents) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
    }

    // Layout conected components
    private void layoutComponents(List<Set<Node>> components, double width, double height) {
        if (components.size() == 1) {
            Set<Node> connectedComponent = components.get(0);
            double centerX = width / 2;
            double centerY = height / 2;
            double radius = Math.min(width, height) / 3;
    
            int bestCrossings = Integer.MAX_VALUE;
            Map<Integer, NodePos> bestPositions = null;
            int runs = 3; // Number of runs, adjust as needed
    
            for (int i = 0; i < runs; i++) {
                applyForceDirectedLayout(connectedComponent, centerX, centerY, radius);
    
                // Optionally apply crossing minimization
                if (connectedComponent.size() <= 20) {
                    minimizeCrossings(connectedComponent);
                }
    
                int crossings = calculateEdgeCrossings(connectedComponent);
                if (crossings < bestCrossings) {
                    bestCrossings = crossings;
                    bestPositions = saveNodePositions(connectedComponent);
                }
            }
    
            // Restore the best positions
            if (bestPositions != null) {
                restoreNodePositions(connectedComponent, bestPositions);
            }
    
        } else {
            // Handle disconnected graph components
            double componentWidth = width / Math.sqrt(components.size());
            double componentHeight = height / Math.sqrt(components.size());
            int row = 0, col = 0;
    
            for (Set<Node> component : components) {
                double centerX = col * componentWidth + componentWidth / 2;
                double centerY = row * componentHeight + componentHeight / 2;
    
                // Step 1: Apply circular layout
                layoutCircular(component, centerX, centerY, Math.min(componentWidth, componentHeight) / 2 - CIRCLE_RADIUS);
    
                // Step 2: Minimize edge crossings for smaller components
                if (component.size() <= 10) {
                    minimizeCrossings(component);
                }
    
                col++;
                if (col >= Math.sqrt(components.size())) {
                    col = 0;
                    row++;
                }
            }
        }
    }

    //NEW METHODS
    // Save the position of nodes ina component
    private Map<Integer, NodePos> saveNodePositions(Set<Node> component) {
        Map<Integer, NodePos> positions = new HashMap<>();
        for (Node node : component) {
            NodePos pos = new NodePos();
            pos.x = node.x;
            pos.y = node.y;
            positions.put(node.id, pos); // Map node id to its position
        }
        return positions;
    }

    // Restore node position
    private void restoreNodePositions(Set<Node> component, Map<Integer, NodePos> positions) {
        for (Node node : component) {
            NodePos pos = positions.get(node.id);
            node.x = pos.x;
            node.y = pos.y;
            node.pane.setLayoutX(node.x); // Update visual pos. in layout
            node.pane.setLayoutY(node.y);
        }
    }

    // Initialize node pos. in a circular layout
    private void initializeCircularPositions(Set<Node> component, double centerX, double centerY, double radius) {
        int numNodes = component.size();
        double angleIncrement = 2 * Math.PI / numNodes; // Angle between nodes

        int i = 0;
        for (Node node : component) {
            node.x = centerX + radius * Math.cos(i * angleIncrement);
            node.y = centerY + radius * Math.sin(i * angleIncrement);
            i++;

            // Apply initial positions to the visual Pane
            node.pane.setLayoutX(node.x);
            node.pane.setLayoutY(node.y);
        }
    }

    // Count the num. of edge crossings
    private int calculateEdgeCrossings(Set<Node> component) {
        int crossings = 0;
        List<Edge> componentEdges = new ArrayList<>();

        // Collect edges within the component
        for (Edge edge : edges) {
            if (component.contains(edge.source) && component.contains(edge.target)) {
                componentEdges.add(edge);
            }
        }

        // Check each unique pair of edges for crossings
        for (int i = 0; i < componentEdges.size(); i++) {
            Edge e1 = componentEdges.get(i);
            for (int j = i + 1; j < componentEdges.size(); j++) { // Check if two edges intersect
                Edge e2 = componentEdges.get(j);
                if (edgesIntersect(e1, e2)) {
                    crossings++;
                }
            }
        }
        return crossings;
    }

    // Metod to determine whether two edges intersect
    private boolean edgesIntersect(Edge e1, Edge e2) {
        // Coordinates of the edges
        double x1 = e1.source.x, y1 = e1.source.y;
        double x2 = e1.target.x, y2 = e1.target.y;
        double x3 = e2.source.x, y3 = e2.source.y;
        double x4 = e2.target.x, y4 = e2.target.y;

        // Denominator of line seg.
        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
        if (denom == 0) return false; // Parallel or coincident lines

        // Intersection parameters
        double ua = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / denom;
        double ub = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / denom;

        return ua > 0 && ua < 1 && ub > 0 && ub < 1;
    }

    // Layout nodes in a circle
    private void layoutCircular(Set<Node> component, double centerX, double centerY, double radius) {
        int numNodes = component.size();
        double angleIncrement = 2 * Math.PI / numNodes;

        // Sort nodes by degree (higher-degree nodes first)
        List<Node> sortedNodes = new ArrayList<>(component);
        sortedNodes.sort((a, b) -> b.adjacents.size() - a.adjacents.size());

        int i = 0;
        for (Node node : sortedNodes) { // Calculate coordinates based on angle
            node.x = centerX + radius * Math.cos(i * angleIncrement);
            node.y = centerY + radius * Math.sin(i * angleIncrement);

            // Apply the calculated positions to the visual node
            node.pane.setLayoutX(node.x);
            node.pane.setLayoutY(node.y);
            i++;
        }
    }

    // Show nodes in a linear way with specified apacing
    private void layoutLinear(Set<Node> component, double centerX, double centerY, double spacing) {
        int numNodes = component.size();
        double startX = centerX - (numNodes - 1) * spacing / 2; 

        int i = 0;
        for (Node node : component) { // Set x-coordinates with uniform spacing - keep y constant
            node.x = startX + i * spacing;
            node.y = centerY;

            // Apply the calculated positions to the visual node
            node.pane.setLayoutX(node.x);
            node.pane.setLayoutY(node.y);
            i++;
        }
    }

    // Minimize edge crossings by swapping node positions
    private void minimizeCrossings(Set<Node> component) {
        boolean crossingsReduced;
        int iterations = 100; // Limit iterations to avoid infinite loops

        do {
            crossingsReduced = false;
            for (Node v : component) {
                for (Node u : component) {
                    if (v != u) {
                        double originalCrossings = calculateEdgeCrossings(component);

                        // Temporarily swap positions
                        double tempX = v.x, tempY = v.y;
                        v.x = u.x;
                        v.y = u.y;
                        u.x = tempX;
                        u.y = tempY;

                        double newCrossings = calculateEdgeCrossings(component);

                        // Revert if the swap increases crossings
                        if (newCrossings >= originalCrossings) {
                            tempX = v.x;
                            tempY = v.y;
                            v.x = u.x;
                            v.y = u.y;
                            u.x = tempX;
                            u.y = tempY;
                        } else {
                            crossingsReduced = true; // Mark that a reduction occurred
                        }
                    }
                }
            }
            iterations--;
        } while (crossingsReduced && iterations > 0);

        // Apply the final positions to the visual nodes
        for (Node node : component) {
            node.pane.setLayoutX(node.x);
            node.pane.setLayoutY(node.y);
        }
    }

    // Randomly initialize node positions within a circular region
    private void initializeRandomPositions(Set<Node> component, double centerX, double centerY, double radius) {
        Random random = new Random();
        for (Node node : component) {
            if (node.x == 0 && node.y == 0) { // If unset, initialize
                double angle = 2 * Math.PI * random.nextDouble();
                double distance = radius * random.nextDouble();
                node.x = centerX + distance * Math.cos(angle);
                node.y = centerY + distance * Math.sin(angle);

                // Apply initial positions to the visual Pane
                node.pane.setLayoutX(node.x);
                node.pane.setLayoutY(node.y);
            }
        }
    }

    // Random pos. for nodes is needed
    private void initializeRandomPositionsIfNeeded(Set<Node> component, double centerX, double centerY, double radius) {
        Random random = new Random();
        for (Node node : component) {
            // Only initialize if positions are unset
            if (node.x == 0 && node.y == 0) { // Set randpm pos. with a certain radius
                node.x = centerX + random.nextDouble() * radius - radius / 2;
                node.y = centerY + random.nextDouble() * radius - radius / 2;

                // Apply the random positions to the visual Pane
                node.pane.setLayoutX(node.x);
                node.pane.setLayoutY(node.y);
            }
        }
    }
    //NEW METHODS end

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

    private void applyForceDirectedLayout(Set<Node> component, double centerX, double centerY, double radius) {
        int iterations = component.size() * 10; // 10 iterations per node, adjust as needed
        double temperature = radius / 2;
        double coolingRate = 0.90; // Factor to reduce temp. each iteration
    
        // Assign initial random positions
        // Use circular initialization
        initializeCircularPositions(component, radius, centerX, centerY);

        for (int i = 0; i < iterations; i++) {
            for (Node v : component) { // Reset displacement vector
                v.dx = 0;
                v.dy = 0;
            }
    
            // Apply repulsive forces
            for (Node v : component) {
                for (Node u : component) {
                    if (v != u) {
                        double deltaX = v.x - u.x;
                        double deltaY = v.y - u.y;
                        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;
    
                        double force = (radius * radius) / distance; // Repulsive force
                        v.dx += (deltaX / distance) * force;
                        v.dy += (deltaY / distance) * force;
                    }
                }
            }
    
            // Apply attractive forces for edges
            for (Edge e : edges) {
                if (component.contains(e.source) && component.contains(e.target)) {
                    Node v = e.source;
                    Node u = e.target;
                    double deltaX = v.x - u.x;
                    double deltaY = v.y - u.y;
                    double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;
    
                    double force = (distance * distance) / radius; // Atractive force 
                    v.dx -= (deltaX / distance) * force;
                    v.dy -= (deltaY / distance) * force;
                    u.dx += (deltaX / distance) * force;
                    u.dy += (deltaY / distance) * force;
                }
            }
    
            // Update node positions based on calculated forces and constrain them within bounds
            for (Node v : component) {
                double dx = v.dx;
                double dy = v.dy;
                double displacement = Math.sqrt(dx * dx + dy * dy) + 0.01;
    
                double limitedDist = Math.min(displacement, temperature);
                v.x += (dx / displacement) * limitedDist;
                v.y += (dy / displacement) * limitedDist;
    
                // Constrain positions within the radius bounds
                double distFromCenter = Math.sqrt((v.x - centerX) * (v.x - centerX) + (v.y - centerY) * (v.y - centerY));
                if (distFromCenter > radius) {
                    double scalingFactor = radius / distFromCenter;
                    v.x = centerX + (v.x - centerX) * scalingFactor;
                    v.y = centerY + (v.y - centerY) * scalingFactor;
                }
    
                // Apply updated positions to the visual Pane
                v.pane.setLayoutX(v.x);
                v.pane.setLayoutY(v.y);
            }
    
            temperature *= coolingRate; //Reduce temp. to stabilize the layout
        }
    }

    // Create node if it doesn't exist on the node map
    private Node createNode(int id) {
        Node node = nodeMap.get(id);
        if (node == null) {
            Circle circle = new Circle(CIRCLE_RADIUS); // Visual representation of the node
            circle.getStyleClass().add("node-circle");
    
            Pane nodePane = new Pane(circle);
            nodePane.setLayoutX(0);
            nodePane.setLayoutY(0);
            nodePane.setId("node" + id);
            vertices.add(id);
    
            node = new Node(id);
            node.pane = nodePane;
            enableDragAndColoring(circle, node); // Enable drag-and-drop and coloring
    
            nodeMap.put(id, node);
        }
        return node;
    }

    // Connect 2 nodes using a line
    private Line connectNode(Pane node1, Pane node2) {
        // Retrieve circles from their panes
        Circle circle1 = (Circle) node1.getChildren().get(0);
        Circle circle2 = (Circle) node2.getChildren().get(0);

        Line line = new Line();
        line.setStartX(node1.getLayoutX() + circle1.getTranslateX());
        line.setStartY(node1.getLayoutY() + circle1.getTranslateY());
        line.setEndX(node2.getLayoutX() + circle2.getTranslateX());
        line.setEndY(node2.getLayoutY() + circle2.getTranslateY());

        return line;
    }

    // Add drag-and-drop functionality and color-changing interactions to nodes
    private void enableDragAndColoring(Circle circle, Node node) {
        final Delta dragDelta = new Delta(); // Track mouse movement during dragging
        Pane nodePane = node.pane;
        circle.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown()) { // Left click for dragging
                dragDelta.x = nodePane.getLayoutX() - event.getSceneX();
                dragDelta.y = nodePane.getLayoutY() - event.getSceneY();
                
                unselectNode();

                circle.setStroke(Color.BLUE); // Hilight selected node
                circle.setCursor(javafx.scene.Cursor.MOVE);
                selectedNode = node;

            } else if (event.isSecondaryButtonDown()) { // Right click for coloring
                dragDelta.x = nodePane.getLayoutX() - event.getSceneX();
                dragDelta.y = nodePane.getLayoutY() - event.getSceneY();

                Color[] adjacentColors = getAdjacentColors(node);
                
                // Check if a valid color is selected
                if(colorPalette.getSelectedColor() == Color.WHITE) {
                    showWarning("Choose a color.");
                } else if(orderMatters() && node.numberInOrder != currentGraph.currentNodeNumber) {
                    showWarning("You need to color node " + currentGraph.currentNodeNumber);
                } else if (colorPalette.isValidMove(node.color, adjacentColors)) {
                    // Apply selected color if it's a valid move
                    if(node.color == Color.WHITE) {
                        Color selectedColor = colorPalette.getSelectedColor();
                        circle.setFill(selectedColor);
                        node.color = selectedColor;
                        playClickSound(); // Play sound when node is colored
                        undoneNodes = new ArrayList<Node>(); //reset undone nodes array every time you color a node
                        // Update the used color coun
                        if (!usedColors.containsKey(selectedColor))
                        usedColors.put(selectedColor, usedColors.getOrDefault(selectedColor, 0) + 1);   
                        //either initialize a new color or add 1 to the count     
                        currentGraph.currentNodeNumber++;
                        nodeNumberListener.set(currentGraph.currentNodeNumber);
                    
                    }       
                } else if (showWarnings) {
                    showWarning("Invalid move! Adjacent nodes cannot share the same color."); // Show warning if coloring move is invalid
                }
            }
        });

        // Mouse drag events
        circle.setOnMouseDragged((MouseEvent event) -> {
            double newX = event.getSceneX() + dragDelta.x;
            double newY = event.getSceneY() + dragDelta.y;

            nodePane.setLayoutX(newX);
            nodePane.setLayoutY(newY);
            updateEdges();
        });

        // Mouse release events
        circle.setOnMouseReleased((MouseEvent event) -> {
            circle.setCursor(javafx.scene.Cursor.HAND);
        });

        circle.setCursor(javafx.scene.Cursor.HAND);
    }
    
    // De-select currently selected node
    private void unselectNode() {
        if(selectedNode != null) {
            // Reset stroke color of previously selected node
            Circle circle = (Circle) selectedNode.pane.getChildren().get(0); //get circle
            circle.setStroke(Color.BLACK);
        }
    }
    
    // Rest graph layout to its initial pos.
    private void resetGraphPosition(double width, double height) {
        List<Set<Node>> components = detectComponents();
        layoutComponents(components, width, height); // Layout components within boundry

        // Restore to initial positions of nodes
        for (Node node : nodeMap.values()) {
            Pane paneNode = node.pane;
            NodePos pos = initialNodePositions.get(node.id);
            paneNode.setLayoutX(pos.x);
            paneNode.setLayoutY(pos.y);
        }
        Pane graphPane = (Pane) centerPane.getChildren().get(0);
        for (Edge edge : edges) {
            if(edge.line != null) {
                graphPane.getChildren().remove(edge.line); // Remove old edge lines
            }
            Line line = connectNode(edge.source.pane, edge.target.pane); // Create new line
            graphPane.getChildren().add(line);
            line.getStyleClass().add("node-line");
            line.toBack();
            edge.line = line;
        }
    }

    // Updates the positions of all edges based on the connected nodes' positions
    private void updateEdges() {
        for (Edge edge : edges) {
            Line line = edge.line;
            // Update the start and end points of the line
            line.setStartX(edge.source.pane.getLayoutX());
            line.setStartY(edge.source.pane.getLayoutY());
            line.setEndX(edge.target.pane.getLayoutX());
            line.setEndY(edge.target.pane.getLayoutY());
        }
    }    
    
    // Restarts the game by resetting the graph and game state
    private void restartGame() {
        System.out.println("==== RESTART METHOD CALLED ===="); // Changed debug print

        if(nodeMap == null) { primaryStage.setScene(createKingdomsScene()); return;} //graph hasn't been created yet

        // Clear all colors from nodes and reset node numbers if in random order mode
        for (Node node : nodeMap.values()) 
            node.color = Color.WHITE;
        
        centerPane.getChildren().remove(0); //remove graph pane
       
        // New graph pane
        Pane newGraphPane = createGraphPane(currentGraph, orderMatters(), GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);
        centerPane.getChildren().add(newGraphPane);

        // Initailize pos. of nodes
        initialNodePositions = new HashMap<Integer, NodePos>();
        for(Node node : nodeMap.values()) {
            NodePos pos = new NodePos();
            pos.x = node.x; 
            pos.y = node.y;
            initialNodePositions.put(node.id, pos);
        }

        // Reset game state
        currentGraph.currentNodeNumber = 1;
        gameTimer.restartTimer();
        scoreManager.resetScore();
        usedColors.clear();
        System.out.println("Restart completed"); // Debug print
    }
    // end graph displaying, moving, and restarting methods

    private void calculateChromaticNumber() {
         Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return currentGraph.backtrackingExact();
            }
        };

        Thread thread = new Thread(task);
        thread.setDaemon(true); // Ensure the thread doesn't prevent the application from exiting
        thread.start();
    }
    
    public static void main(String[] args) {      
        launch(args);
    }

    // Represents a node
    class Node { 
        int id; // Unique node identifier
        double x, y;
        double dx, dy; // Displacement values for force-directed layout
        List<Node> adjacents; // List of adjacent nodes
        Pane pane;
        Color color; // Current color of the node
        int numberInOrder; // Order for coloring in specific game modes

        // Initializes the node
        public Node(int id) {
            this.id = id;
            adjacents = new ArrayList<>();
            this.color = Color.WHITE; // Default color
        }
        // Overide to ensure equality is based in node id
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Node)) return false;
            Node node = (Node) o;
            return id == node.id;
        }
    
        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    // Represents an edge
    class Edge {
        Node source;
        Node target;
        Line line;

        // Creates the edge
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
        // Ensures equality is based on src and target nodes
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Edge)) return false;
            Edge edge = (Edge) o;
            return source.equals(edge.source) && target.equals(edge.target);
        }
    
        @Override
        public int hashCode() {
            return Objects.hash(source, target);
        }
    }

    // Stores displcement values for drag/drop functionality
    private class Delta {
        double x, y;
    }
    
    // Stores initial pos. of nodes
    private class NodePos {
        double x, y;
    }
}