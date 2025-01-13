import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;
import java.util.*;

class Graph {
    private int vertexCount;
    private ArrayList<ColEdge> edges;
    private int edgeCount;
    private ArrayList<ArrayList<Integer>> adjacencyList;
    public ReadGraphTimer timer;
    private int chromaticNumber;

    public Graph(int vertexCount, int edgeCount) {
        this.vertexCount = vertexCount;
        this.edgeCount = edgeCount;
        this.edges = new ArrayList<>();
        this.adjacencyList = new ArrayList<>();
        for (int i = 0; i < vertexCount; i++) {  // Changed to start from 0
            this.adjacencyList.add(new ArrayList<Integer>());
        }
        this.timer = new ReadGraphTimer();
    }

    public void addEdge(int u, int v) {
        adjacencyList.get(u).add(v);
        adjacencyList.get(v).add(u);
        edges.add(new ColEdge(u, v));
    }

    public void generateRandomConnectedGraph() {
        Random rand = new Random();

        // Create a spanning tree
        for (int i = 1; i < vertexCount; i++) {
            int parent = rand.nextInt(i);
            addEdge(parent, i);
        }

        // Add remaining random edges
        while (edges.size() < edgeCount) {
            int v1 = rand.nextInt(vertexCount);
            int v2 = rand.nextInt(vertexCount);

            if (v1 != v2 && !edgeExists(v1, v2)) {
                addEdge(v1, v2);
            }
        }
    }

    public boolean edgeExists(int u, int v) {
        for (ColEdge edge : edges) {
            if ((edge.u == u && edge.v == v) || (edge.u == v && edge.v == u)) {
                return true;
            }
        }
        return false;
    }

    public boolean isTimerRunning() {
        return timer.isRunning;
    }

    public int getVertexCount() {
        return vertexCount;
    }

    public List<ColEdge> getEdges() {
        return edges;
    }

    public int backtrackingExact() {
        int[] colors = new int[vertexCount];  // Changed size to vertexCount
        chromaticNumber = vertexCount;
        timer.start();
        BnB(colors, 1, 0);  // Start from vertex 0
        return chromaticNumber;
    }

    private void BnB(int[] colors, int currentHighestColor, int vertex) {
        if (timer.secondsElapsed >= timer.TIME_LIMIT) {
            timer.stop();
            timer.isRunning = false;
            return;
        }

        if (vertex == vertexCount - 1) {  // Changed condition
            chromaticNumber = Math.min(chromaticNumber, currentHighestColor);
            return;
        }

        for (int color = 1; color <= currentHighestColor + 1; color++) {
            if (checkNeighbours(colors, vertex, color)) {
                colors[vertex] = color;
                if (currentHighestColor + 1 < chromaticNumber) {
                    BnB(colors, Math.max(currentHighestColor, color), vertex + 1);
                }
                colors[vertex] = 0;
            }
        }
    }

    private boolean checkNeighbours(int[] colors, int vertex, int color) {
        for (int neighbour : adjacencyList.get(vertex)) {
            if (colors[neighbour] == color) {
                return false;
            }
        }
        return true;
    }

    public int greedyUpperBound() {
        ArrayList<Integer> color = new ArrayList<>(vertexCount);
        for (int i = 0; i < vertexCount; i++) {
            color.add(-1);
        }

        ArrayList<Boolean> available = new ArrayList<>(vertexCount);
        for (int i = 0; i < vertexCount; i++) {
            available.add(true);
        }

        color.set(0, 0);

        for (int u = 1; u < vertexCount; u++) {
            if (u >= adjacencyList.size()) {
                continue;
            }
            Collections.fill(available, true);

            for (int neighbor : adjacencyList.get(u)) {
                if (neighbor >= color.size()) {
                    continue;
                }
                if (color.get(neighbor) != -1) {
                    available.set(color.get(neighbor), false);
                }
            }

            int firstColor;
            for (firstColor = 0; firstColor < vertexCount; firstColor++) {
                if (available.get(firstColor)) {
                    break;
                }
            }

            color.set(u, firstColor);
        }

        int upperBound = 0;
        for (int i = 0; i < vertexCount; i++) {
            upperBound = Math.max(upperBound, color.get(i));
        }
        return upperBound + 1;
    }

    public void testBacktrackingVsBruteforce() {
        long startTime, endTime;
        
        startTime = System.nanoTime();
        int bruteforceColors = bruteforceColoring();
        endTime = System.nanoTime();
        System.out.println("\nBrute Force:");
        System.out.println("Colors used: " + bruteforceColors);
        System.out.println("Time taken: " + (endTime - startTime)/1000000.0 + " ms");
        
        startTime = System.nanoTime();
        int backtrackColors = backtrackingExact();
        endTime = System.nanoTime();
        System.out.println("\nBacktracking:");
        System.out.println("Colors used: " + backtrackColors);
        System.out.println("Time taken: " + (endTime - startTime)/1000000.0 + " ms");
    }
    
    private int bruteforceColoring() {
        int[] colors = new int[vertexCount];
        return bruteforceRecursive(colors, 0);
    }
    
    private int bruteforceRecursive(int[] colors, int vertex) {
        if (vertex == vertexCount) {
            return getMaxColor(colors);
        }
        
        int minColors = vertexCount;
        for (int color = 1; color <= vertexCount; color++) {
            colors[vertex] = color;
            if (isValidColoring(colors, vertex)) {
                int result = bruteforceRecursive(colors, vertex + 1);
                minColors = Math.min(minColors, result);
            }
            colors[vertex] = 0;
        }
        return minColors;
    }
    
    private boolean isValidColoring(int[] colors, int vertex) {
        for (int adj : adjacencyList.get(vertex)) {
            if (colors[adj] == colors[vertex]) {
                return false;
            }
        }
        return true;
    }
    
    private int getMaxColor(int[] colors) {
        int maxColor = 0;
        for (int i = 0; i < vertexCount; i++) {
            maxColor = Math.max(maxColor, colors[i]);
        }
        return maxColor;
    }
}