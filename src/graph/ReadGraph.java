package graph;
import java.io.*;
import java.util.*;

		
public class ReadGraph {
		
	public final static boolean DEBUG = true;
	public final static String COMMENT = "//";
	public final static String GRAPH_FOLDER = "src/resources/graph-files/";
	
	private static String inputFile;  
	
	//! e will contain the edges of the graph
	private static ColEdge e[] = null;
	//! n is the number of vertices in the graph
	private static int n = -1;
		
	//! m is the number of edges in the graph
	private static int m = -1;

	public ColEdge[] getEdgeList() {
		return e;
	}

	public Graph getGraph(String pathToGraph) {
		inputFile = GRAPH_FOLDER + pathToGraph;
		boolean seen[] = null;
		
		try { 
			FileReader fr = new FileReader(inputFile);
			BufferedReader br = new BufferedReader(fr);
			//YO fix your file
			String record = new String();
			
			//! The first few lines of the file are allowed to be comments, staring with a // symbol.
			//! These comments are only allowed at the top of the file.
			
			//! -----------------------------------------
			while ((record = br.readLine()) != null) {
				if (record.startsWith("//")) continue;
				break; // Saw a line that did not start with a comment -- time to start reading the data in!
			}

			if (record.startsWith("VERTICES = ")) {
				n = Integer.parseInt(record.substring(11));					
				if (DEBUG) System.out.println(COMMENT + " Number of vertices = "+n);
			}

			seen = new boolean[n+1];	
				
			record = br.readLine();
			
			if (record.startsWith("EDGES = ")) {
				m = Integer.parseInt(record.substring(8) );					
				if (DEBUG) System.out.println(COMMENT + " Expected number of edges = "+ m);
			}

			e = new ColEdge[m];	
										
			for (int d = 0; d < m; d++) {
				if (DEBUG) System.out.println(COMMENT + " Reading edge " + (d + 1));
				record = br.readLine();
				String data[] = record.split(" ");
				if (data.length != 2) {
					System.out.println("Error! Malformed edge line: " + record);
					System.exit(0);
				}
				e[d] = new ColEdge(Integer.parseInt(data[0]), Integer.parseInt(data[1]));

				seen[e[d].u] = true;
				seen[e[d].v] = true;
				
				if (DEBUG) System.out.println(COMMENT + " Edge: " + e[d].u + " " +e[d].v);
		
			}
								
			String surplus = br.readLine();
			if (surplus != null) {
				if (surplus.length() >= 2) 
					if (DEBUG) System.out.println(COMMENT + " Warning: there appeared to be data in your file after the last edge: '"+surplus+"'");						
			}
			br.close();
		} catch (IOException ex) { 
			// catch possible io errors from readLine()
			System.out.println("Error! Problem reading file "+inputFile);
			System.out.println("Working Directory = " + System.getProperty("user.dir"));
			System.out.println();
			System.exit(0);
		}

		for (int x = 1; x <= n; x++) {
			if (seen[x] == false) {
				if (DEBUG) System.out.println(COMMENT + " Warning: vertex "+x+" didn't appear in any edge : it will be considered a disconnected vertex on its own.");
			}
		}

		Graph graph = new Graph(n,m);
		Arrays.sort(e, (e1, e2) -> {
            if (e1.u != e2.u) {
                return Integer.compare(e1.u, e2.u);
            }
            return Integer.compare(e1.v, e2.v);
        });

		for (int i = 0; i < m; i++) 
			graph.addEdge(e[i].v, e[i].u);
		
		
		return graph;
	}
	
	public static void main(String args[] ) {
		// if (args.length < 1) {
		// 	System.out.println("Error! No filename specified.");
		// 	System.exit(0);
		// }
		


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
		for (int i = 0 ; i < n + 1; i++) {
			ArrayList<Integer> temp = new ArrayList<Integer>();
			adjList.add(temp);
		}
		//For every vertex we add the number of the vertex to which it is connected to
		//e(1,2) means vertex 1 is connected to vertex 2 
		//so to the arraylist with vertex1 connection, would be added number 2
		

		//read line 10 comment
		Graph graph = new Graph(n,m);
		
		for (int i = 0; i < m; i++) 
			graph.addEdge(e[i].v, e[i].u);
		
		//printing the adjacency list with connections 
		if (DEBUG) {
			for (int i = 0; i < n+1; i++)
				System.out.print(adjList.get(i) + " ");
			
			System.out.println();
		}

		System.out.print("The chromatic number  is ");

		graph.backtrackingExact();

		//if takes too long (longer than 10 seconds), return and write "timed out" 
		if (graph.isTimerRunning() == false) {
			System.out.println();
			System.out.println("Execution timed out before completing.");
		} else {
			System.out.println(graph.getChromaticNumber());
		}

		System.out.print("The upper bound chromatic number is ");
		graph.greedyUpperBound();
		System.out.println(graph.getChromaticNumber());
	}

}
