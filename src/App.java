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
import javax.swing.border.Border;
import javax.swing.text.Position;

public class App extends Application {

    private List<Integer> vertices = new ArrayList<>();
    private Map<Integer, Node> nodeMap;
    private List<Edge> edges;
    private Map<Integer, NodePos> initialNodePositions;
    private Graph currentGraph;

    private final static int CIRCLE_RADIUS = 17;
    private final static int MIN_DISTANCE = CIRCLE_RADIUS * 3;
    private final static double GRAPH_PANE_WIDTH = 600;
    private final static double GRAPH_PANE_HEIGHT = 400;
    private final static boolean DEBUG = false;

    private Stage primaryStage; 

    private static final String GRAPH_FOLDER_PATH = "src/graphs"; // "src/graphs if u are not in src folder"
    private Scene mainScene;
    private VBox mainVBox;
    private boolean isDarkMode = false; // Track dark mode state
    private Button modeToggleButton; // Dark/light mode button
    private GameTimer gameTimer;
    private Node selectedNode;


    private ColorPalette colorPalette;
    private boolean showWarnings = true; // Set to false if you don't want warning messages
    private HashMap<Color, Integer> usedColors; 
    private List<Node> undoneNodes;


    private Scene menuScene;
    private StackPane centerPane;
    enum Mode {
        NO_MODE_SELECTED,
        NORMAL_MODE,
        RANDOM_ORDER,
        RANDOM_ORDER_UNDO
    }
    Mode currentMode;
    private MediaPlayer mediaPlayer;
    private boolean isMusicPlaying = false;
    private boolean isSoundOn = false; // Default to OFF
    private Region handle;
    private StackPane switchContainer;

    final String lightMode = getClass().getResource("./../bin/styles/light-mode.css").toExternalForm();
    final String darkMode = getClass().getResource("./../bin/styles/dark-mode.css").toExternalForm();
    final String generalStyles = getClass().getResource("./../bin/styles/styles.css").toExternalForm();

    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream("LuckiestGuy-Regular.ttf"), 12);

        this.primaryStage = stage;

        stage.setScene(createKingdomsScene());
        stage.setTitle("Random Graph Visualization");
        stage.show();

        String musicFile = "/sounds/background.music.mp3"; // Simplified path since it's in the bin
        Media media = new Media(getClass().getResource(musicFile).toExternalForm());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); 
    }

    private void playClickSound() {
        if (isSoundOn) {
            try {
                String clickSoundPath = getClass().getResource("/sounds/clicking-sound.wav").toExternalForm();
                Media clickSound = new Media(clickSoundPath);
                MediaPlayer clickPlayer = new MediaPlayer(clickSound);
                clickPlayer.setOnEndOfMedia(clickPlayer::dispose); // Free resources after playing
                clickPlayer.play();
                System.out.println("playClickSound called, isSoundOn = " + isSoundOn); //Trying to see when it is not being called but can't find it even when you can't hear it
            } catch (Exception e) {
                System.err.println("Error playing click sound: " + e.getMessage());
            }
        }
    }

    private void addGlobalButtonSound(Scene scene) {
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getTarget() instanceof Button) {
                playClickSound(); // Play the click sound for any button press
            }
        });
    }
    
    // private Scene createSceneWithStyles(Parent root) {  // doesnt seem to be used so just comented out
    //     Scene scene = new Scene(root);
    //     scene.getStylesheets().add(generalStyles);
    //     applyCurrentMode(scene);
    //     addGlobalButtonSound(scene);
    //     return scene;
    // }

    private Scene createSceneWithStyles(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(generalStyles);
        applyCurrentMode(scene);
        addGlobalButtonSound(scene);
        return scene;
    }

    private void moveToggleAndApply(Region handle, Scene scene) {
        toggleDarkMode(scene);
        if (isDarkMode) {
            handle.setTranslateX(0); // Move handle to the left for dark mode
        } else {
            handle.setTranslateX(5);  // Move handle to the right for light mode
        }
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

    private HBox switchToggle() {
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

    private HBox createToggle(String labelText) {
        Label toggleText = new Label(labelText);
        toggleText.getStyleClass().add("toggle-button-label");
        
        ToggleButton toggleButton = new ToggleButton("OFF");
        toggleButton.getStyleClass().add("toggle-button");
    
        // Check if the toggle is for music control
        if (labelText.equalsIgnoreCase("MUSIC")) {
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    if (mediaPlayer != null) {
                        mediaPlayer.play();
                        isMusicPlaying = true;
                    }
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    if (mediaPlayer != null) {
                        mediaPlayer.pause();
                        isMusicPlaying = false;
                    }
                }
            });
        }else if (labelText.equalsIgnoreCase("SOUND")) {
            toggleButton.setOnAction(e -> {
                if (toggleButton.isSelected()) {
                    toggleButton.setText("ON");
                    toggleButton.setStyle("-fx-background-color: #5BC236; -fx-text-fill: white;");
                    isSoundOn = true; // Enable sound
                } else {
                    toggleButton.setText("OFF");
                    toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                    isSoundOn = false; // Disable sound
                }
            });
        }
        HBox toggleBox = new HBox(10, toggleText, toggleButton);
        toggleBox.setAlignment(Pos.CENTER);
        return toggleBox;
    }

    private void showInGameSettingsPopup() {
        Stage popupStage = new Stage();
        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initStyle(StageStyle.UNDECORATED);
    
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
            popupStage.close();
            gameTimer.start();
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
    
        // Apply CSS classes for buttons
        restartButton.getStyleClass().add("restart-quit-button");
        quitButton.getStyleClass().add("restart-quit-button");
    
        // Button actions
        quitButton.setOnAction(e -> {
            System.out.println("Quit clicked");
            currentMode = Mode.NO_MODE_SELECTED;
            popupStage.close();
            primaryStage.setScene(gameModes());
        });
    
        restartButton.setOnAction(e -> {
            System.out.println("Restart clicked");
            restartGame();
            popupStage.close();
        });
    
        // Add components to the content box
        contentBox.getChildren().addAll(restartButton, quitButton, musicToggle, soundToggle);
    
        // Add the content box to the settings panel
        settingsPanel.setCenter(contentBox);
    
        // Apply current mode (light/dark)
        Scene popupScene = new Scene(settingsPanel);
        popupScene.getStylesheets().add(generalStyles);
        applyCurrentMode(popupScene);
        addGlobalButtonSound(popupScene);
    
        popupStage.setScene(popupScene);
    
        popupStage.show();
    } 

    private void showFinishPopup(int score) {
        Stage popupStage = new Stage();
        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initStyle(StageStyle.UNDECORATED);
    
        // Finish Panel
        BorderPane finishPanel = new BorderPane();
        //finishPanel.setPadding(new Insets(15));
        finishPanel.setPrefSize(350, 250);
        finishPanel.getStyleClass().add("finish-panel");
    
        // Title and Score at the top of the panel
        Label title = new Label("GAME FINISHED!");
        title.getStyleClass().add("finish-title");
    
        Label scoreLabel = new Label("Score: " + score);
        scoreLabel.getStyleClass().add("score-label");
    
        VBox topSection = new VBox(10, title, scoreLabel);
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
            restartGame();
            popupStage.close();
        });
    
        newGameButton.setOnAction(e -> {
            System.out.println("New Game clicked");
            currentMode = Mode.NO_MODE_SELECTED;
            popupStage.close();
            primaryStage.setScene(gameModes());
        });
    
        buttonBox.getChildren().addAll(restartButton, newGameButton);
        finishPanel.setBottom(buttonBox);
        BorderPane.setMargin(buttonBox, new Insets(10, 0, 0, 0));
    
        // Apply current mode (light/dark)
        Scene popupScene = new Scene(finishPanel);
        popupScene.getStylesheets().add(generalStyles);
        applyCurrentMode(popupScene);
        addGlobalButtonSound(popupScene);
    
        popupStage.setScene(popupScene);
        popupStage.show();
    }

    public Graph getGraphFromFile(String file) {
        ReadGraph graphReader = new ReadGraph();
        return graphReader.getGraph(file);
    }

    private StackPane addSettingsButton() {
        ImageView settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-light-mode.png")));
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

    private void undoMove() {
        if(currentGraph.currentNodeNumber == 1) {
            showWarning("First color something");
            return;
        }
        for(Node node : nodeMap.values()) {
            if(node.numberInOrder == currentGraph.currentNodeNumber - 1) { //last colored node
                Node nodeCopy = new Node(node.id);
                nodeCopy.pane = node.pane;
                nodeCopy.color = node.color; //we only care about ID, pane and color
                decrementOrRemove(usedColors, nodeCopy.color); 
                undoneNodes.add(nodeCopy);
                Circle circle = (Circle) node.pane.getChildren().get(0);
                circle.setFill(Color.WHITE);
                node.color = Color.WHITE;
                //number of that color = number of that color - 1
                //if 0 then remove
            }
        }
        currentGraph.currentNodeNumber--;
        if(DEBUG) {
            System.out.println("Colors after undo:");
            for(Color color : usedColors.keySet()) 
                System.out.println(color + ": " + usedColors.get(color));
        }
    }
    
    private void redoMove() {
        if(undoneNodes.isEmpty()) {
            showWarning("Redo is empty");
            return;
        }
        Node lastNode = undoneNodes.remove(undoneNodes.size() - 1);
        Circle circle = (Circle) lastNode.pane.getChildren().get(0);
        circle.setFill(lastNode.color);

        currentGraph.currentNodeNumber++;
        //add color to colors map, if doesnt exist, create one
        usedColors.put(lastNode.color, usedColors.getOrDefault(lastNode.color, 0) + 1);

        //change back the color
        for(Node node : nodeMap.values())
            if(node.id == lastNode.id) 
                node.color = lastNode.color;

            if(DEBUG) {
                System.out.println("Colors after undo:");
                for(Color color : usedColors.keySet()) 
                    System.out.println(color + ": " + usedColors.get(color));
            }
        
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
            // System.out.println("Play button clicked!");
            // Change to the scene for the menus
            primaryStage.setScene(gameModes());
        });
        
        StackPane settingsButton = addSettingsButton();
        // settingsButton.setAlignment(Pos.TOP_RIGHT);

        HBox topContainer = new HBox(40, switchToggle(), settingsButton);
        switchToggle().prefWidth(180);
        topContainer.setAlignment(Pos.TOP_RIGHT);

        // Center layout for title and button
        VBox centerLayout = new VBox(30, titleContainer, playButton); 
        centerLayout.setAlignment(Pos.CENTER);
        
        // Add components to root
        root.getChildren().addAll(backgroundPane, topContainer, centerLayout);
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, menuScene);
        });

        return createSceneWithStyles(root, 1440, 850);
    }
    
    public Scene gameModes() {   
        StackPane root = new StackPane();
        
        // Set background image
        Pane backgroundPane = new Pane();
        backgroundPane.setId("kingdoms-background");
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
    
        HBox topHBox = new HBox(switchToggle(), addSettingsButton());
        // topHBox.setAlignment(Pos.TOP_RIGHT);

        // Combine all elements
        BorderPane BPRoot = new BorderPane();
        BPRoot.setTop(topHBox);
        BorderPane.setAlignment(topHBox, Pos.TOP_RIGHT);
        BPRoot.setCenter(new VBox(30, titleBox, modesPane));
        
        root.getChildren().addAll(backgroundPane, BPRoot);
    
        menuScene = createSceneWithStyles(root, 1440, 850);
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, menuScene); // Trigger mode change on click
            // System.out.println("heeloo");
        });

        return menuScene;
    }

    private Scene showSelectGraph() {
        // Create the dark/light mode button
        modeToggleButton = new Button("Dark Mode");
    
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
        backgroundImage.setFitWidth(1440);
        backgroundImage.setFitHeight(850);
        backgroundImage.setPreserveRatio(false);
    
        // Layout for buttons
        HBox buttonContainer = new HBox(150, chooseGraphButton, randomGraphButton);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPadding(new Insets(20));
        buttonContainer.setId("button-container");

        HBox topHBox = new HBox(switchToggle(), addSettingsButton());
        // topHBox.setAlignment(Pos.TOP_RIGHT);
    
        VBox contentLayout = new VBox(40, buttonContainer, backButton(gameModes()));
        contentLayout.setAlignment(Pos.BOTTOM_LEFT);
        VBox.setMargin(backButton(gameModes()), new Insets(20));
    
        // Root layout
        StackPane root = new StackPane();
        root.getChildren().addAll(backgroundImage, topHBox, contentLayout);
        root.setAlignment(topHBox, Pos.TOP_RIGHT);
    
        // Initialize scene
        mainScene = createSceneWithStyles(root, 1440, 850);
        addGlobalButtonSound(mainScene);
    
        // Dark mode toggle
        modeToggleButton.setOnAction(e -> toggleDarkMode(mainScene));
    
        return mainScene;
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

        HBox topHBox = new HBox(switchToggle(), addSettingsButton());
        // topHBox.setAlignment(Pos.TOP_RIGHT);

        VBox mainLayout = new VBox(background, footer);
        mainLayout.setAlignment(Pos.CENTER);
    
        BorderPane fullScreen = new BorderPane();
        fullScreen.setTop(topHBox);
        BorderPane.setAlignment(topHBox, Pos.TOP_RIGHT);
        fullScreen.setCenter(mainLayout);
        fullScreen.setBottom(backButton(showSelectGraph()));
        BorderPane.setAlignment(backButton(showSelectGraph()), Pos.BOTTOM_LEFT);
    
        Scene scene = createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, scene); 
        });
        return scene;
    } 
    
    private Scene setupRandomSelectMenu() {
        // Top Buttons
        Button selectFileButton = new Button("Select a Graph from File");
        selectFileButton.setId("header-button");
    
        Button randomGraphButton = new Button("Generate a Random Graph");
        randomGraphButton.setId("header-title");

        HBox header = new HBox(selectFileButton, randomGraphButton);
        header.setSpacing(20);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 20, 10, 20));
        header.setId("header");
    
        // Input Section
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
        
        // Add Teal Rectangle to the Center
        VBox background = new VBox(header, inputGrid);
        background.setId("background");
        background.setLayoutX(90);
        background.setLayoutY(135);
    
        HBox topHBox = new HBox(switchToggle(), addSettingsButton());
        // topHBox.setAlignment(Pos.TOP_RIGHT);

        VBox mainLayout = new VBox(20, topHBox, background, generateButton);
        mainLayout.setAlignment(Pos.CENTER);
    
        BorderPane fullScreen = new BorderPane();
        fullScreen.setTop(topHBox);
        BorderPane.setAlignment(topHBox, Pos.TOP_RIGHT);
        fullScreen.setCenter(mainLayout);
        fullScreen.setBottom(backButton(showSelectGraph()));
        BorderPane.setAlignment(backButton(showSelectGraph()), Pos.BOTTOM_LEFT);
    
        Scene scene = createSceneWithStyles(fullScreen, 1440, 850);// Apply light mode by default
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, scene); 
        });
        return scene;
    } 

    private Scene gameScene(Graph graph) {
        currentGraph = graph;
        BorderPane gameWindow = new BorderPane();
        addSettingsToGame(gameWindow);//new
        colorPalette = new ColorPalette();
        gameWindow.setLeft(colorPalette);

        HBox topHBox = new HBox(switchToggle(), addSettingsButton());
        // topHBox.setAlignment(Pos.TOP_RIGHT);
        gameWindow.setAlignment(topHBox, Pos.TOP_RIGHT);

        Pane timerPane = new Pane();
        timerPane.setLayoutX(400);
        timerPane.setLayoutY(20);
        gameTimer = new GameTimer(timerPane);
        gameTimer.start();

        gameWindow.getChildren().add(timerPane);
        
        Pane graphPane = createGraphPane(graph, orderMatters(), 600, 400);

        initialNodePositions = new HashMap<Integer, NodePos>();
        for(Node node : nodeMap.values()) {
            NodePos pos = new NodePos();
            pos.x = node.x; 
            pos.y = node.y;
            initialNodePositions.put(node.id, pos);
        }

        // gameWindow.getChildren().add(graphPane);
        centerPane = new StackPane();
        centerPane.getChildren().add(graphPane);

        gameWindow.setCenter(centerPane);

        // Add bottom buttons (Hint and optional Undo)
        HBox bottomButtons = new HBox(10); // Container for bottom buttons
        bottomButtons.setAlignment(Pos.CENTER_RIGHT);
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
            bottomButtons.getChildren().addAll(undoButton, redoButton);
        }

        // Add the Hint button
        Button hintButton = new Button("HINT");
        hintButton.getStyleClass().addAll("game-scene-button", "hint-button");
        bottomButtons.getChildren().add(hintButton);

        hintButton.setOnAction(e -> {
            showHint(giveHint());
        });

        Button resetPositionButton = new Button("RESET");
        resetPositionButton.setOnAction(e -> {
            resetGraphPosition(GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);
        });
        resetPositionButton.getStyleClass().addAll("game-scene-button", "reset-position-button");
        bottomButtons.getChildren().add(resetPositionButton);

        Button finishButton = new Button("FINISH");
        finishButton.getStyleClass().addAll("game-scene-button", "finish-button");
        finishButton.setOnAction(e -> {
            int finalScore = calculateScore(); // For the score
            showFinishPopup(finalScore);
        });
        bottomButtons.getChildren().add(finishButton);

        gameWindow.setBottom(bottomButtons);

        Scene gameScene = createSceneWithStyles(gameWindow, 1440, 850);
        switchContainer.setOnMouseClicked(e -> {
            moveToggleAndApply(handle, gameScene); 
        });

        return gameScene;
    }

    public Pane createGraphPane(Graph graph, boolean enableComputerOrdering, double width, double height) {
        Pane graphPane = new Pane();

        usedColors = new HashMap<Color, Integer>();
        nodeMap = new HashMap<>();
        edges = new ArrayList<>();
        undoneNodes = new ArrayList<>();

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
            if(edge.line != null) {
                graphPane.getChildren().remove(edge.line);
            }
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
                
                unselectNode();

                circle.setStroke(Color.BLUE);
                circle.setCursor(javafx.scene.Cursor.MOVE);
                selectedNode = node;

            } else if (event.isSecondaryButtonDown()) { // Right click for coloring
                Color[] adjacentColors = getAdjacentColors(node);
                
                if(colorPalette.getSelectedColor() == Color.WHITE) {
                    showWarning("Choose a color.");
                } else if(orderMatters() && node.numberInOrder != currentGraph.currentNodeNumber) {
                    showWarning("You need to color node " + currentGraph.currentNodeNumber);
                } else if (colorPalette.isValidMove(node.color, adjacentColors)) {
                    if(node.color == Color.WHITE) {
                        Color selectedColor = colorPalette.getSelectedColor();
                        circle.setFill(selectedColor);
                        node.color = selectedColor;
                        playClickSound(); // Play sound when node is colored
                        currentGraph.currentNodeNumber++;
                        undoneNodes = new ArrayList<Node>(); //reset undone nodes array every time you color a node
                        if (!usedColors.containsKey(selectedColor))
                            usedColors.put(selectedColor, usedColors.getOrDefault(selectedColor, 0) + 1);   
                            //either initialize a new color or add 1 to the count     
                    
                    }       
                } else if (showWarnings) {
                    showWarning("Invalid move! Adjacent nodes cannot share the same color.");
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
        });

        circle.setCursor(javafx.scene.Cursor.HAND);
    }

    private void unselectNode() {
        if(selectedNode != null) {
            Circle circle = (Circle) selectedNode.pane.getChildren().get(0); //get circle
            circle.setStroke(Color.BLACK);
        }
    }
    
    private void resetGraphPosition(double width, double height) {
        List<Set<Node>> components = detectComponents();
        layoutComponents(components, width, height);

        for (Node node : nodeMap.values()) {
            Pane paneNode = node.pane;
            NodePos pos = initialNodePositions.get(node.id);
            paneNode.setLayoutX(pos.x);
            paneNode.setLayoutY(pos.y);
        }
        Pane graphPane = (Pane) centerPane.getChildren().get(0);
        for (Edge edge : edges) {
            if(edge.line != null) {
                graphPane.getChildren().remove(edge.line);
            }
            Line line = connectNode(edge.source.pane, edge.target.pane);
            graphPane.getChildren().add(line);
            line.getStyleClass().add("node-line");
            line.toBack();
            edge.line = line;
        }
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
        
    private Button backButton(Scene scene){
        Button backButton = new Button("Back");
        backButton.setId("back-button");

        backButton.setOnAction(e -> {
            currentMode = Mode.NO_MODE_SELECTED;
            primaryStage.setScene(scene);
        });

        return backButton;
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

    private String giveHint() {
        if(selectedNode == null) {
            return "Select a node";
        }
        if(usedColors.isEmpty()) {
            return "Seriously?";
        }
        if(selectedNode.color != Color.WHITE) {
            return "Select an uncolored node";
        }
        HashMap<Color, Integer> availableColors = new HashMap<>(usedColors); // proper copy, not same reference
        List<Color> unavailableColors = new ArrayList<Color>();    

        for(Node neighbour : selectedNode.adjacents) {
            if(neighbour.color == Color.WHITE) continue; 
            if(!unavailableColors.contains(neighbour.color)) unavailableColors.add(neighbour.color);
        }
        for(Color color : unavailableColors) 
            decrementOrRemove(availableColors, color);

        String colors = "";
        if(!availableColors.isEmpty()) {
            if(Math.round(Math.random()) == 0 || unavailableColors.isEmpty()) {
                for(Color color : availableColors.keySet()) 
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
    
    //remove color if there are 0 of this color
    public static void decrementOrRemove(HashMap<Color, Integer> map, Color key) {
        if(map.containsKey(key)) {
            int newValue = map.get(key) - 1;
            if(newValue > 0) map.put(key, newValue);
            else map.remove(key);
        }
    }

    //start
    private void restartGame() {
        System.out.println("==== RESTART METHOD CALLED ===="); // Changed debug print
        
        // Clear all colors from nodes and reset node numbers if in random order mode
        for (Node node : nodeMap.values()) 
            node.color = Color.WHITE;
        
        centerPane.getChildren().remove(0); //remove graph pane
       
        Pane newGraphPane = createGraphPane(currentGraph, orderMatters(), GRAPH_PANE_WIDTH, GRAPH_PANE_HEIGHT);
        centerPane.getChildren().add(newGraphPane);

        // Reset game state
        currentGraph.currentNodeNumber = 1;
        usedColors.clear();
        System.out.println("Restart completed"); // Debug print
    }

    //Here comes the ScoreManager instead of calculateScore. Wasn't able to implement the ScoreManager and make the finish popup work.
    private int calculateScore() {
        return 100; //just a simple score method instead of scoremanager
    }
    
    /*private void showGameSettingsPopup() { I THINK WE CAN DELETE THIS METHOD SINCE IT IS THE SAME AS SHOWINGAMESETTINGSPOPUP, BUT I DIDN'T WANT TO TOUCH IT!!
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
    
        contentBox.getChildren().addAll(restartButton, quitButton, musicToggle, soundToggle);
    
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
    }*/
    
    // 2. Modify your gameScene method by adding this line after creating the BorderPane:
    void addSettingsToGame(BorderPane gameWindow) {
        ImageView settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-icon.png")));
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(50);
        settingsIcon.setOnMouseClicked(event -> {
            showInGameSettingsPopup();
            gameTimer.stop();
        });
    
        StackPane settingsPane = new StackPane(settingsIcon);
        settingsPane.setPrefSize(50, 50);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(settingsIcon, new Insets(10));
        
        gameWindow.setTop(settingsPane);
    }
    //end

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

    private class NodePos {
        double x, y;
    }
}