package graph;

public class TestIntervalGraph {
    public static void main(String[] args) {
        // Test case 1: Create a simple interval graph (path graph)
        Graph g1 = new Graph(4, 3);
        g1.addEdge(1, 2);
        g1.addEdge(2, 3);
        g1.addEdge(3, 4);
        System.out.println("\nTesting Path Graph (should be interval):");
        g1.calculateChromaticNumber();

        // Test case 2: Create a non-interval graph (cycle graph of length 4)
        Graph g2 = new Graph(4, 4);
        g2.addEdge(1, 2);
        g2.addEdge(2, 3);
        g2.addEdge(3, 4);
        g2.addEdge(4, 1);
        System.out.println("\nTesting Cycle Graph (should not be interval):");
        g2.calculateChromaticNumber();

        // Test case 3: Test with the provided graph file (graph05.txt)
        Graph g3 = new Graph(93, 92);
        // Add all edges from graph05.txt
        int[][] edges = {
            {35, 52}, {37, 1}, {23, 40}, {68, 8}, {44, 76},
            // ... add all edges from graph05.txt
            {90, 89}, {3, 92}
        };
        for (int[] edge : edges) {
            g3.addEdge(edge[0], edge[1]);
        }
        System.out.println("\nTesting graph05.txt:");
        g3.calculateChromaticNumber();
    }
}