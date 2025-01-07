package graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

public class Node {
     // Represents a node
        public final int id; // Unique node identifier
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

        public double getX() {return x;}
        public void setX(double x) {this.x = x;}

        public double getY() {return y;}
        public void setY(double y) {this.y = y;}
        
        public Pane getPane() {return pane;}
        public void setPane(Pane pane) {this.pane = pane;}

        public Color getColor() {return color;}
        public void setColor(Color color) {this.color = color;}

        public List<Node> getAdjacents() {return adjacents;}
        public void setAdjacents(List<Node> adjacents) {this.adjacents = adjacents;}
        
        public double getDx() {return dx;}
        public void setDx(double dx) {this.dx = dx;}

        public double getDy() {return dy;}
        public void setDy(double dy) {this.dy = dy;}

        public int getNumberInOrder() {return numberInOrder;}
        public void setNumberInOrder(int numberInOrder) {this.numberInOrder = numberInOrder;}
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
