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
			int upperBound; // This will keep track of the best solution found
		
			// Constructor to initialize graph with vertices and adjacency list
			public Graph(int v) {
				vertices = v;
				adjacencyList = new ArrayList<>(v + 1);
				for (int i = 0; i <= v; i++) {
					adjacencyList.add(new ArrayList<>());
				}
				upperBound = v; // Set upper bound to the number of vertices (worst case)
			}
		
			// Function to add an edge to the graph (used for manual testing)
			public void addEdge(int u, int v) {
				adjacencyList.get(u).add(v);
				adjacencyList.get(v).add(u); // Since the graph is undirected
			}
		
			public int bruteForceExact() {
				int[] colors = new int[vertices + 1]; // Store color for each vertex (1-based index)
				// Start the Branch and Bound process
				branchAndBound(colors, 1, 0); // Start from vertex 0 with 1 color
				return upperBound; // Return the best found chromatic number
			}
		
			// Recursive function to perform Branch and Bound coloring
			private void branchAndBound(int[] colors, int maxColors, int vertex) {
				if (vertex == vertices) {
					// We've reached a complete coloring; update upperBound if the solution is better
					upperBound = Math.min(upperBound, maxColors);
					return;
				}
		
				// Try coloring the current vertex with all colors from 1 to maxColors + 1
				for (int color = 1; color <= maxColors + 1; color++) {
					if (isSafeToColor(colors, vertex, color)) {
						colors[vertex] = color;
		
						// If the number of colors used is less than the upper bound, continue searching
						if (maxColors + 1 < upperBound) {
							branchAndBound(colors, Math.max(maxColors, color), vertex + 1);
						}
		
						// Backtrack
						colors[vertex] = 0;
					}
				}
			}
		
			// Check if it's safe to color the current vertex with a given color
			private boolean isSafeToColor(int[] colors, int vertex, int color) {
				for (int adjacent : adjacencyList.get(vertex)) {
					if (colors[adjacent] == color) {
						return false; // Adjacent vertex has the same color
					}
				}
				return true;
			}
		
			private boolean isValidColoring(int[] colors) {
				// Check adjacency list to ensure no adjacent vertices have the same color
				for (int u = 1; u <= vertices; u++) {
					for (int v : adjacencyList.get(u)) {
						if (colors[u] == colors[v]) {
							return false;
						}
					}
				}
				return true;
			}
		
			public int greedyUpperBound() {
				// Implement this as needed, currently just a placeholder
				return 0;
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
