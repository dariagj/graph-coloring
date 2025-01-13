import java.util.Random;

class TestIntervalColoring {
    public static void main(String[] args) {
        // Create test graphs
        Graph[] testGraphs = createTestGraphs();
        
        // Test each graph
        IntervalGraphColoring intervalColoring = new IntervalGraphColoring();
        for (Graph graph : testGraphs) {
            System.out.println("\nTesting graph...");
            intervalColoring.testAlgorithm(graph);
        }
    }
    
    private static Graph[] createTestGraphs() {
    // Large path graph 
    Graph g1 = new Graph(50, 49);
    for (int i = 0; i < 49; i++) {
        g1.addEdge(i, i + 1);
    }
    
    // Large cycle (not interval)
    Graph g2 = new Graph(50, 50);
    for (int i = 0; i < 49; i++) {
        g2.addEdge(i, i + 1);
    }
    g2.addEdge(49, 0);  // closing the cycle
    
    // Large tree (interval)
    Graph g3 = new Graph(50, 49);
    for (int i = 1; i < 50; i++) {
        g3.addEdge(i/2, i);  // each vertex connected to "parent"
    }
    
    // Dense graph - highly connected (likely interval)
    Graph g4 = new Graph(50, 300);
    Random rand = new Random(123);  // fixed seed for reproducibility
    while (g4.getEdges().size() < 300) {
        int v1 = rand.nextInt(50);
        int v2 = rand.nextInt(50);
        if (v1 != v2 && !g4.edgeExists(v1, v2)) {
            g4.addEdge(v1, v2);
        }
    }
    
    return new Graph[]{g1, g2, g3, g4};
    }
}