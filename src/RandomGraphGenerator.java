import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RandomGraphGenerator extends Application {
    private Graph graph;
    private Canvas canvas;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Random Graph Generator");

        // Set up the main layout
        BorderPane root = new BorderPane();
        setupMenu(root);
        setupGraphCanvas(root);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Set up the input menu for user input for vertices and edges
    private void setupMenu(BorderPane root) {
        FlowPane menuPane = new FlowPane();
        menuPane.setAlignment(Pos.CENTER);
        menuPane.setHgap(10);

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
                graph = new Graph(vertices, edges);
                drawGraph();
            } catch (NumberFormatException ex) {
                showAlert("Input Error", "Please enter valid numbers for vertices and edges.");
            }
        });

        menuPane.getChildren().addAll(verticesLabel, verticesField, edgesLabel, edgesField, generateButton);
        root.setTop(menuPane);
    }

    // Set up the canvas for displaying the graph
    private void setupGraphCanvas(BorderPane root) {
        canvas = new Canvas(800, 500);
        root.setCenter(canvas);
    }

    // Draw the generated graph on the canvas
    private void drawGraph() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (graph != null) {
            int radius = 20;  // Vertex circle size
            double panelWidth = canvas.getWidth();
            double panelHeight = canvas.getHeight();

            // Arrange vertices in a circle for even distribution
            int numVertices = graph.getVertexCount();
            Map<Integer, Point> vertexPositions = new HashMap<>();

            for (int i = 0; i < numVertices; i++) {
                int x = (int) (panelWidth / 2 + 200 * Math.cos(2 * Math.PI * i / numVertices));
                int y = (int) (panelHeight / 2 + 200 * Math.sin(2 * Math.PI * i / numVertices));
                vertexPositions.put(i, new Point(x, y));
            }

            // Draw edges
            gc.setStroke(Color.BLACK);
            for (Edge edge : graph.getEdges()) {
                Point p1 = vertexPositions.get(edge.vertex1);
                Point p2 = vertexPositions.get(edge.vertex2);
                if (p1 != null && p2 != null) {
                    gc.strokeLine(p1.x, p1.y, p2.x, p2.y);
                }
            }

            // Draw vertices as circles
            for (Map.Entry<Integer, Point> entry : vertexPositions.entrySet()) {
                int vertex = entry.getKey();
                Point p = entry.getValue();
                gc.setFill(Color.LIGHTGRAY);
                gc.fillOval(p.x - radius, p.y - radius, radius * 2, radius * 2);
                gc.setStroke(Color.BLACK);
                gc.strokeOval(p.x - radius, p.y - radius, radius * 2, radius * 2);
                gc.strokeText(String.valueOf(vertex), p.x - 5, p.y + 5);
            }
        }
    }

    // Display an alert for errors or validation messages
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Class to represent the graph with vertices and randomly generated edges
    class Graph {
        private int vertexCount;
        private List<Edge> edges;

        public Graph(int vertexCount, int edgeCount) {
            this.vertexCount = vertexCount;
            this.edges = new ArrayList<>();
            generateRandomConnectedGraph(edgeCount);
        }

        // Generate a random connected graph with the specified number of edges
        private void generateRandomConnectedGraph(int edgeCount) {
            Random rand = new Random();

            // Step 1: Create a spanning tree to ensure the graph is connected
            for (int i = 1; i < vertexCount; i++) {
                int parent = rand.nextInt(i);
                edges.add(new Edge(parent, i));
            }

            // Step 2: Add random edges until the desired number of edges is reached
            while (edges.size() < edgeCount) {
                int v1 = rand.nextInt(vertexCount);
                int v2 = rand.nextInt(vertexCount);

                if (v1 != v2 && !edgeExists(v1, v2)) {
                    edges.add(new Edge(v1, v2));
                }
            }
        }

        // Check if an edge already exists between two vertices
        private boolean edgeExists(int v1, int v2) {
            for (Edge edge : edges) {
                if ((edge.vertex1 == v1 && edge.vertex2 == v2) || (edge.vertex1 == v2 && edge.vertex2 == v1)) {
                    return true;
                }
            }
            return false;
        }

        public int getVertexCount() {
            return vertexCount;
        }

        public List<Edge> getEdges() {
            return edges;
        }
    }

    // Class to represent an edge between two vertices
    class Edge {
        public int vertex1;
        public int vertex2;

        public Edge(int vertex1, int vertex2) {
            this.vertex1 = vertex1;
            this.vertex2 = vertex2;
        }
    }

    // Helper class to represent points
    class Point {
        public int x, y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
