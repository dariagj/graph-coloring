package graph;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class Graph {
    private int vertexCount;
    private ArrayList<ColEdge> edges;
    private int edgeCount;
    private ArrayList<ArrayList<Integer>> adjacencyList;
    private ReadGraphTimer timer;
    private int chromaticNumber = Integer.MAX_VALUE;
	public int currentNodeNumber;


    public Graph(int vertexCount, int edgeCount) {
        this.vertexCount = vertexCount;
        this.edgeCount = edgeCount;
		currentNodeNumber = 1;
		timer = new ReadGraphTimer();
        this.edges = new ArrayList<>();
        this.adjacencyList = new ArrayList<>();
        for (int i = 0 ; i < vertexCount + 1; i++) {
			this.adjacencyList.add(new ArrayList<Integer>());
		}
    }
    public void addEdge(int u, int v) {
        adjacencyList.get(u).add(v);
        adjacencyList.get(v).add(u);
        edges.add(new ColEdge(u, v));
    }

	public int getChromaticNumber() {
		return chromaticNumber;
	}

    // Generate a random connected graph with the specified number of edges
    public void generateRandomConnectedGraph() {
        Random rand = new Random();

        // Step 1: Create a spanning tree to ensure the graph is connected
        for (int i = 2; i < vertexCount; i++) {
            int parent = rand.nextInt(i-1) + 1;
            addEdge(parent, i);
        }

        // Step 2: Add random edges until the desired number of edges is reached
        while (edges.size() < edgeCount) {
            int v1 = rand.nextInt(vertexCount) + 1;
            int v2 = rand.nextInt(vertexCount) + 1;

            if (v1 != v2 && !edgeExists(v1, v2)) {
                addEdge(v1, v2);
            }
        }
    }

    public boolean isTimerRunning() {
        return timer.isRunning;
    }
    // Check if an edge already exists between two vertices
    private boolean edgeExists(int u, int v) {
        for (ColEdge edge : edges) {
            if ((edge.u == u && edge.v == v) || (edge.u == v && edge.v == u)) {
                return true;
            }
        }
        return false;
    }

    public int getVertexCount() {
        return vertexCount;
    }

    public List<ColEdge> getEdges() {
        return edges;
    }
    public int backtrackingExact() {
		//create an array for colors
		int[] colors = new int[vertexCount + 1];
		timer.start();
		int i = 0;
		// for(ArrayList<Integer> vertex : adjacencyList) 
		// 	System.out.println(i++ + ": "  + vertex);
		
		BnB(colors, 1, 1); //start from vertex 1 with 1 color
		return chromaticNumber; //return the best found chromatic number
	}

	
	private void BnB(int[] colors, int currentHighestColor, int vertex) {
		//stop execution if over time limit
		if(timer.getSecondsElapsed() >= timer.TIME_LIMIT) {
            timer.stop();
            timer.isRunning = false;
			return;
		}
		//if it's the last vertex, we've reached a complete coloring
		//so update exactNumber if the solution is better
		if (vertex == vertexCount+1) {
			// System.out.println("Complete coloring: " + Arrays.toString(colors));
			chromaticNumber = Math.min(chromaticNumber, currentHighestColor);
			return;
		}

		//try coloring the current vertex with all colors from 1 to current highest color + 1
		for (int color = 1; color <= currentHighestColor + 1; color++) {
			// System.out.println("Processing vertex: " + vertex + " with colors: " + Arrays.toString(colors));
			// System.out.println(color);
			if (checkNeighbours(colors, vertex, color)) {
				colors[vertex] = color;

				//if the number of colors used is less than the chromatic number so far, continue searching
				if (currentHighestColor + 1 < chromaticNumber) {
					BnB(colors, Math.max(currentHighestColor, color), vertex + 1);
				}

				//de-color our current vertex and try coloring a different vertex,
				//that way we try every optimal variation
				colors[vertex] = 0;
			}
		}
	}

	//check if the neighbouring vertex's color is not the same as a given color
	private boolean checkNeighbours(int[] colors, int vertex, int color) {
		for (int neighbour : adjacencyList.get(vertex)) {
			if (colors[neighbour] == color) {
				return false; //adjacent vertex has the same color
			}
		}
		return true;
	}

	//WIP
	//to calculate lower bound, we take degree of a highest degree vertex in a graph + 1
	//because if a graph has a vertex with n connections,
	//there needs to be all different colors for each vertex  
	//+ 1 for the vertex itself to which they are connected to
	// public int getLowerBound() {
	// 	int maxDegree = 0;
	// 	for (int i = 1; i < vertexCount; i++) 
	// 		maxDegree = Math.max(maxDegree, adjacencyList.get(i).size());
			
	// 	return maxDegree + 1;
	// }

	public int greedyUpperBound() {
		ArrayList<Integer> color = new ArrayList<>(vertexCount);
		for (int i = 0; i < vertexCount; i++) {
			color.add(-1);  // Add -1 for each vertex
		} // Initialize all vertices as uncolored (-1)

		// Boolean array to check if color is available
		ArrayList<Boolean> available = new ArrayList<>(vertexCount);
		for (int i = 0; i < vertexCount; i++) {
			available.add(true);  // Initialize all colors as available
		}

		// Assign the first color to the first vertex
		color.set(0, 0);

		// Iterate through the remaining vertices
		for (int u = 1; u < vertexCount; u++) {
			// Mark colors of adjacent vertices as unavailable
			if (u >= adjacencyList.size()) {
				//System.out.println("Error: vertex index out of bounds for u = " + u);
				continue;  // Skip this iteration if out of bounds
			}
			Collections.fill(available, true);

			for (int neighbor : adjacencyList.get(u)) {
				if (neighbor >= color.size()) {
					//System.out.println("Error: Neighbor index out of bounds for neighbor = " + neighbor);
					continue;
				}

				if (color.get(neighbor) != -1) {
					available.set(color.get(neighbor), false);
				}
			}

			// Find the first available color
			int firstColor;
			for (firstColor = 0; firstColor < vertexCount; firstColor++) {
				if (available.get(firstColor)) {
					break;
				}
			}

			color.set(u, firstColor); // Assign the color
		}

		// The maximum color assigned + 1 is the upper bound for chromatic number
		int upperBound = 0;
		for (int i = 0; i < vertexCount; i++) {
			upperBound = Math.max(upperBound, color.get(i));
		}
		return upperBound + 1; // Since colors start from 0
	}
	public static boolean isBipartiteAndColor(int[][] graph, int[] colors) {
        // Queue for BFS traversal
        Queue<Integer> queue = new LinkedList<>();
        
        // Initialize all vertices as uncolored (-1)
        Arrays.fill(colors, -1);
        
        // Iterate through all nodes to handle disconnected graphs
        for (int start = 0; start < graph.length; start++) {
            if (colors[start] == -1) { // If the node is uncolored
                queue.add(start);
                colors[start] = 0; // Assign the first color (0)

                // BFS
                while (!queue.isEmpty()) {
                    int node = queue.poll();

                    // Iterate over neighbors
                    for (int neighbor : graph[node]) {
                        if (colors[neighbor] == -1) {
                            // Assign the opposite color to the neighbor
                            colors[neighbor] = 1 - colors[node];
                            queue.add(neighbor);
                        } else if (colors[neighbor] == colors[node]) {
                            // If a neighbor has the same color, the graph is not bipartite
                            return false;
                        }
                    }
                }
            }
        }
        return true; // The graph is bipartite and successfully colored
    }

    // Visualization (optional): Create a JavaFX application to display the graph
    public static void visualizeGraph(int[][] graph, int[] colors) {
        // This part of the code can be extended to visualize the graph using JavaFX
        // For example: render nodes as circles and edges as lines, with nodes colored based on the `colors` array
        System.out.println("Visualization not implemented. Use JavaFX to show nodes and edges.");
    }

    public static void main(String[] args) {
        // Example: Adjacency list representation of a bipartite graph
        int[][] graph = {
            {1, 3}, // Neighbors of vertex 0
            {0, 2}, // Neighbors of vertex 1
            {1, 3}, // Neighbors of vertex 2
            {0, 2}  // Neighbors of vertex 3
        };

        int[] colors = new int[graph.length]; // Array to store colors for each vertex

        // Check if the graph is bipartite and color it
        if (isBipartiteAndColor(graph, colors)) {
            System.out.println("The graph is bipartite. Colors assigned to vertices:");
            for (int i = 0; i < colors.length; i++) {
                System.out.println("Vertex " + i + ": Color " + colors[i]);
            }
        } else {
            System.out.println("The graph is not bipartite.");
        }

        // Call visualization function if needed
        // visualizeGraph(graph, colors);
    }
}
