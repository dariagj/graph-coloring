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
			int chromaticNumber; // This will keep track of the best solution we found
			long startTime; //keep track of start time
			final long TIME_LIMIT = 10000; //backtracking algorithm time limit in ms

			//constructor to initialize graph with vertices and adjacency list
			public Graph(int v) {
				vertices = v;
				chromaticNumber = v; //set the chromatic number to the number of vertices (worst case)
			}
		
			public int backtrackingExact() {
				//create an array for colors
				int[] colors = new int[vertices + 1];
				startTime = System.currentTimeMillis();
				BnB(colors, 1, 1); //start from vertex 1 with 1 color
				return chromaticNumber; //return the best found chromatic number
			}
		
			
			private void BnB(int[] colors, int currentHighestColor, int vertex) {
				//stop execution if over time limit
				if(System.currentTimeMillis() - startTime > TIME_LIMIT) {
					return;
				}
				//if it's the last vertex, we've reached a complete coloring
				//so update exactNumber if the solution is better
				if (vertex == vertices) {
					chromaticNumber = Math.min(chromaticNumber, currentHighestColor);
					return;
				}
		
				//try coloring the current vertex with all colors from 1 to current highest color + 1
				for (int color = 1; color <= currentHighestColor + 1; color++) {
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
			// 	for (int i = 1; i < vertices; i++) 
			// 		maxDegree = Math.max(maxDegree, adjacencyList.get(i).size());
					
			// 	return maxDegree + 1;
			// }
		
			public int greedyUpperBound() {
				ArrayList<Integer> color = new ArrayList<>(vertices);
				for (int i = 0; i < vertices; i++) {
					color.add(-1);  // Add -1 for each vertex
				} // Initialize all vertices as uncolored (-1)

				// Boolean array to check if color is available
				ArrayList<Boolean> available = new ArrayList<>(vertices);
				for (int i = 0; i < vertices; i++) {
					available.add(true);  // Initialize all colors as available
				}

				// Assign the first color to the first vertex
				color.set(0, 0);

				// Iterate through the remaining vertices
				for (int u = 1; u < vertices; u++) {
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
					for (firstColor = 0; firstColor < vertices; firstColor++) {
						if (available.get(firstColor)) {
							break;
						}
					}

					color.set(u, firstColor); // Assign the color
				}

				// The maximum color assigned + 1 is the upper bound for chromatic number
				int upperBound = 0;
				for (int i = 0; i < vertices; i++) {
					upperBound = Math.max(upperBound, color.get(i));
				}
				return upperBound + 1; // Since colors start from 0
			}
	}
		
		
public class ReadGraph
		{
		
		public final static boolean DEBUG = false;
		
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
			if(DEBUG) {
				for(int i = 0; i < n+1; i++)
					System.out.print(adjList.get(i) + " ");
				
				System.out.println();
			}

			//read line 10 comment
			Graph graph = new Graph(n);
			graph.adjacencyList = adjList;
			System.out.print("The chromatic number  is ");

			int chromaticNumber = graph.backtrackingExact();

			//if takes too long (longer than 10 seconds), return and write "timed out" 
			if (System.currentTimeMillis() - graph.startTime > graph.TIME_LIMIT) {
				System.out.println();
				System.out.println("Execution timed out before completing.");
			} else {
				System.out.println(chromaticNumber);
			}

			System.out.print("The upper bound chromatic number is ");
			System.out.println(graph.greedyUpperBound());
		}

}