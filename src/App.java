import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URI;
import java.net.URISyntaxException;

import java.util.*;

public class App extends Application {

    private List<Integer> vertices = new ArrayList<>();
    private Map<Integer, Node> nodeMap;
    private List<Edge> edges;
    private Graph graph;
    private Pane graphPane;
    private final static int CIRCLE_RADIUS = 17;
    private final static int MIN_DISTANCE = CIRCLE_RADIUS * 3;

    private ColorPalette colorPalette;
    private boolean showWarnings = true; // Set to false if you don't want warning messages
    private ArrayList<Color> usedColors; 


    @Override
    public void start(Stage stage) {

        //Graph graph = new Graph(3,5);
        //graph.generateRandomConnectedGraph();

        //Graph graph = getGraphFromFile("graph20_2022.txt");

        BorderPane root = new BorderPane();
        graphPane = new Pane();
        setupRandomSelectMenu(root);

        stage.setScene(new Scene(root, 1000, 800));
        stage.setTitle("Graph Visualization");
        stage.show();
    }
    public Graph getGraphFromFile(String file) {
        ReadGraph graphReader = new ReadGraph();
        return graphReader.getGraph(file);
    }

    public void displayGraph(Graph graph) {

        nodeMap = new HashMap<>();
        edges = new ArrayList<>();

        // Added a Set to check for duplicate edges
        Set<Edge> edgeSet = new HashSet<>();

        for (ColEdge edge : graph.getEdges()) {
            Node sourceNode = nodeMap.computeIfAbsent(edge.u, Node::new);
            Node targetNode = nodeMap.computeIfAbsent(edge.v, Node::new);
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

        for (Node node : nodeMap.values()) {
            Pane paneNode = createNode(node.x, node.y, node.id);
            graphPane.getChildren().add(paneNode);
            node.pane = paneNode;
        }

        for (Edge edge : edges) {
            Line line = connectNode(edge.source.pane, edge.target.pane);
            graphPane.getChildren().add(line);
            line.toBack();
            edge.line = line;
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

    private Pane createNode(double posX, double posY, int number) {
        Circle circle = new Circle(CIRCLE_RADIUS);
        circle.setFill(Color.WHITE);
        circle.setStroke(Color.BLACK);

        Pane node = new Pane(circle);
        node.setLayoutX(posX);
        node.setLayoutY(posY);
        node.setId("node" + number);
        vertices.add(number);
        enableDrag(circle, node);

        return node;
    }

    private Line connectNode(Pane node1, Pane node2) {
        Circle circle1 = (Circle) node1.getChildren().get(0);
        Circle circle2 = (Circle) node2.getChildren().get(0);

        Line line = new Line();
        line.startXProperty().bind(node1.layoutXProperty().add(circle1.translateXProperty()));
        line.startYProperty().bind(node1.layoutYProperty().add(circle1.translateYProperty()));
        line.endXProperty().bind(node2.layoutXProperty().add(circle2.translateXProperty()));
        line.endYProperty().bind(node2.layoutYProperty().add(circle2.translateYProperty()));

        return line;
    }

    private void enableDrag(Circle circle, Pane nodePane) {
        final Delta dragDelta = new Delta();
        circle.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown()) { // Left click for dragging
                dragDelta.x = nodePane.getLayoutX() - event.getSceneX();
                dragDelta.y = nodePane.getLayoutY() - event.getSceneY();

                circle.setStroke(Color.BLUE);
                circle.setCursor(javafx.scene.Cursor.MOVE);
            } else if (event.isSecondaryButtonDown()) { // Right click for coloring
                Color[] adjacentColors = getAdjacentColors(circle);

                if (colorPalette.isValidMove((Color)circle.getFill(), adjacentColors)) {
                    circle.setFill(colorPalette.getSelectedColor());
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

    private void updateEdges() {
        for (Edge edge : edges) {
            Line line = edge.line;
            line.setStartX(edge.source.pane.getLayoutX() + CIRCLE_RADIUS);
            line.setStartY(edge.source.pane.getLayoutY() + CIRCLE_RADIUS);
            line.setEndX(edge.target.pane.getLayoutX() + CIRCLE_RADIUS);
            line.setEndY(edge.target.pane.getLayoutY() + CIRCLE_RADIUS);
        }
    }

    private void setupRandomSelectMenu(BorderPane root) {
        FlowPane menuPane = new FlowPane();
        menuPane.setAlignment(Pos.CENTER);
        menuPane.setHgap(10);

        colorPalette = new ColorPalette();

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

        menuPane.getChildren().addAll(verticesLabel, verticesField, edgesLabel, edgesField, generateButton, colorPalette);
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
    

    private Color[] getAdjacentColors(Circle circle) {
        ArrayList<Color> colors = new ArrayList<>();
        Pane parentPane = (Pane) circle.getParent();

        for(Node node : nodeMap.values()) 
            if(node.pane == parentPane) 
                for(Node neighbourNode : node.adjacents) {
                    Circle otherCircle = (Circle) neighbourNode.pane.getChildren().get(0);
                    colors.add((Color) otherCircle.getFill());
                }
        
        for(Color c : colors) System.out.print(c + " ");
        return colors.toArray(new Color[0]);
    }

    private void showWarning(String message) {
        Label warning = new Label(message);
        warning.setStyle("-fx-background-color: #ffebee; -fx-padding: 5px; -fx-border-color: #ef5350;");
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
