package graph;

import java.util.Objects;

import javafx.scene.shape.Line;

public class Edge {
        Node source;
        Node target;
        Line line;

        // Creates the edge
        public Edge(Node source, Node target) {
            // Ensure consistent ordering of nodes for comparison
            if (source.id < target.id) {
                this.source = source;
                this.target = target;
            } else {
                this.source = target;
                this.target = source;
            }
        }

        public Line getLine() {
            return line;
        }

        public void setLine(Line line) {
            this.line = line;
        }

        public Node getSource() {
            return source;
        }

        public Node getTarget() {
            return target;
        }
        
        // Ensures equality is based on src and target nodes
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Edge)) return false;
            Edge edge = (Edge) o;
            return source.equals(edge.source) && target.equals(edge.target);
        }
    
        @Override
        public int hashCode() {
            return Objects.hash(source, target);
        }
    }
