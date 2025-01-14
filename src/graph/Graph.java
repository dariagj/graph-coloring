package graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.Timer;


public class Graph {
    private int vertexCount;
    private ArrayList<ColEdge> colEdges;
	// private ArrayList<Edge> edges;
    private int edgeCount;
    private ArrayList<ArrayList<Integer>> adjacencyList;
    private ReadGraphTimer timer;
    private int chromaticNumber = Integer.MAX_VALUE;
	public int currentNodeNumber;
	public String chromaticAlgoUsed = "Backtracking";
	private List<Node> nodes;
	Queue<Integer> queue = new LinkedList<>();

	//for DSatur
	private int[] colors;
    private int[] saturationDegree;
    private int[] degrees; 
    private boolean[] colored;
	
	public Graph(int vertexCount, int edgeCount) {
		this.vertexCount = vertexCount;
		this.edgeCount = edgeCount;
		currentNodeNumber = 1;
		// timer = new ReadGraphTimer();
		this.colEdges = new ArrayList<>();
		// this.edges = new ArrayList<>();
		this.adjacencyList = new ArrayList<>();
		for (int i = 0 ; i < vertexCount + 1; i++) {
			this.adjacencyList.add(new ArrayList<Integer>());
		}
		this.colors = new int[vertexCount + 1];
        this.saturationDegree = new int[vertexCount + 1];
        this.degrees = new int[vertexCount + 1];
		this.colored = new boolean[vertexCount + 1];
		initializeNodes();
	}

		// Initialize the nodes list
	private void initializeNodes() {
		nodes = new ArrayList<>();
		for (int i = 1; i <= vertexCount; i++) {
			nodes.add(new Node(i)); // Assuming Node constructor takes an ID
		}
	}

	public int getChromaticNumber() {
		return chromaticNumber;
	}
	public void resetChromaticNumber() {
		chromaticNumber = Integer.MAX_VALUE;;;;;;;;;;
	}

	// Generate a random connected graph with the specified number of edges
	public void generateRandomConnectedGraph() {
		Random rand = new Random();

		// Step 1: Create a spanning tree to ensure the graph is connected
		for (int i = 2; i <= vertexCount; i++) {
			int parent = rand.nextInt(i-1) + 1;
			addEdge(parent, i);
		}

		// Step 2: Add random edges until the desired number of edges is reached
		while (colEdges.size() < edgeCount) {
			int v1 = rand.nextInt(vertexCount) + 1;
			int v2 = rand.nextInt(vertexCount) + 1;

			if (v1 != v2 && !edgeExists(v1, v2)) {
				addEdge(v1, v2);
			}
		}
		System.out.println(adjacencyList);
	}

	public boolean isTimerRunning() {
		return timer.isRunning;
	}

	// Check if an edge already exists between two vertices
	private boolean edgeExists(int u, int v) {
		for (ColEdge edge : colEdges) {
			if ((edge.u == u && edge.v == v) || (edge.u == v && edge.v == u)) {
				return true;
			}
		}
		return false;
	}

	public int getVertexCount() {
		return vertexCount;
	}

	public List<ColEdge> getColEdges() {
		return colEdges;
	}
	
	// public List<Edge> getEdges() {
	// 	return edges;
	// }

	// public void setEdges(ArrayList<Edge> edges) {
	// 	this.edges = edges;
	// }

	public void backtrackingExact() {
		//create an array for colors
		int[] colors = new int[vertexCount + 1];
		int i = 0;
		// for (ArrayList<Integer> vertex : adjacencyList) 
		// 	System.out.println(i++ + ": "  + vertex);
		
		BnB(colors, 1, 1); //start from vertex 1 with 1 color
	}

	private void BnB(int[] colors, int currentHighestColor, int vertex) {
		//stop execution if over time limit
		// if (timer.getSecondsElapsed() >= timer.TIME_LIMIT) {
		// 	timer.stop();
		// 	timer.isRunning = false;
		// 	return;
		// }
		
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

	public void DSatur() {
		int currentMaxColor = -1;
	        // Initialize the list of vertices
			if(vertexCount == 1) {chromaticNumber = 1; return;}
			List<Integer> vertices = new ArrayList<>();
			for (int i = 1; i <= vertexCount; i++) {
				vertices.add(i);
			}
	
			// Sort vertices by degree (highest first)
			vertices.sort((a, b) -> Integer.compare(degrees[b], degrees[a]));
	
			while (!vertices.isEmpty()) {
				// Find the vertex with the highest saturation degree (or highest degree in case of a tie)
				int maxSatVertex = vertices.get(0);
				for (int v : vertices) {
					if (isHigherPriority(v, maxSatVertex)) {
						maxSatVertex = v;
					}
				}
	
				// Assign the smallest available color to the selected vertex
				int color = getSmallestAvailableColor(maxSatVertex);
				colors[maxSatVertex] = color;
				currentMaxColor = Math.max(currentMaxColor, color);
				colored[maxSatVertex] = true;
	
				// Remove the colored vertex from the list
				vertices.remove((Integer) maxSatVertex);
	
				// Update the saturation degree of its neighbors
				for (int neighbor : adjacencyList.get(maxSatVertex)) {
					if (!colored[neighbor]) {
						saturationDegree[neighbor]++;
					}
				}
			}
			chromaticNumber = Math.min(chromaticNumber, currentMaxColor + 1);
		}
	
		private boolean isHigherPriority(int v1, int v2) {
			// Check saturation degree first, then degree in case of a tie
			if (saturationDegree[v1] != saturationDegree[v2]) {
				return saturationDegree[v1] > saturationDegree[v2];
			}
			return degrees[v1] > degrees[v2];
		}
	
		private int getSmallestAvailableColor(int vertex) {
			boolean[] usedColors = new boolean[vertexCount + 1];
			for (int neighbor : adjacencyList.get(vertex)) {
				if (colors[neighbor] != -1) {
					usedColors[colors[neighbor]] = true;
				}
			}
	
			for (int color = 0; color <= vertexCount; color++) {
				if (!usedColors[color]) {
					return color;
				}
			}
			return -1; // Should never happen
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

	public void greedyUpperBound() {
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
		chromaticNumber = upperBound + 1;
	}
	
	//Detect if the graph is bipartite and save the chromatic number.
	public boolean isBipartite() {
		int[] colors = new int[vertexCount + 1]; // Colors array for checking
		Arrays.fill(colors, -1); // Initialize all vertices as uncolored (-1)

		// Perform BFS to check bipartiteness
		
		for (int start = 1; start <= vertexCount; start++) {
			if (colors[start] == -1) { // Start BFS for each connected component
				queue.add(start);
				colors[start] = 0; // Assign the first color (0)
				while (!queue.isEmpty()) {
					int node = queue.poll();
					for (int neighbor : adjacencyList.get(node)) {
						if (colors[neighbor] == -1) {
							colors[neighbor] = 1 - colors[node]; // Assign opposite color
							queue.add(neighbor);
						} else if (colors[neighbor] == colors[node]) {
							queue.clear();
							// If a neighbor has the same color, the graph is not bipartite
							return false;
						}
					}
				}
			}
		}

		// If the graph is bipartite, set chromatic number to 2
		chromaticNumber = 2;
		return true;
	}

	// Method to calculate chromatic number for a tree.
	boolean isTree() {
		Set<Integer> visited = new HashSet<>();

		// Check for cycles using DFS
		if (hasCycle(1, -1, visited)) {
			return false; // Contains a cycle, so not a tree
		}
		
		chromaticNumber = 2;
		
		// Check if all vertices are visited (graph is connected)
		return visited.size() == vertexCount;
	}

	// DFS to detect cycles in the graph.
	private boolean hasCycle(int current, int parent, Set<Integer> visited) {
		visited.add(current);

		for (int neighbor : adjacencyList.get(current)) {
			if (!visited.contains(neighbor)) {
				if (hasCycle(neighbor, current, visited)) {
					return true; // Cycle found
				}
			} else if (neighbor != parent) {
				return true; // Back edge found
			}
		}

		return false;
	}

	public boolean isPlanar() {
        if (vertexCount < 3) {
            chromaticNumber = vertexCount == 2 ? 2 : 1;
            return true;
        }

        // Step 1: Identify connected components
		List<Set<Integer>> components = getConnectedComponents();

		// Step 2: Check planarity for each component
		boolean allPlanar = true;
		for (Set<Integer> component : components) {
			int componentVertices = component.size();
			int componentEdges = 0;

			// Calculate the number of edges in this component
			for (int vertex : component) {
				componentEdges += adjacencyList.get(vertex).size();
			}
			componentEdges /= 2; // Each edge is counted twice in adjacency list

			// Check planarity condition: e <= 3v - 6
			if (componentEdges > 3 * componentVertices - 6) {
				allPlanar = false;
				break;
			}
		}

		// Step 3: If all components are planar, calculate planar chromatic number
		if (allPlanar) {
			calculatePlanarChromaticNumber();
		}

		return allPlanar;
	}

	private void calculatePlanarChromaticNumber() {
		chromaticNumber = 0; // Reset chromatic number

		int[] colors = new int[vertexCount];
		Arrays.fill(colors, -1);

		// Use degree-based vertex ordering
		List<Integer> vertices = new ArrayList<>();
		for (int i = 0; i < vertexCount; i++) {
			vertices.add(i);
		}

		// Sort vertices by degree (highest degree first)
		vertices.sort((v1, v2) -> 
			adjacencyList.get(v2).size() - adjacencyList.get(v1).size());

		// Color vertices
		for (int vertex : vertices) {
			boolean[] usedColors = new boolean[vertexCount + 1];

			// Mark used colors
			for (int adj : adjacencyList.get(vertex)) {
				if (colors[adj] != -1) {
					usedColors[colors[adj]] = true;
				}
			}

			// Assign smallest available color
			int color = 1;
			while (color <= vertexCount && usedColors[color]) {
				color++;
			}
			colors[vertex] = color;
			chromaticNumber = Math.max(chromaticNumber, color);
		}
	}

	private List<Set<Integer>> getConnectedComponents() {
		List<Set<Integer>> components = new ArrayList<>();
		boolean[] visited = new boolean[vertexCount]; // 0-based indexing

		for (int v = 0; v < vertexCount; v++) {
			if (!visited[v]) {
				Set<Integer> component = new HashSet<>();
				dfs(v, visited, component);
				components.add(component);
			}
		}
		return components;
	}

	private void dfs(int vertex, boolean[] visited, Set<Integer> component) {
		visited[vertex] = true;
		component.add(vertex);
		for (int neighbor : adjacencyList.get(vertex)) {
			if (!visited[neighbor]) {
				dfs(neighbor, visited, component);
			}
		}
	}

	// Determines the chromatic number by first checking if the graph is a special edge case.
	public void calculateChromaticNumber() {
		if (vertexCount == 1) {chromaticNumber = 1; chromaticAlgoUsed = "Common sense"; return;}
		if (isTree()){
			chromaticAlgoUsed = "Tree";
			System.out.println("The graph is a tree. The chromatic number is " + getChromaticNumber());
        } else if (isBipartite()) {
			chromaticAlgoUsed = "Bipartite";
            System.out.println("The graph is bipartite. The chromatic number is " + getChromaticNumber());
		} else if (isPlanar()){
			chromaticAlgoUsed = "Planar";
			System.out.println("The graph is planar. The chromatic number is " + getChromaticNumber());
		} else if (isPerfectGraph()){
			chromaticAlgoUsed = "Perfect";
			System.out.println("The graph is a perfect graph. The chromatic number is " + getChromaticNumber());
		} else {
            // If not edge case graph, calculate using backtracking or another method
            backtrackingExact();
			//if backtracking took too long
			// if(!timer.isRunning) {
			// 	greedyUpperBound();
			// 	chromaticAlgoUsed = "Greedy";
			// 	System.out.println("The graph is not a special case graph. The chromatic number (Greedy) is " + chromaticNumber);
			// 	return;
			// }
            System.out.println("The graph is not a special case graph. The chromatic number (Backtracking) is " + chromaticNumber);
        }
    }

	// Calculate the lower bound of the chromatic number based on the maximum clique size
public void calculateLowerBound() {
    int maxCliqueSize = 0;

    // Try all subsets of vertices to find the largest clique
    for (int i = 0; i < (1 << vertexCount); i++) {
        List<Integer> subset = new ArrayList<>();
        for (int j = 0; j < vertexCount; j++) {
            if ((i & (1 << j)) != 0) {
                subset.add(j + 1); // Adjusting for 1-based indexing of vertices
            }
        }

        // Check if the current subset forms a clique
        if (isClique(subset)) {
            maxCliqueSize = Math.max(maxCliqueSize, subset.size());
        }
    }

    chromaticNumber = maxCliqueSize; // The size of the largest clique is the lower bound
}

// Helper method to check if a given subset of vertices forms a clique
private boolean isClique(List<Integer> subset) {
    for (int i = 0; i < subset.size(); i++) {
        for (int j = i + 1; j < subset.size(); j++) {
            int u = subset.get(i);
            int v = subset.get(j);
            if (!adjacencyList.get(u).contains(v)) {
                return false; // If any two vertices are not connected, it's not a clique
            }
        }
    }
    return true;
}
	
	public List<Graph> getInducedSubgraphs(List<Node> nodes) {
		List<Graph> inducedSubgraphs = new ArrayList<>();
		
		// Create a new graph (subgraph) with the number of nodes and 0 edges (since edges are added later)
		Graph subgraph = new Graph(nodes.size(), 0); // Adjusted to match the constructor (vertexCount, edgeCount)
		
		// Add the nodes to the subgraph
		for (Node node : nodes) {
			subgraph.addNode(node); // Add node to subgraph
		}
		
		// Add edges between nodes that are present in both the original graph and the given set of nodes
		for (Node node : nodes) {
			for (Node neighbor : node.getAdjacents()) {
				// Add edge if the neighbor is also in the induced subgraph
				if (nodes.contains(neighbor)) {
					subgraph.addEdge(node.getId(), neighbor.getId()); // Add the edge in subgraph
				}
			}
		}
		
		// Add the induced subgraph to the list of subgraphs
		inducedSubgraphs.add(subgraph);
		
		return inducedSubgraphs;
	}	
	
	// Add a new node to the graph
	public void addNode(Node node) {
		nodes.add(node);
		adjacencyList.add(new ArrayList<>());
		vertexCount++;
	}
	
	// Add an edge to the graph
	public void addEdge(int u, int v) {
		if (u <= vertexCount && v <= vertexCount && u != v) {
			adjacencyList.get(u).add(v);
			adjacencyList.get(v).add(u);
			colEdges.add(new ColEdge(u, v));
		}
	}	

	// Method to get the clique number of a subgraph
	public int getCliqueNumber(Graph subgraph) {
		int maxCliqueSize = 0;
		List<Node> nodes = subgraph.getNodes();  // Assuming a method to get nodes from the graph

		// Try all subsets of the nodes and check for complete subgraphs (cliques)
		for (int i = 0; i < (1 << nodes.size()); i++) {
			List<Node> potentialClique = new ArrayList<>();
			for (int j = 0; j < nodes.size(); j++) {
				if ((i & (1 << j)) != 0) {
					potentialClique.add(nodes.get(j));
				}
			}

			// Check if this subset forms a clique (all nodes are adjacent to each other)
			boolean isClique = true;
			for (int u = 0; u < potentialClique.size(); u++) {
				for (int v = u + 1; v < potentialClique.size(); v++) {
					Node nodeU = potentialClique.get(u);
					Node nodeV = potentialClique.get(v);
					if (!nodeU.getAdjacents().contains(nodeV)) {
						isClique = false;
						break;
					}
				}
				if (!isClique) break;
			}

			if (isClique) {
				maxCliqueSize = Math.max(maxCliqueSize, potentialClique.size());
			}
		}
		return maxCliqueSize;
	}

	// Main method to check if the graph is perfect
	public boolean isPerfectGraph() {
		List<Graph> subgraphs = getInducedSubgraphs(nodes);  // Get all induced subgraphs

		// For each induced subgraph, check if chromatic number equals clique number
		for (Graph subgraph : subgraphs) {
			subgraph.backtrackingExact();
			int cliqueNumber = getCliqueNumber(subgraph);

			if (chromaticNumber != cliqueNumber) {
				return false;  // If any subgraph fails, the graph is not perfect
			}

			// Check for odd cycles
			if (containsOddCycle(subgraph)) {
				return false;  // If an odd cycle is detected, it's not a perfect graph
			}
		}

		return true;  // All checks passed, the graph is perfect
	}

	// Method to detect if a graph contains an odd cycle
	public boolean containsOddCycle(Graph graph) {
		int[] colors = new int[graph.getVertexCount() + 1]; // Array to store colors for each vertex
		Arrays.fill(colors, -1); // -1 indicates that the vertex is uncolored

		// BFS for each unvisited vertex
		for (int start = 1; start <= graph.getVertexCount(); start++) {
			if (colors[start] == -1) {
				if (bfsCheckOddCycle(graph, start, colors)) {
					return true; // Odd cycle detected
				}
			}
		}

		return false; // No odd cycle detected
	}

	// Helper BFS method to check for odd cycle
	private boolean bfsCheckOddCycle(Graph graph, int start, int[] colors) {
		Queue<Integer> queue = new LinkedList<>();
		queue.add(start);
		colors[start] = 0; // Assign color 0 to the starting node

		while (!queue.isEmpty()) {
			int node = queue.poll();
			for (int neighbor : graph.adjacencyList.get(node)) {
				if (colors[neighbor] == -1) {
					// Assign alternate color to the neighbor
					colors[neighbor] = 1 - colors[node];
					queue.add(neighbor);
				} else if (colors[neighbor] == colors[node]) {
					// If neighbor has the same color, an odd cycle is found
					return true;
				}
			}
		}
		return false; // No odd cycle in this component
	}

	public List<Node> getNodes() {
		List<Node> nodes = new ArrayList<>();
		// Assuming nodes are created/added during graph creation and are accessible
		// You need to populate this list with nodes of your graph.
		for (int i = 1; i <= vertexCount; i++) {
			nodes.add(new Node(i));  // Assuming Node constructor takes an id
		}
		return nodes;
	}

	// Add this method in your Graph class to get the adjacency list
	public ArrayList<ArrayList<Integer>> getAdjacencyList() {
		return adjacencyList;
	}

}