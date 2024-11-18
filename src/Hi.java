import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.File;
import java.util.*;

public class Hi extends Application {

    private List<Integer> vertices = new ArrayList<>();
    private Map<Integer, Node> nodeMap;
    private List<Edge> edges;
    private Graph graph;
    private Pane graphPane;
    private final static int CIRCLE_RADIUS = 17;
    private final static int MIN_DISTANCE = CIRCLE_RADIUS * 3;

    private static final String GRAPH_FOLDER_PATH = "graphs"; // Adjust path as needed
    private Scene mainScene;
    private Label selectionLabel;
    private VBox mainVBox;
    private GridPane gridPane;
    private boolean graphSelectionVisible = false; // Track if graph selection is visible
    private boolean isDarkMode = false; // Track dark mode state
    private Button modeToggleButton; // Dark/light mode button

    private ColorPalette colorPalette;
    private boolean showWarnings = true; // Set to false if you don't want warning messages
    private Set<Color> usedColors = new HashSet<>();

    @Override
    public void start(Stage stage) {

        BorderPane root = new BorderPane();
        graphPane = new Pane();
        setupRandomSelectMenu(root);

        stage.setScene(showSelectGraph());
        stage.setTitle("Graph Visualization");
        stage.show();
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
        modeToggleButton.getStyleClass().add("mode-toggle-button");

        // Create the main scene components
        Button chooseGraphButton = new Button("Select a graph from file.");
        chooseGraphButton.setPrefHeight(50);
        chooseGraphButton.getStyleClass().add("main-button");
        Button randomGraphButton = new Button("Generate a random graph.");
        randomGraphButton.setPrefHeight(50);
        randomGraphButton.getStyleClass().add("main-button");
        selectionLabel = new Label("No graph selected yet.");
        selectionLabel.getStyleClass().add("selection-label");

        // Button actions
        chooseGraphButton.setOnAction(e -> {
            graphSelectionVisible = !graphSelectionVisible; // Toggle visibility
            updateGraphSelectionVisibility();
            moveToTop();
        });
        randomGraphButton.setOnAction(e -> {
            selectionLabel.setText("Selected: Random Graph");
            graphSelectionVisible = false; // Hide graph selection
            updateGraphSelectionVisibility();
            moveToTop();
        });

        // Layout for the main scene
        HBox buttonBox = new HBox(10, chooseGraphButton, randomGraphButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getStyleClass().add("button-box");

        HBox topBar = new HBox(modeToggleButton);
        topBar.setAlignment(Pos.TOP_RIGHT);
        topBar.setPadding(new Insets(10));

        mainVBox = new VBox(10, topBar, buttonBox, selectionLabel);
        mainVBox.setAlignment(Pos.CENTER);
        mainVBox.setStyle("-fx-padding: 20;");

        mainScene = new Scene(mainVBox, 800, 600);
        applyCurrentMode(mainScene);

        // Initialize the grid for graph buttons
        gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(10));
        gridPane.setAlignment(Pos.CENTER);
        updateGraphSelectionVisibility(); // Update visibility based on initial state

        return mainScene;
    }

    private void updateGraphSelectionVisibility() {
        if (graphSelectionVisible) {
            List<String> graphFiles = getGraphFileNames(GRAPH_FOLDER_PATH);
            if (graphFiles.isEmpty()) {
                Label noFilesLabel = new Label("No graph files found in the folder.");
                noFilesLabel.getStyleClass().add("label");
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
                    graphButton.setStyle("-fx-padding: 25; -fx-font-family: 'Times New Roman'; -fx-font-size: 18px");
                    graphButton.getStyleClass().add("graph-select-button");
                    graphButton.setOnAction(e -> {
                        selectionLabel.setText("Selected: " + fileName);
                        Graph graph = getGraphFromFile(fileName);
                        if (mainVBox.getChildren().contains(graphPane)) {
                            mainVBox.getChildren().remove(graphPane);
                        }
                        displayGraph(graph);
                        mainVBox.getChildren().add(graphPane);

                        graphSelectionVisible = false; // Hide graph selection after selection
                        updateGraphSelectionVisibility();
                    });
                    // Add button to the grid at row (i / 5) and column (i % 5)
                    gridPane.add(graphButton, i % 5, i / 5);
                }
            }
            if (!mainVBox.getChildren().contains(gridPane)) {
                mainVBox.getChildren().add(gridPane);
            }
        } else {
            mainVBox.getChildren().remove(gridPane);
        }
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
                for (int i = 0; i < Math.min(str1.length(), str2.length()); i++) {
                    if (str1.charAt(i) != str2.charAt(i)) return str1.charAt(i) - str2.charAt(i);
                }
                return str1.length() - str2.length();
            }
        });
        return fileNames;
    }

    private void moveToTop() {
        mainVBox.setAlignment(Pos.TOP_CENTER);
    }

    private void toggleMode() {
        isDarkMode = !isDarkMode;
        modeToggleButton.setText(isDarkMode ? "Light Mode" : "Dark Mode");
        applyCurrentMode(mainScene);
    }

    private void applyCurrentMode(Scene scene) {
        if (scene != null) {
            scene.getStylesheets().clear();
            if (isDarkMode) {
                scene.getStylesheets().add(getClass().getResource("dark-mode.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("light-mode.css").toExternalForm());
            }
        }
    }

    public void displayGraph(Graph graph) {

        nodeMap = new HashMap<>();
        edges = new ArrayList<>();

        // Added a Set to check for duplicate edges
        Set<Edge> edgeSet = new HashSet<>();

        for (ColEdge edge : graph.getEdges()) {
            Node sourceNode = createNode(edge.v);
            Node targetNode = createNode(edge.u);
            sourceNode.adjacents.add(targetNode);
            targetNode.adjacents.add(sourceNode);

            Edge newEdge = new Edge(sourceNode, targetNode);
            if (!edgeSet.contains(newEdge)) {
                edges.add(newEdge);
                edgeSet.add(newEdge);
            }
        }

        List<Set<Node>> components = detectComponents();
        layoutComponents(components, 1000, 800);

        graphPane.getChildren().clear(); // Clear previous nodes and edges

        for (Edge edge : edges) {
            Line line = connectNode(edge.source.pane, edge.target.pane);
            edge.line = line;
            graphPane.getChildren().add(line);
            line.toBack();
        }

        for (Node node : nodeMap.values()) {
            Pane paneNode = node.pane;
            paneNode.setLayoutX(node.x);
            paneNode.setLayoutY(node.y);
            graphPane.getChildren().add(paneNode);
        }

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
        circle.getStyleClass().add("graph-node");

        Text nodeText = new Text(String.valueOf(id));
        nodeText.getStyleClass().add("node-text");
        nodeText.setTextAlignment(TextAlignment.CENTER);
        nodeText.setX(-6); // Adjust based on font size
        nodeText.setY(5);

        Pane nodePane = new Pane(circle, nodeText);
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
        Line line = new Line();
        line.getStyleClass().add("graph-edge");

        // Bind the start and end points to the node positions
        line.startXProperty().bind(node1.layoutXProperty().add(CIRCLE_RADIUS));
        line.startYProperty().bind(node1.layoutYProperty().add(CIRCLE_RADIUS));
        line.endXProperty().bind(node2.layoutXProperty().add(CIRCLE_RADIUS));
        line.endYProperty().bind(node2.layoutYProperty().add(CIRCLE_RADIUS));

        return line;
    }

    private void enableDragAndColoring(Circle circle, Node node) {
        final Delta dragDelta = new Delta();
        Pane nodePane = node.pane;
        circle.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown()) { // Left click for dragging
                dragDelta.x = nodePane.getLayoutX() - event.getSceneX();
                dragDelta.y = nodePane.getLayoutY() - event.getSceneY();

                circle.getStyleClass().add("node-selected");
                circle.setCursor(javafx.scene.Cursor.MOVE);

            } else if (event.isSecondaryButtonDown()) { // Right click for coloring
                Color[] adjacentColors = getAdjacentColors(node);

                if (colorPalette.isValidMove(node.color, adjacentColors)) {
                    if (node.color == Color.WHITE) {
                        Color selectedColor = colorPalette.getSelectedColor();
                        circle.setFill(selectedColor);
                        node.color = selectedColor;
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
            // Edges are automatically updated due to bindings
        });

        circle.setOnMouseReleased((MouseEvent event) -> {
            circle.setCursor(javafx.scene.Cursor.HAND);
            circle.getStyleClass().remove("node-selected");
        });

        circle.setCursor(javafx.scene.Cursor.HAND);
    }

    private void updateEdges() {
        // No need to update edges manually if using bindings
    }

    private void setupRandomSelectMenu(BorderPane root) {
        FlowPane menuPane = new FlowPane();
        menuPane.setAlignment(Pos.CENTER);
        menuPane.setHgap(10);

        colorPalette = new ColorPalette();
        ColorPicker colorPicker = new ColorPicker();

        Label verticesLabel = new Label("Number of Vertices:");
        verticesLabel.getStyleClass().add("label");
        TextField verticesField = new TextField();
        verticesField.setPrefWidth(50);
        verticesField.getStyleClass().add("text-field");

        Label edgesLabel = new Label("Number of Edges:");
        edgesLabel.getStyleClass().add("label");
        TextField edgesField = new TextField();
        edgesField.setPrefWidth(50);
        edgesField.getStyleClass().add("text-field");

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
                graphPane.getChildren().clear();
                // Generate and display the graph
                graph = new Graph(vertices, edges);
                graph.generateRandomConnectedGraph();
                displayGraph(graph);
                root.setBottom(graphPane);

            } catch (NumberFormatException ex) {
                showAlert("Input Error", "Please enter valid numbers for vertices and edges.");
            }
        });
        generateButton.getStyleClass().add("button");

        menuPane.getChildren().addAll(verticesLabel, verticesField, edgesLabel, edgesField, generateButton, colorPalette, colorPicker);
        root.setTop(menuPane);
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

        for (Node neighbourNode : node.adjacents)
            colors.add(neighbourNode.color);

        return colors.toArray(new Color[0]);
    }

    private void showWarning(String message) {
        Label warning = new Label(message);
        warning.getStyleClass().add("warning-label");
        warning.setLayoutX(10);
        warning.setLayoutY(graphPane.getHeight() - 40);

        graphPane.getChildren().add(warning);

        new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> graphPane.getChildren().remove(warning));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // WIP
    private String giveHint(Node selectedNode) {
        // Implement your hint logic here
        return "";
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

        // Override equals and hashCode for correct behavior in HashSet
        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Edge) {
                Edge other = (Edge) obj;
                return (this.source.equals(other.source) && this.target.equals(other.target)) ||
                        (this.source.equals(other.target) && this.target.equals(other.source));
            }
            return false;
        }

        @Override
        public int hashCode() {
            return source.id + target.id;
        }
    }

    private class Delta {
        double x, y;
    }

    // Placeholder for ColorPalette class
    class ColorPalette extends Pane {
        public boolean isValidMove(Color currentColor, Color[] adjacentColors) {
            // Implement your logic here
            return true;
        }

        public Color getSelectedColor() {
            // Return the selected color
            return Color.RED;
        }
    }

    // Placeholder for Graph and ColEdge classes
    class Graph {
        private int vertices;
        private int edges;
        private List<ColEdge> edgeList = new ArrayList<>();

        public Graph(int vertices, int edges) {
            this.vertices = vertices;
            this.edges = edges;
        }

        public void generateRandomConnectedGraph() {
            // Implement graph generation logic
        }

        public List<ColEdge> getEdges() {
            return edgeList;
        }
    }

    class ColEdge {
        int u;
        int v;
    }

    // Placeholder for ReadGraph class
    class ReadGraph {
        public Graph getGraph(String fileName) {
            // Implement graph reading logic
            return new Graph(0, 0);
        }
    }
}
