import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

/*Sets up the main GUI with a menu to input vertices and edges, and a panel to display the graph. */

public class RandomGraphGeneration extends JFrame {
    public randomGeneration(){
        setupMenu();  // Set up the input menu for vertices and edges
    }
    
    /*Set up the input menu for the user to specify vertices and edges
     * The menu panel includes input fields for the number of vertices and edges.
       When the user clicks the "Generate Graph" button, the program validates the 
       input to ensure that the edge count is appropriate for the given vertices.
    */
    private void setupMenu() {
        JPanel menuPanel = new JPanel(); // Creates a new panel for the input form
        menuPanel.setLayout(new FlowLayout()); // Sets layout to arrange items in a row

        JLabel verticesLabel = new JLabel("Number of Vertices:");
        JTextField verticesField = new JTextField(5);  // Input for vertices count
        JLabel edgesLabel = new JLabel("Number of Edges:");
        JTextField edgesField = new JTextField(5);  // Input for edges count

        JButton generateButton = new JButton("Generate Graph"); // Button to generate the graph
        
        // Add components to menu panel
        menuPanel.add(verticesLabel);
        menuPanel.add(verticesField);
        menuPanel.add(edgesLabel);
        menuPanel.add(edgesField);
        menuPanel.add(generateButton);

        add(menuPanel, BorderLayout.NORTH); // Add menu panel to the top of the window

        // Action listener for the Generate button
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int vertices = Integer.parseInt(verticesField.getText());
                    int edges = Integer.parseInt(edgesField.getText());

                    // Validate user input (ensures a connected graph)
                    if (edges < vertices - 1 || edges > vertices * (vertices - 1) / 2) {
                        JOptionPane.showMessageDialog(RandomGraphGenerator.this,
                                "Invalid number of edges. Must be between " + (vertices - 1) + " and " + (vertices * (vertices - 1) / 2) + ".");
                        return;
                    }
                    // Generate and display the graph
                    graph = new Graph(vertices, edges);
                    repaint();  // Repaint the graph panel to show the new graph
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(RandomGraphGenerator.this,
                            "Please enter valid numbers for vertices and edges.");
                }
            }
        });
    }

    // Set up the panel to display the generated graph
    private void setupGraphPanel() {
        graphPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (graph != null) {
                    drawGraph(g); // Calls `drawGraph` to render the graph
                }
            }
        };
        add(graphPanel, BorderLayout.CENTER); // Adds this panel to the center of the window
    }

    /* Method to draw the generated graph on the graph panel 
     *Uses a circular layout to arrange the vertices.
     *Draws each edge as a line between vertices.
     *Draws each vertex as a circle labeled with its number.
    */
    private void drawGraph(Graphics g) {
        int radius = 20; // Size of each vertex circle
        int panelWidth = graphPanel.getWidth();
        int panelHeight = graphPanel.getHeight();

        // Arrange vertices in a circle for even distribution
        int numVertices = graph.getVertexCount();
        Map<Integer, Point> vertexPositions = new HashMap<>();

        for (int i = 0; i < numVertices; i++) {
            int x = (int) (panelWidth / 2 + 200 * Math.cos(2 * Math.PI * i / numVertices));
            int y = (int) (panelHeight / 2 + 200 * Math.sin(2 * Math.PI * i / numVertices));
            vertexPositions.put(i, new Point(x, y)); // Save position of each vertex
        }

        // Draw edges
        g.setColor(Color.BLACK);
        for (Edge edge : graph.getEdges()) {
            Point p1 = vertexPositions.get(edge.vertex1);
            Point p2 = vertexPositions.get(edge.vertex2);
            if (p1 != null && p2 != null) {
                g.drawLine(p1.x, p1.y, p2.x, p2.y); // Draw line between vertices
            }
        }

        // Draw vertices as circles
        for (Map.Entry<Integer, Point> entry : vertexPositions.entrySet()) {
            int vertex = entry.getKey();
            Point p = entry.getValue();
            g.setColor(Color.LIGHT_GRAY);
            g.fillOval(p.x - radius, p.y - radius, radius * 2, radius * 2); // Draw filled circle
            g.setColor(Color.BLACK);
            g.drawOval(p.x - radius, p.y - radius, radius * 2, radius * 2); // Outline circle
            g.drawString(String.valueOf(vertex), p.x - 5, p.y + 5); // Label the vertex
        }
    }

    // Main method to run the application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RandomGraphGenerator generator = new RandomGraphGenerator();
            generator.setVisible(true); // Makes the window visible
        });
    }
}
/* Class to represent the graph with vertices and randomly generated edges
First creates a spanning tree to ensure all vertices are connected.
Then adds random edges until reaching the specified edge count, avoiding duplicates and self-loops */
class Graph {
    private int vertexCount;
    private List<Edge> edges;

    public Graph(int vertexCount, int edgeCount) {
        this.vertexCount = vertexCount;
        this.edges = new ArrayList<>();
        generateRandomConnectedGraph(edgeCount);  // Generate edges for a connected graph
    }

    // Generate a random connected graph with the specified number of edges
    private void generateRandomConnectedGraph(int edgeCount) {
        Random rand = new Random();

        // Step 1: Ensure graph is connected by creating a spanning tree
        for (int i = 1; i < vertexCount; i++) {
            int parent = rand.nextInt(i);  // Randomly connect each new vertex to an existing vertex
            edges.add(new Edge(parent, i));
        }

        // Step 2: Add random edges until we reach the desired number of edges
        while (edges.size() < edgeCount) {
            int v1 = rand.nextInt(vertexCount);
            int v2 = rand.nextInt(vertexCount);

            // Avoid self-loops and duplicate edges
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

    // Return the number of vertices
    public int getVertexCount() {
        return vertexCount;
    }

    // Return the list of edges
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