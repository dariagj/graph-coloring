package ui.components;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import app.App;
import graph.ColEdge;
import graph.Edge;
import graph.Graph;
import graph.Node;
import graph.NodePos;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import ui.scenes.Game;
import util.ClickSound;
import util.Warning;

public class GraphComponent {

    private final static int CIRCLE_RADIUS = 17;
    private final static int MIN_DISTANCE = CIRCLE_RADIUS * 3;

    private static GraphComponent instance = new GraphComponent();

    public static GraphComponent getInstance() {
        return instance;
    }

    private Map<Integer, Node> nodeMap;

    public Map<Integer, Node> getNodeMap() {
        return nodeMap;
    }

    private HashMap<Color, Integer> usedColors;

    public HashMap<Color, Integer> getUsedColors() {
        return usedColors;
    }

    private ArrayList<Edge> edges;
    private List<Node> undoneNodes;

    public List<Node> getUndoneNodes() {
        return undoneNodes;
    }

    Node selectedNode;
    public Node getSelectedNode() {
        return selectedNode;
    }  
    
    Graph graph;

    public Graph getGraph() {
        return graph;
    }
    
    public void setGraph(Graph graph) {
        this.graph = graph;
    }

    private IntegerProperty nodeNumberListener = new SimpleIntegerProperty();
    
    public IntegerProperty getNodeNumberListener() {
        return nodeNumberListener;
    }
    
    private Color[] getAdjacentColors(Node node) {
        ArrayList<Color> colors = new ArrayList<>(); // List to store adjacent node colors

        for (Node neighbourNode : node.getAdjacents())
            colors.add(neighbourNode.getColor());

        return colors.toArray(new Color[0]); // Return the colors as an arra
    }

    // Display a hint message temporarily on the screen
    public static void showHint(String message) {
        Label hint = new Label(message);
        hint.setStyle("-fx-background-color: #ffebee; -fx-padding: 5px; -fx-border-color: #a10d74; -fx-font-size: 24");
        hint.setLayoutX(225);
        hint.setLayoutY(350);

        Game.getCenterPane().getChildren().add(hint);

        // Remove the hint after a delay
        new Thread(() -> {
            try {
                Thread.sleep(1200);
                Platform.runLater(() -> Game.getCenterPane().getChildren().remove(hint));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // start graph displaying, moving, and restarting methods
    public Pane createGraphPane(Graph graph, boolean enableComputerOrdering, double width, double height) {
        Pane graphPane = new Pane();

        usedColors = new HashMap<Color, Integer>();
        nodeMap = new HashMap<>();
        edges = new ArrayList<>();
        undoneNodes = new ArrayList<>();

        // Added a Set to check for duplicate edges
        Set<Edge> edgeSet = new HashSet<>();

        if(graph.getVertexCount() == 1) {
            Node node = createNode(1);
        }

        // Create nodes nd edges based on graph's structure
        for (ColEdge edge : graph.getColEdges()) {
            Node sourceNode = createNode(edge.getV());
            Node targetNode = createNode(edge.getU());
            // Node sourceNode = nodeMap.computeIfAbsent(edge.u, Node::new);
            // Node targetNode = nodeMap.computeIfAbsent(edge.v, Node::new);
            sourceNode.getAdjacents().add(targetNode);
            targetNode.getAdjacents().add(sourceNode);

            Edge newEdge = new Edge(sourceNode, targetNode);
            if (!edgeSet.contains(newEdge)) {
                edges.add(newEdge);
                edgeSet.add(newEdge);
            }
            // graph.getEdges().add(newEdge);
        }

        // Find and layout connected components
        List<Set<Node>> components = detectComponents();
        layoutComponents(components, width, height);

        // if necessary, assign random numbering to nodes
        int i = 0;
        int[] random_ints = new Random()
                .ints(1, nodeMap.size() + 1)
                .distinct()
                .limit(nodeMap.size())
                .toArray();

        for (Node node : nodeMap.values()) {
            Pane paneNode = node.getPane();
            paneNode.setLayoutX(node.getX());
            paneNode.setLayoutY(node.getY());
            if (enableComputerOrdering) { // Check if random numbering is enabled
                Circle circle = (Circle) paneNode.getChildren().get(0);
                node.setNumberInOrder(random_ints[i]);
                Text nodeOrderText = new Text("" + node.getNumberInOrder());
                nodeOrderText.setMouseTransparent(true);

                nodeOrderText.xProperty().bind(
                        circle.centerXProperty().subtract(nodeOrderText.layoutBoundsProperty().get().getWidth() / 2));
                nodeOrderText.yProperty()
                        .bind(circle.centerYProperty().add(nodeOrderText.layoutBoundsProperty().get().getHeight() / 4));

                paneNode.getChildren().add(nodeOrderText);
                i++;
            }
            graphPane.getChildren().add(paneNode);
        }

        // Draw edges between nodes
        for (Edge edge : edges) {
            if (edge.getLine() != null) {
                graphPane.getChildren().remove(edge.getLine()); // Remove old edges if they exist
            }
            Line line = connectNode(edge.getSource().getPane(), edge.getTarget().getPane()); // Create line
            graphPane.getChildren().add(line); // Add line to graph
            line.getStyleClass().add("node-line");
            line.toBack();
            edge.setLine(line);
        }

        return graphPane;
    }

    private void exploreComponent(Node node, Set<Node> visited, Set<Node> component) {
        Queue<Node> queue = new LinkedList<>();
        queue.add(node);
        visited.add(node);

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            component.add(current);

            // Add unvisited neighbors to queue
            for (Node neighbor : current.getAdjacents()) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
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

    // Layout conected components
    // private void layoutComponents(List<Set<Node>> components, double width, double height) {
    //     if (components.size() == 1) {
    //         Set<Node> connectedComponent = components.get(0);
    //         double centerX = width / 2;
    //         double centerY = height / 2;
    //         double radius = Math.min(width, height) / 2.2;

    //         randomPositions(connectedComponent, centerX, centerY, radius);

    //         int bestCrossings = Integer.MAX_VALUE;
    //         Map<Integer, NodePos> bestPositions = null;
    //         int runs = 25; // Number of runs, adjust as needed

    //         for (int i = 0; i < runs; i++) {
    //             applyForceDirectedLayout(connectedComponent, centerX, centerY, radius);
    
                
    //             // Optionally apply crossing minimization
    //             if (connectedComponent.size() <= 60) {
    //                 minimizeCrossings(connectedComponent);
    //             }

    //             int crossings = calculateEdgeCrossings(connectedComponent);
    //             if (crossings < bestCrossings) {
    //                 bestCrossings = crossings;
    //                 bestPositions = saveNodePositions(connectedComponent);
    //             }
    //         }

    //         // Restore the best positions
    //         if (bestPositions != null) {
    //             restoreNodePositions(connectedComponent, bestPositions);
    //         }

    //     } else {
    //         // Handle disconnected graph components
    //         double componentWidth = width / Math.sqrt(components.size());
    //         double componentHeight = height / Math.sqrt(components.size());
    //         int row = 0, col = 0;

    //         for (Set<Node> component : components) {
    //             double centerX = col * componentWidth + componentWidth / 2;
    //             double centerY = row * componentHeight + componentHeight / 2;

    //             // Step 1: Apply circular layout
    //             layoutCircular(component, centerX, centerY,
    //                     Math.min(componentWidth, componentHeight) / 2 - CIRCLE_RADIUS);

    //             // Step 2: Minimize edge crossings for smaller components
    //             if (component.size() <= 50) {
    //                 minimizeCrossings(component);
    //             }

    //             col++;
    //             if (col >= Math.sqrt(components.size())) {
    //                 col = 0;
    //                 row++;
    //             }
    //         }
    //     }
    // }
    private void layoutComponents(List<Set<Node>> components, double width, double height) {
        if (components.size() == 1) {
            // Single connected component
            Set<Node> connectedComponent = components.get(0);
            double centerX = width / 2;
            double centerY = height / 2;
            double radius = Math.min(width, height) / 2.2;
    
            // Currently, you call randomPositions(...) or a force-directed approach
    
            // 1) Instead, call BFS layout here:
            applyBFSLayout(connectedComponent, centerX, centerY, /* ringSize */ 80);
    
            // 2) Optionally follow up with your force-directed routine or crossing-minimization:
            // for example:
            int runs = 25;
            Map<Integer, NodePos> bestPositions = null;
            int bestCrossings = Integer.MAX_VALUE;
            for (int i = 0; i < runs; i++) {
                applyForceDirectedLayout(connectedComponent, centerX, centerY, radius);
                minimizeCrossings(connectedComponent);
                int crossings = calculateEdgeCrossings(connectedComponent);
                if (crossings < bestCrossings) {
                    bestCrossings = crossings;
                    bestPositions = saveNodePositions(connectedComponent);
                }
            }
            if (bestPositions != null) {
                restoreNodePositions(connectedComponent, bestPositions);
            }
        } else {
            // If you have more than one connected component...
            // You might call BFS layout for each connected component individually:
            double componentWidth = width / Math.sqrt(components.size());
            double componentHeight = height / Math.sqrt(components.size());
            int row = 0, col = 0;
    
            for (Set<Node> component : components) {
                double centerX = col * componentWidth + componentWidth / 2;
                double centerY = row * componentHeight + componentHeight / 2;
    
                // BFS layout for that component
                layoutCircular(component, centerX, centerY, Math.min(componentWidth, componentHeight) / 2 - CIRCLE_RADIUS);
    
                // Optionally do a short force-directed run or crossing minimization
                minimizeCrossings(component);
    
                // Move on to next sub-region
                col++;
                if (col >= Math.sqrt(components.size())) {
                    col = 0;
                    row++;
                }
            }
        }
    }
    
    // NEW METHODS
    private void applyBFSLayout(Set<Node> component, double centerX, double centerY, double ringSize) {
        if (component.isEmpty()) return;
    
        // 1) Pick a root node (e.g., the node with the highest degree)
        Node root = null;
        int maxDegree = -1;
        for (Node n : component) {
            int degree = n.getAdjacents().size();
            if (degree > maxDegree) {
                maxDegree = degree;
                root = n;
            }
        }
    
        // 2) Perform BFS from the chosen root to identify levels
        Map<Node, Integer> levelMap = new HashMap<>();
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        levelMap.put(root, 0);
    
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            for (Node neighbor : current.getAdjacents()) {
                // Only add neighbor if it's in the same connected component
                if (component.contains(neighbor) && !levelMap.containsKey(neighbor)) {
                    levelMap.put(neighbor, levelMap.get(current) + 1);
                    queue.add(neighbor);
                }
            }
        }
    
        // 3) Group nodes by BFS level
        Map<Integer, List<Node>> layers = new HashMap<>();
        int maxLevel = 0;
        for (Map.Entry<Node, Integer> entry : levelMap.entrySet()) {
            Node node = entry.getKey();
            int lvl = entry.getValue();
            maxLevel = Math.max(maxLevel, lvl);
            layers.computeIfAbsent(lvl, k -> new ArrayList<>()).add(node);
        }
    
        // 4) Place each BFS level on a ring
        for (int lvl = 0; lvl <= maxLevel; lvl++) {
            List<Node> nodesInLevel = layers.getOrDefault(lvl, new ArrayList<>());
            if (nodesInLevel.isEmpty()) continue;
    
            // The radius from the center for this level
            double radius = ringSize * lvl;
            
            // Spread nodes in this level evenly around the circle
            double angleIncrement = 2 * Math.PI / nodesInLevel.size();
    
            for (int i = 0; i < nodesInLevel.size(); i++) {
                Node n = nodesInLevel.get(i);
                double angle = i * angleIncrement;
                double x = centerX + radius * Math.cos(angle);
                double y = centerY + radius * Math.sin(angle);
    
                n.setX(x);
                n.setY(y);
    
                // Update the actual JavaFX Pane position
                n.getPane().setLayoutX(x);
                n.getPane().setLayoutY(y);
            }
        }
    }
    
    // NEW METHODS
    // Save the position of nodes ina component
    private Map<Integer, NodePos> saveNodePositions(Set<Node> component) {
        Map<Integer, NodePos> positions = new HashMap<>();
        for (Node node : component) {
            NodePos pos = new NodePos();
            pos.x = node.getX();
            pos.y = node.getY();
            positions.put(node.id, pos); // Map node id to its position
        }
        return positions;
    }

    // Restore node position
    private void restoreNodePositions(Set<Node> component, Map<Integer, NodePos> positions) {
        for (Node node : component) {
            NodePos pos = positions.get(node.id);
            node.setX(pos.x);
            node.setY(pos.y);
            node.getPane().setLayoutX(node.getX()); // Update visual pos. in layout
            node.getPane().setLayoutY(node.getY());
        }
    }

    private void randomPositions(Set<Node> component, double centerX, double centerY, double radius) {
        for (Node node : component) {
            node.setX(Math.random() * centerX * 2);
            node.setY(Math.random() * centerY * 2);
            node.getPane().setLayoutX(node.getX());
            node.getPane().setLayoutY(node.getY());
        }
    }
    // Count the num. of edge crossings
    private int calculateEdgeCrossings(Set<Node> component) {
        int crossings = 0;
        List<Edge> componentEdges = new ArrayList<>();

        // Collect edges within the component
        for (Edge edge : edges) {
            if (component.contains(edge.getSource()) && component.contains(edge.getTarget())) {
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
        double x1 = e1.getSource().getX(), y1 = e1.getSource().getY();
        double x2 = e1.getTarget().getX(), y2 = e1.getTarget().getY();
        double x3 = e2.getSource().getX(), y3 = e2.getSource().getY();
        double x4 = e2.getTarget().getX(), y4 = e2.getTarget().getY();

        // Denominator of line seg.
        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
        if (denom == 0)
            return false; // Parallel or coincident lines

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
        sortedNodes.sort((a, b) -> b.getAdjacents().size() - a.getAdjacents().size());

        int i = 0;
        for (Node node : sortedNodes) { // Calculate coordinates based on angle
            node.setX(centerX + radius * Math.cos(i * angleIncrement));
            node.setY(centerY + radius * Math.sin(i * angleIncrement));

            // Apply the calculated positions to the visual node
            node.getPane().setLayoutX(node.getX());
            node.getPane().setLayoutY(node.getY());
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
                        double tempX = v.getX(), tempY = v.getY();
                        v.setX(u.getX());
                        v.setY(u.getY());
                        u.setX(tempX);
                        u.setY(tempY);

                        double newCrossings = calculateEdgeCrossings(component);

                        // Revert if the swap increases crossings
                        if (newCrossings >= originalCrossings) {
                            tempX = v.getX();
                            tempY = v.getY();
                            v.setX(u.getX());
                            v.setY(u.getY());
                            u.setX(tempX);
                            u.setY(tempY);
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
            node.getPane().setLayoutX(node.getX());
            node.getPane().setLayoutY(node.getY());
        }
    }

    // NEW METHODS end

    private void applyForceDirectedLayout(Set<Node> component, double centerX, double centerY, double radius) {
        double iterations = 100;
        double width = centerX * 2;
        double height = centerY * 2;
        double area = width * height;
        double k = Math.sqrt(area / component.size()); // Optimal distance between nodes
        double optimalLength = 10 + graph.getEdges().size();
        double temperature = radius / 2; // Initial temperature
        double coolingRate = 0.90; // Cooling factor
        // Assign initial random positions
        // Use circular initialization
        
        

        for (int i = 0; i < iterations; i++) {
            for (Node v : component) { // Reset displacement vector
                v.setDx(0);
                v.setDy(0);
            }

            // Apply repulsive forces
            for (Node v : component) {
                for (Node u : component) {
                    if (v != u) {
                        double deltaX = v.getX() - u.getX();
                        double deltaY = v.getY() - u.getY();
                        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;

                        double force = (radius * radius) / (distance); // Repulsive force
                        v.setDx(v.getDx() + (deltaX / distance) * force); // same as v.dx += (deltaX / distance) * force
                        v.setDy(v.getDy() + (deltaY / distance) * force);
                    }
                }
            }

            // Apply attractive forces for edges
            for (Edge e : edges) {
                if (component.contains(e.getSource()) && component.contains(e.getTarget())) {
                    Node v = e.getSource();
                    Node u = e.getTarget();
                    double deltaX = v.getX() - u.getX();
                    double deltaY = v.getY() - u.getY();
                    double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY) + 0.01;

                    double force = Math.pow(distance - optimalLength, 2) / optimalLength; // Atractive force
                    // double springConstant = 1;
                    // double force = springConstant * (distance - optimalLength);
                    // double force = (distance  * distance) / radius;
                    v.setDx(v.getDx() - (deltaX / distance) * force);
                    v.setDy(v.getDy() - (deltaY / distance) * force);
                    u.setDx(u.getDx() + (deltaX / distance) * force);
                    u.setDy(u.getDy() + (deltaY / distance) * force);
                }
            }

            // Update node positions based on calculated forces and constrain them within
            // bounds
            for (Node v : component) {
                double dx = v.getDx();
                double dy = v.getDy();
                double displacement = Math.sqrt(dx * dx + dy * dy) + 0.01;

                double limitedDist = Math.min(displacement, temperature);
                v.setX(v.getX() + (dx / displacement) * limitedDist);
                v.setY(v.getY() + (dy / displacement) * limitedDist);

                // Constrain positions within the bounds
                double distFromCenter = Math.sqrt(
                        (v.getX() - centerX) * (v.getX() - centerX) + (v.getY() - centerY) * (v.getY() - centerY));
                if (distFromCenter > radius) {
                    double scalingFactor = radius / distFromCenter;
                    v.setX(centerX + (v.getX() - centerX) * scalingFactor);
                    v.setY(centerY + (v.getY() - centerY) * scalingFactor);
                }

                // Apply updated positions to the visual Pane
                v.getPane().setLayoutX(v.getX());
                v.getPane().setLayoutY(v.getY());
            }

            temperature *= coolingRate; // Reduce temp. to stabilize the layout

            // applyCrossingPenalty(component, 2);
        }
    }

    // Create node if it doesn't exist on the node map
    private Node createNode(int id) {
        Node node = nodeMap.get(id);
        if (node == null) {
            Circle circle = new Circle(CIRCLE_RADIUS); // Visual representation of the node
            circle.getStyleClass().add("node-circle");
            circle.setFill(Color.WHITE);
            circle.setStroke(Color.BLACK);
            circle.setStrokeWidth(1);

            Pane nodePane = new Pane(circle);
            nodePane.setLayoutX(0);
            nodePane.setLayoutY(0);
            nodePane.setId("node" + id);

            node = new Node(id);
            node.setPane(nodePane);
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
        Pane nodePane = node.getPane();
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
                if (ColorPalette.getInstance().getSelectedColor() == Color.WHITE) {
                    Warning warning = new Warning("Choose a color.");
                } else if (Game.orderMatters() && node.getNumberInOrder() != graph.currentNodeNumber) {
                    Warning warning = new Warning("You need to color node " + graph.currentNodeNumber);
                } else if (ColorPalette.getInstance().isValidMove(node.getColor(), adjacentColors)) {
                    // Apply selected color if it's a valid move
                    if (node.getColor() == Color.WHITE) {
                        Color selectedColor = ColorPalette.getInstance().getSelectedColor();
                        circle.setFill(selectedColor);
                        node.setColor(selectedColor);
                        ClickSound.play(); // Play sound when node is colored
                        undoneNodes = new ArrayList<Node>(); // reset undone nodes array every time you color a node
                        // Update the used color coun
                        if (!usedColors.containsKey(selectedColor))
                            usedColors.put(selectedColor, usedColors.getOrDefault(selectedColor, 0) + 1);
                        // either initialize a new color or add 1 to the count
                        graph.currentNodeNumber++;
                        nodeNumberListener.set(graph.currentNodeNumber);

                    }
                } else if (App.showWarnings) {
                    // Show warning if coloring move is invalid
                    Warning warning = new Warning("Invalid move! Adjacent nodes cannot share the same color."); 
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
    // WONT BE A SEPARATE METHOD
    private void unselectNode() {
        if (selectedNode != null) {
            // Reset stroke color of previously selected node
            Circle circle = (Circle) selectedNode.getPane().getChildren().get(0); // get circle
            circle.setStroke(Color.BLACK);
        }
    }

    // Rest graph layout to its initial pos.
    public void resetGraphPosition(double width, double height) {
        List<Set<Node>> components = detectComponents();
        layoutComponents(components, width, height); // Layout components within boundry

        // Restore to initial positions of nodes
        for (Node node : nodeMap.values()) {
            Pane paneNode = node.getPane();
            NodePos pos = Game.getInitialNodePositions().get(node.id);
            paneNode.setLayoutX(pos.x);
            paneNode.setLayoutY(pos.y);
        }
        Pane graphPane = (Pane) Game.getCenterPane().getChildren().get(0);
        for (Edge edge : edges) {
            if (edge.getLine() != null) {
                graphPane.getChildren().remove(edge.getLine()); // Remove old edge lines
            }
            Line line = connectNode(edge.getSource().getPane(), edge.getTarget().getPane()); // Create new line
            graphPane.getChildren().add(line);
            line.getStyleClass().add("node-line");
            line.toBack();
            edge.setLine(line);
        }
    }

    // Updates the positions of all edges based on the connected nodes' positions
    private void updateEdges() {
        for (Edge edge : edges) {
            Line line = edge.getLine();
            // Update the start and end points of the line
            line.setStartX(edge.getSource().getPane().getLayoutX());
            line.setStartY(edge.getSource().getPane().getLayoutY());
            line.setEndX(edge.getTarget().getPane().getLayoutX());
            line.setEndY(edge.getTarget().getPane().getLayoutY());
        }
    }

    // Stores displcement values for drag/drop functionality
    private class Delta {
        double x, y;
    }
}
