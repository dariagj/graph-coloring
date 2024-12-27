package graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

public class Node {
     // Represents a node
    class Node { 
        int id; // Unique node identifier
        double x, y;
        double dx, dy; // Displacement values for force-directed layout
        List<Node> adjacents; // List of adjacent nodes
        Pane pane;
        Color color; // Current color of the node
        int numberInOrder; // Order for coloring in specific game modes

        // Initializes the node
        public Node(int id) {
            this.id = id;
            adjacents = new ArrayList<>();
            this.color = Color.WHITE; // Default color
        }
        // Overide to ensure equality is based in node id
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Node)) return false;
            Node node = (Node) o;
            return id == node.id;
        }
    
        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }
}
