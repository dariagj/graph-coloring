import java.io.*;
import java.util.*;

		class ColEdge
		{
			int u;
			int v;
		}

		//instead of creating methods to calculate chromatic number and then passing inside the graph every time,
		//we can create a Graph object and then do graphObject.method()
		class Graph {
			int vertices;
			ArrayList<ArrayList<Integer>> adjacencyList;
			int upperBound; // To store upper bound from greedy coloring
		
			// Constructor to initialize graph with vertices and adjacency list
			public Graph(int v) {
				vertices = v;
				adjacencyList = new ArrayList<>(v + 1); // Create space for 1-based indexing
				for (int i = 0; i <= v; i++) {
					adjacencyList.add(new ArrayList<>());
				}
			}
		
			// Add an edge to the graph
			public void addEdge(int v, int w) {
				adjacencyList.get(v).add(w);
				adjacencyList.get(w).add(v);
			}
		
			// Helper method to check if it's safe to assign color 'c' to vertex 'v'
			private boolean isSafe(int v, int[] color, int c) {
				// Check all adjacent vertices
				for (int i : adjacencyList.get(v)) {
					if (color[i] == c) {
						return false; // If any adjacent vertex has the same color, return false
					}
				}
				return true;
			}
		
			// Recursive utility function to solve coloring problem using backtracking
			private boolean colorGraph(int v, int[] color, int maxColors) {
				// If all vertices are assigned a color, return true
				if (v == vertices + 1) { // Change the condition to vertices + 1
					return true;
				}
		
				// Try assigning each color from 0 to maxColors-1 to vertex 'v'
				for (int c = 0; c < maxColors; c++) {
					if (isSafe(v, color, c)) {
						color[v] = c; // Assign color c to vertex v
		
						// Recursively assign colors to the remaining vertices
						if (colorGraph(v + 1, color, maxColors)) {
							return true;
						}
		
						// If assigning color 'c' doesn't lead to a solution, backtrack
						color[v] = -1; // Reset the color assignment
					}
				}
		
				return false; // If no color can be assigned, return false
			}
		
			// Function to find the chromatic number using Branch and Bound (Exact)
			public int bruteForceExact() {
				// Initialize color array where color[i] holds the color assigned to vertex 'i'
				int[] color = new int[vertices + 1]; // Create space for 1-based indexing
				Arrays.fill(color, -1); // Initially, no vertices are colored
		
				// Start with the upper bound found from greedy algorithm
				upperBound = greedyUpperBound();
		
				// Now, try coloring the graph using a minimum number of colors
				for (int maxColors = 1; maxColors <= upperBound; maxColors++) {
					// Try to color the graph using 'maxColors'
					if (colorGraph(1, color, maxColors)) { // Start from vertex 1
						return maxColors; // Return the minimum number of colors required
					}
				}
		
				return upperBound; // Fallback in case no solution is found (this shouldn't happen)
			}
		
			// Simple Greedy Upper Bound to initialize the upper bound for Branch and Bound
			public int greedyUpperBound() {
				int[] result = new int[vertices + 1]; // Create space for 1-based indexing
				Arrays.fill(result, -1);
		
				result[1] = 0; // Assign the first color to the first vertex
		
				boolean[] available = new boolean[vertices + 1]; // Create space for 1-based indexing
		
				for (int u = 2; u <= vertices; u++) { // Start from vertex 2
					Arrays.fill(available, true);
		
					for (int adj : adjacencyList.get(u)) {
						if (result[adj] != -1) {
							available[result[adj]] = false;
						}
					}
		
					int cr;
					for (cr = 0; cr < vertices; cr++) {
						if (available[cr]) {
							break;
						}
					}
		
					result[u] = cr;
				}
		
				// The maximum color used + 1 is the upper bound
				return Arrays.stream(result).max().getAsInt() + 1;
			}
		}
		
public class ReadGraph
		{
		
		public final static boolean DEBUG = true;
		
		public final static String COMMENT = "//";
		
		public static void main( String args[] )
			{
			if( args.length < 1 )
				{
				System.out.println("Error! No filename specified.");
				System.exit(0);
				}

				
			String inputfile = args[0];
			
			boolean seen[] = null;
			
			//! n is the number of vertices in the graph
			int n = -1;
			
			//! m is the number of edges in the graph
			int m = -1;
			
			//! e will contain the edges of the graph
			ColEdge e[] = null;
			
			try 	{ 
			    	FileReader fr = new FileReader(inputfile);
			        BufferedReader br = new BufferedReader(fr);

			        String record = new String();
					
					//! THe first few lines of the file are allowed to be comments, staring with a // symbol.
					//! These comments are only allowed at the top of the file.
					
					//! -----------------------------------------
			        while ((record = br.readLine()) != null)
						{
						if( record.startsWith("//") ) continue;
						break; // Saw a line that did not start with a comment -- time to start reading the data in!
						}
	
					if( record.startsWith("VERTICES = ") )
						{
						n = Integer.parseInt( record.substring(11) );					
						if(DEBUG) System.out.println(COMMENT + " Number of vertices = "+n);
						}

					seen = new boolean[n+1];	
						
					record = br.readLine();
					
					if( record.startsWith("EDGES = ") )
						{
						m = Integer.parseInt( record.substring(8) );					
						if(DEBUG) System.out.println(COMMENT + " Expected number of edges = "+m);
						}

					e = new ColEdge[m];	
												
					for( int d=0; d<m; d++)
						{
						if(DEBUG) System.out.println(COMMENT + " Reading edge "+(d+1));
						record = br.readLine();
						String data[] = record.split(" ");
						if( data.length != 2 )
								{
								System.out.println("Error! Malformed edge line: "+record);
								System.exit(0);
								}
						e[d] = new ColEdge();
						
						e[d].u = Integer.parseInt(data[0]);
						e[d].v = Integer.parseInt(data[1]);

						seen[ e[d].u ] = true;
						seen[ e[d].v ] = true;
						
						if(DEBUG) System.out.println(COMMENT + " Edge: "+ e[d].u +" "+e[d].v);
				
						}
									
					String surplus = br.readLine();
					if( surplus != null )
						{
						if( surplus.length() >= 2 ) if(DEBUG) System.out.println(COMMENT + " Warning: there appeared to be data in your file after the last edge: '"+surplus+"'");						
						}
					
					}
			catch (IOException ex)
				{ 
		        // catch possible io errors from readLine()
			    System.out.println("Error! Problem reading file "+inputfile);
				System.exit(0);
				}

			for( int x=1; x<=n; x++ )
				{
				if( seen[x] == false )
					{
					if(DEBUG) System.out.println(COMMENT + " Warning: vertex "+x+" didn't appear in any edge : it will be considered a disconnected vertex on its own.");
					}
				}

			//! At this point e[0] will be the first edge, with e[0].u referring to one endpoint and e[0].v to the other
			//! e[1] will be the second edge...
			//! (and so on)
			//! e[m-1] will be the last edge
			//! 
			//! there will be n vertices in the graph, numbered 1 to n

			//! INSERT YOUR CODE HERE!

			//Created an empty adjacency list to store the graph 
			ArrayList<ArrayList<Integer>> adjList = new ArrayList<ArrayList<Integer>>(n+1);
			//For every vertex we initialize an empty arraylist
            for(int i = 0 ; i < n + 1; i++) {
                ArrayList<Integer> temp = new ArrayList<Integer>();
                adjList.add(temp);
            }
			//For every vertex we add the number of the vertex to which it is connected to
			//e(1,2) means vertex 1 is connected to vertex 2 
			//so to the arraylist with vertex1 connection, would be added number 2
            for(int i = 0; i < m; i++) {
                adjList.get(e[i].u).add(e[i].v);
                adjList.get(e[i].v).add(e[i].u);
            }
			//printing the adjacency list with connections 
            for(int i = 0; i < n+1; i++) {
                System.out.print(adjList.get(i) + " ");
            }
			System.out.println();

			//read line 10 comment
			Graph graph = new Graph(n);
			graph.adjacencyList = adjList;
			System.out.println("The chromatic number  is " + graph.bruteForceExact());
			System.out.println("The upper bound chromatic number is " + graph.greedyUpperBound());

		}

}
