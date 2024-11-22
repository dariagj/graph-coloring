import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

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
import javafx.stage.Stage;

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

    private static final String GRAPH_FOLDER_PATH = "src/graphs"; // "src/graphs if u are not in src folder"
    private Scene mainScene;
    private Label selectionLabel;
    private VBox mainVBox;
    private boolean isDarkMode = false; // Track dark mode state
    private Button modeToggleButton; // Dark/light mode button

    private ColorPalette colorPalette;
    private boolean showWarnings = true; // Set to false if you don't want warning messages
    private List<Color> usedColors; 

    private Scene menuScene;
    private VBox menuVBox;
    private StackPane centerPane;
    private int currentNodeNumber = 1;
    enum Mode {
        NORMAL_MODE,
        RANDOM_ORDER,
        RANDOM_ORDER_UNDO
    }
    Mode currentMode;

    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream("LuckiestGuy-Regular.ttf"), 12);
        
       
        this.primaryStage = stage;
        // Scene RandomGraphScene = setupRandomSelect Menu();

        stage.setScene(createKingdomsScene());
        stage.setTitle("Random Graph Visualization");
        stage.show();
    }

    private Scene createKingdomsScene() {
        // Root layout
        StackPane root = new StackPane();
    
        // Set background image
        Pane backgroundPane = new Pane();
        URL imagePath = getClass().getResource("/images/Background_option_1.png");
        if (imagePath == null) {
            System.out.println("Image file not found! Ensure it's in src/images and correctly built to the output directory.");
            return new Scene(new Label("Background image not found"), 800, 600);
        }
    
        backgroundPane.setStyle("-fx-background-image: url('" +
                imagePath.toExternalForm() + "'); " +
                "-fx-background-size: 100% 100%; " +
                "-fx-background-position: center;");
    
        // Add title
        Label titleLabel = new Label("KINGDOMS\nOF\nCHROMATICA");
        titleLabel.setFont(Font.font("Luckiest Guy", 60));
        titleLabel.setStyle(
                "-fx-text-fill: black; " +
                "-fx-effect: dropshadow(gaussian, white, 3, 1, 0, 0);"); // White outline with black text
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setWrapText(true);
        titleLabel.setTextAlignment(TextAlignment.CENTER);
    
        // Create a StackPane to hold the title label with padding and background
        StackPane titleStack = new StackPane();
        titleStack.setAlignment(Pos.CENTER);
        titleStack.setPadding(new Insets(20)); // Equal padding on all sides
        titleStack.setStyle("-fx-background-color: rgba(128, 0, 128, 0.6); -fx-background-radius: 10");
        titleStack.getChildren().add(titleLabel);
    
        // Prevent the titleStack from stretching horizontally
        titleStack.setMaxWidth(Region.USE_PREF_SIZE);
        titleStack.setPrefWidth(Region.USE_COMPUTED_SIZE);
    
        // Wrap titleStack in an HBox to center it and prevent stretching
        HBox titleContainer = new HBox(titleStack);
        titleContainer.setAlignment(Pos.CENTER);
    
        // Add play button
        Button playButton = new Button("PLAY");
        playButton.setFont(Font.font("Luckiest Guy", 35));
        playButton.setStyle("-fx-background-color: rgba(46, 204, 113, 0.6); -fx-text-fill: black; -fx-background-radius: 10; -fx-padding: 10 40 10 40;"); // Opacity set to 0.6
        playButton.setOnMouseEntered(event -> playButton.setStyle("-fx-background-color: rgba(39, 174, 96, 0.6); -fx-text-fill: black; -fx-background-radius: 10;")); // Slightly darker green with same opacity
        playButton.setOnMouseExited(event -> playButton.setStyle("-fx-background-color: rgba(46, 204, 113, 0.6); -fx-text-fill: black; -fx-background-radius: 10;"));
        playButton.setOnAction(event -> {
            System.out.println("Play button clicked!");
            // Change to the scene for the menus
            primaryStage.setScene(gameModes());
        });
    
        // Center layout for title and button
        VBox centerLayout = new VBox(30, titleContainer, playButton); // Adjust spacing between title and button
        centerLayout.setAlignment(Pos.CENTER);
    
        // Add components to root
        root.getChildren().addAll(backgroundPane, centerLayout);
    
        return new Scene(root, 1024, 768);
    }

    public Scene gameModes() { 
        // Toggle switch for light/dark mode
        Label sunIcon = new Label("☀️");
        Label moonIcon = new Label("🌙");
        Region toggleSwitch = new Region();
        toggleSwitch.setPrefSize(50, 25);
        toggleSwitch.setStyle("-fx-background-radius: 15px;");
        Region handle = new Region();
        handle.setPrefSize(18, 18);
        handle.setStyle("-fx-background-radius: 50%; -fx-background-color: white;");
        handle.setTranslateX(2);
        HBox toggleContainer = new HBox(moonIcon, toggleSwitch, sunIcon);
        toggleContainer.setSpacing(10);
        toggleContainer.setAlignment(Pos.TOP_RIGHT);
        toggleContainer.setPadding(new Insets(10));
        toggleSwitch.setOnMouseClicked(e -> toggleMode());
        applyToggleStyle(toggleSwitch);
        
        // Title
        Label titleLabel = new Label("PICK GAME MODE");
        titleLabel.getStyleClass().add("title");
        titleLabel.setStyle("-fx-font-family: 'Impact'; -fx-font-size: 65px;");
        
        // Center the title within the layout
        VBox titleBox = new VBox(titleLabel);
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
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(40);
        gridPane.setVgap(40);
        gridPane.add(buttonNormal, 0, 0);
        gridPane.add(buttonUndo, 1, 0);
        gridPane.add(buttonRandomOrder, 0, 1);
        gridPane.add(buttonRandomMode, 1, 1);
    
        // Combine all elements
        BorderPane root = new BorderPane();
        root.setTop(toggleContainer);
        root.setCenter(new VBox(30, titleBox, gridPane));
        BorderPane.setAlignment(toggleContainer, Pos.TOP_RIGHT);
    
        menuScene = new Scene(root, 1000, 700);
        menuScene.getStylesheets().add(getClass().getResource("light-mode.css").toExternalForm());
    
        applyCurrentMode(menuScene);
    
        return menuScene;
    }
    
    private void applyToggleStyle(Region toggleSwitch) {
        // Default appearance of the switch
        toggleSwitch.setStyle(
            "-fx-background-color: #ddd;" +        // Light gray background
            "-fx-background-radius: 15;" +        // Rounded corners
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 4, 0.5, 0, 0);"
        );
    
        // Add mouse click behavior to toggle the appearance
        toggleSwitch.setOnMouseClicked(e -> {
            toggleModes(); // Trigger mode change on click
        });
    }
    private void toggleModes() {
        Region handle = new Region();
        isDarkMode = !isDarkMode;
    if (isDarkMode) {
        handle.setTranslateX(20); // Move handle to the right for dark mode
    } else {
        handle.setTranslateX(2);  // Move handle to the left for light mode
    }
    applyCurrentMode(menuScene);
}
    
    
    private void applyCurrentModes(Scene scene) {
        Region toggleSwitch = new Region();
        if (isDarkMode) {
            scene.getRoot().getStyleClass().remove("light");
            scene.getRoot().getStyleClass().add("dark");
            // Change the toggle switch position to indicate dark mode
            toggleSwitch.setStyle("-fx-background-color: #444;");
        } else {
            scene.getRoot().getStyleClass().remove("dark");
            scene.getRoot().getStyleClass().add("light");
            // Change the toggle switch position to indicate light mode
            toggleSwitch.setStyle("-fx-background-color: #ddd;");
        }
    }
    

    public Graph getGraphFromFile(String file) {
        ReadGraph graphReader = new ReadGraph();
        return graphReader.getGraph(file);
    }

    private Scene showSelectGraph() {
        // Create the dark/light mode button
        modeToggleButton = new Button("Dark Mode");
        modeToggleButton.setOnAction(e -> {
            toggleMode();            
        });

        // Create the main scene components
        Button chooseGraphButton = new Button("Select a graph from file.");
        chooseGraphButton.setPrefHeight(50);
        Button randomGraphButton = new Button("Generate a random graph.");
        randomGraphButton.setPrefHeight(50);
        selectionLabel = new Label("No graph selected yet.");
        selectionLabel.setStyle("-fx-font-size: 13px");

        // Button actions
        chooseGraphButton.setOnAction(e -> {
            Scene fileSelectionScene = fileSelectionScene();
            primaryStage.setScene(fileSelectionScene);
        });
        randomGraphButton.setOnAction(e -> {
            selectionLabel.setText("Selected: Random Graph");
            Scene randomGraphScene = setupRandomSelectMenu(); // Set up the random graph menu scene
            primaryStage.setScene(randomGraphScene); 
        });

        // Layout for the main scene
        HBox buttonBox = new HBox(10, chooseGraphButton, randomGraphButton);
        buttonBox.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: #f0bbca; -fx-font-size: 18px");
        // hot pink Mikulas: #a10d74
        buttonBox.setAlignment(Pos.CENTER);

        HBox topBar = new HBox(modeToggleButton);
        topBar.setAlignment(Pos.TOP_RIGHT);
        topBar.setPadding(new Insets(10));

        mainVBox = new VBox(10, topBar, buttonBox, selectionLabel);
        mainVBox.setStyle("-fx-padding: 20; -fx-alignment: center");
        mainVBox.setAlignment(Pos.CENTER);

        
        // Initialize the grid for graph buttons
        

        mainScene = new Scene(mainVBox, 1000, 700);
        applyCurrentMode(mainScene);
        

        return mainScene;
    }

    private Scene fileSelectionScene() {
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(10));
        gridPane.setAlignment(Pos.CENTER);
        applyCurrentMode(gridPane);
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
                graphButton.setPrefWidth(150);
                graphButton.setStyle("-fx-padding: 25; -fx-font-size: 18px");
                graphButton.setOnAction(e -> {
                    selectionLabel.setText("Selected: " + fileName);
                    Graph graph = getGraphFromFile(fileName);
                    primaryStage.setScene(gameScene(graph));  
                });
                // Add button to the grid at row (i / 5) and column (i % 5)
                gridPane.add(graphButton, i % 5, i / 5);
            }
        }          
        return new Scene(gridPane);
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
        gameWindow.setPrefSize(700, 1000);

        return new Scene(gameWindow);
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
        circle.setFill(Color.WHITE);
        circle.setStroke(Color.BLACK);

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
                
                showWarning(giveHint(node));
                circle.setStroke(Color.BLUE);
                circle.setCursor(javafx.scene.Cursor.MOVE);
                

                // System.out.println(  giveHint(node));
            } else if (event.isSecondaryButtonDown()) { // Right click for coloring
                Color[] adjacentColors = getAdjacentColors(node);
                
                if(colorPalette.getSelectedColor() == Color.WHITE) {
                    showWarning("Choose a color.");
                } 
                else if(orderMatters() && node.numberInOrder != currentNodeNumber) {
                    showWarning("You need to color node " + currentNodeNumber);
                }
                else if (colorPalette.isValidMove(node.color, adjacentColors)) {
                    if(node.color == Color.WHITE) {
                        Color selectedColor = colorPalette.getSelectedColor();
                        circle.setFill(selectedColor);
                        node.color = selectedColor;
                        currentNodeNumber++;
                        if (!usedColors.contains(selectedColor))
                            usedColors.add(selectedColor);                        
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
        
        modeToggleButton = new Button("Dark Mode");
        modeToggleButton.setOnAction(e -> {
            toggleMode();            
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

                // Validate user input for connected graph requirements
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
                showAlert("Input Error", "Please enter valid numbers for vertices and edges.");
            }
        });

        menuPane.getChildren().addAll(verticesLabel, verticesField, edgesLabel, edgesField, generateButton, backButton, modeToggleButton);
        root.setTop(menuPane);
        root.setPrefSize(1000, 700);

        // mainScene = new Scene(mainVBox, 500, 700);
        // applyCurrentMode(mainScene);
        // colorPalette.setLayoutX(90);
        // colorPalette.setLayoutY(140);
        return new Scene(root);
    }
    
    private Scene title() {
        BorderPane root = new BorderPane();
        return new Scene(root);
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
        warning.setStyle("-fx-background-color: #ffebee; -fx-padding: 5px; -fx-border-color: #ef5350; -fx-font-size: 24");
       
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

        showHint("You should use a new color");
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

    private void toggleMode() {
        isDarkMode = !isDarkMode;
        modeToggleButton.setText(isDarkMode ? "Light Mode" : "Dark Mode");
        applyCurrentMode(mainScene);
        // applyCurrentMode(mainVBox);
        // applyCurrentMode(selectionLabel);
        // applyCurrentMode(button);
        // applyCurrentMode(mainBorderPane);
    }

    private void applyCurrentMode(Scene scene) {
        if (scene != null) {
            // code doesn't work with these lines
            // scene.getStylesheets().remove(getClass().getResource("dark-mode.css").toExternalForm());
            // scene.getStylesheets().remove(getClass().getResource("light-mode.css").toExternalForm());

            // Determine which stylesheet to add
            String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";

            // Add the selected stylesheet
            scene.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
        }
    }

    // private void applyCurrentMode(Button button) {
    //     if (button != null) {
    //         String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";

    //         // Add the selected stylesheet
    //         button.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
    //     }
    // }

    // private void applyCurrentMode(Label selectionLabel) {
    //     if (selectionLabel != null) {
    //         String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";

    //         // Add the selected stylesheet
    //         selectionLabel.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
    //     }
    // }

    // private void applyCurrentMode(VBox mainVBox) {
    //     if (mainVBox != null) {
    //         String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";

    //         // Add the selected stylesheet
    //         mainVBox.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
    //     }
    // }

    // private void applyCurrentMode(BorderPane mainBorderPane) {
    //     if (mainBorderPane != null) {
    //         String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";

    //         // Add the selected stylesheet
    //         mainBorderPane.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
    //     }
    // }

    private void applyCurrentMode(GridPane gridPane) {
        if (gridPane != null) {
            String stylesheet = isDarkMode ? "dark-mode.css" : "light-mode.css";

            // Add the selected stylesheet
            gridPane.getStylesheets().add(getClass().getResource(stylesheet).toExternalForm());
            for (var node : gridPane.getChildren()) {
                if (node instanceof Button) {
                    node.getStyleClass().add(getClass().getResource(stylesheet).toExternalForm());
                }
            }
        }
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