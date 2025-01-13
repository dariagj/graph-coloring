import java.util.*;

public class IntervalGraphColoring {
    private class Interval implements Comparable<Interval> {
        int start;
        int end;
        int vertex;

        public Interval(int start, int end, int vertex) {
            this.start = start;
            this.end = end;
            this.vertex = vertex;
        }

        @Override
        public int compareTo(Interval other) {
            return Integer.compare(this.start, other.start);
        }
    }

    public boolean isIntervalGraph(Graph graph) {
        int n = graph.getVertexCount();
        List<List<Integer>> adj = new ArrayList<>();
        
        // Create adjacency list
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        
        for (ColEdge edge : graph.getEdges()) {
            adj.get(edge.u).add(edge.v);
            adj.get(edge.v).add(edge.u);
        }

        // Check for forbidden subgraphs (C4 and claw)
        if (hasCycle4(adj) || hasClaw(adj)) {
            return false;
        }

        return true;
    }

    private boolean hasCycle4(List<List<Integer>> adj) {
        int n = adj.size();
        for (int i = 0; i < n; i++) {
            for (int j : adj.get(i)) {
                if (j <= i) continue;
                for (int k : adj.get(j)) {
                    if (k <= i) continue;
                    for (int l : adj.get(k)) {
                        if (l <= j) continue;
                        if (adj.get(l).contains(i)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean hasClaw(List<List<Integer>> adj) {
        int n = adj.size();
        for (int i = 0; i < n; i++) {
            if (adj.get(i).size() >= 3) {
                List<Integer> neighbors = adj.get(i);
                boolean isStarCenter = true;
                for (int j : neighbors) {
                    if (adj.get(j).size() > 1) {
                        isStarCenter = false;
                        break;
                    }
                }
                if (isStarCenter) continue;
                
                for (int j = 0; j < neighbors.size() - 2; j++) {
                    for (int k = j + 1; k < neighbors.size() - 1; k++) {
                        for (int l = k + 1; l < neighbors.size(); l++) {
                            if (!adj.get(neighbors.get(j)).contains(neighbors.get(k)) &&
                                !adj.get(neighbors.get(k)).contains(neighbors.get(l)) &&
                                !adj.get(neighbors.get(l)).contains(neighbors.get(j))) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public Map<Integer, Integer> colorIntervalGraph(Graph graph) {
        Map<Integer, Integer> colors = new HashMap<>();
        if (!isIntervalGraph(graph)) {
            return colors;
        }

        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < graph.getVertexCount(); i++) {
            adj.add(new ArrayList<>());
        }
        for (ColEdge edge : graph.getEdges()) {
            adj.get(edge.u).add(edge.v);
            adj.get(edge.v).add(edge.u);
        }

        // Use greedy coloring for interval graphs
        boolean[] used = new boolean[graph.getVertexCount()];
        for (int v = 0; v < graph.getVertexCount(); v++) {
            Arrays.fill(used, false);
            
            // Mark colors used by neighbors
            for (int u : adj.get(v)) {
                if (colors.containsKey(u)) {
                    used[colors.get(u)] = true;
                }
            }
            
            // Find first unused color
            int color = 0;
            while (color < graph.getVertexCount() && used[color]) {
                color++;
            }
            colors.put(v, color);
        }

        // Calculate and print minimum colors needed
        int maxColor = colors.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        System.out.println("Minimum colors needed: " + (maxColor + 1));
        
        return colors;
    }

    public void testAlgorithm(Graph graph) {
        System.out.println("Testing graph with " + graph.getVertexCount() + " vertices and " + graph.getEdges().size() + " edges");
        
        boolean isInterval = isIntervalGraph(graph);
        System.out.println("Is interval graph: " + isInterval);
        
        Map<Integer, Integer> coloring = colorIntervalGraph(graph);
        if (!coloring.isEmpty()) {
            int chromaticNumber = coloring.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
            System.out.println("Chromatic number: " + chromaticNumber);
            // Print first few vertex colors for verification
            for (int v = 0; v < graph.getVertexCount(); v++) {
                System.out.println("Vertex " + v + " -> Color " + coloring.get(v));
            }
        }
        System.out.println();
    }
}