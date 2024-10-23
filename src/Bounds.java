import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Bounds {
    private int V; // Number of vertices
    private List<List<Integer>> adj; // Adjacency list

    // Constructor to initialize the graph
    public Bounds(int vertices) {
        this.V = vertices;
        adj = new ArrayList<>(V);
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>()); // Initialize each adjacency list
        }
    }

    // Method to add an edge to the graph
    public void addEdge(int u, int v) {
        adj.get(u).add(v);
        adj.get(v).add(u); // Assuming an undirected graph
    }

    // Method to get the lower bound
    public int getLowerBound() {
        int maxDegree = 0;
        for (int i = 0; i < V; i++) {
            maxDegree = Math.max(maxDegree, adj.get(i).size());
        }
        // Lower bound is at least max degree + 1
        return maxDegree + 1;
    }

    // Function to find the greedy upper bound (chromatic number approximation)
    public int greedyColoring() {
        int[] result = new int[V];
        Arrays.fill(result, -1); // Initialize all vertices as uncolored (-1)

        // Boolean array to check if color is available
        boolean[] available = new boolean[V];

        // Assign the first color to the first vertex
        result[0] = 0;

        // Iterate through the remaining vertices
        for (int u = 1; u < V; u++) {
            // Mark colors of adjacent vertices as unavailable
            Arrays.fill(available, true);

            for (int neighbor : adj.get(u)) {
                if (result[neighbor] != -1) {
                    available[result[neighbor]] = false;
                }
            }

            // Find the first available color
            int color;
            for (color = 0; color < V; color++) {
                if (available[color]) {
                    break;
                }
            }

            result[u] = color; // Assign the color
        }

        // The maximum color assigned + 1 is the upper bound for chromatic number
        int upperBound = 0;
        for (int i = 0; i < V; i++) {
            upperBound = Math.max(upperBound, result[i]);
        }
        return upperBound + 1; // Since colors start from 0
    }

    // Main method for testing
    public static void main(String[] args) {
        Bounds graph = new Bounds(5); // Create a graph with 5 vertices
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 2);
        graph.addEdge(1, 3);
        graph.addEdge(2, 4);

        System.out.println("Lower Bound: " + graph.getLowerBound());
        System.out.println("Upper Bound (Greedy Coloring): " + graph.greedyColoring());
    }
}