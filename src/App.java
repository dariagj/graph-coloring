import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class App extends Application {

    // List of vertices
    private List<Integer> vertices = new ArrayList<>();

    // Every little thing on the screen, except the window itself
    private Pane content;

    // for clarity
    private final static int CIRCLE_RADIUS = 25;

    @Override
    public void start(Stage stage) {
        //stage.setScene(new Scene(createContent(), 2560, 1440));
        stage.setScene(new Scene(menuSelectGraph(), 1000, 800));
        stage.setFullScreen(false);
        stage.setTitle("Graph Coloring Demo");
        stage.show();
    }

    private Parent displayGraph() {
        content = new Pane();
        /*// Example graph creation logic (replace with your actual graph input methods)
        for (int i = 0; i < 5; i++) {
            Pane node1 = createNode(100 + i * 300, 100 + Math.random() * 800, i);
            if (i > 0) {
                Pane node2 = (Pane) content.lookup("#node" + (i - 1));
                Line connectingLine = connectNode(node1, node2);
                content.getChildren().add(connectingLine);
            }
            content.getChildren().add(node1);
        }
        */

        //changing something 
        ReadGraph readr = new ReadGraph("graph04_2022.txt");
        ColEdge[] e = readr.getEdgeList();
        for(ColEdge edge : e) {
            // System.out.println(edge.u + " " + edge.v);
            Pane startNode, endNode;
            if(vertices.contains(edge.u)) {
                startNode = (Pane) content.lookup("#node" + edge.u);
            } else {
                startNode = createNode(100+Math.random()*800, 100+Math.random()*600, edge.u);
                content.getChildren().add(startNode);
            }
            
            if(vertices.contains(edge.v)) {
                endNode = (Pane) content.lookup("#node" + edge.v);
            } else {
                endNode = createNode(100+Math.random()*800, 100+Math.random()*600, edge.v);
                content.getChildren().add(endNode);
            }
            
            Line connectingLine = connectNode(startNode, endNode);
            // System.out.println("TEST");
            content.getChildren().add(connectingLine);
            connectingLine.toBack();
        }
        // Pane node6 = createNode(200, 300, 6);
        // Pane node7 = createNode(150, 250, 7);
        // Line line = connectNode(node6, node7);
        // Pane node
        // content.getChildren().addAll(node6, node7, line);
        return content;
    }

    private Parent menuRandomGraph() {
        return new Pane();
    }

    //put your code here
    private Parent menuSelectGraph() {
        return new Pane();
    }

    private Pane createNode(double posX, double posY, int number) {
        Circle circle = new Circle(CIRCLE_RADIUS);
        circle.setFill(Color.WHITE);
        circle.setStroke(Color.BLACK);

        //Text nodeText = new Text(String.valueOf(number));
        //nodeText.setFont(new Font(20));

        // Set the position of the text to be centered inside the circle
        //nodeText.setLayoutX(-nodeText.getLayoutBounds().getWidth() / 2);
        //nodeText.setLayoutY(nodeText.getLayoutBounds().getHeight() / 4);
        //circle.toFront();
        //Pane node = new Pane(circle, nodeText);
        Pane node = new Pane(circle);
        node.setLayoutX(posX);
        node.setLayoutY(posY);
        node.setId("node" + number);
        vertices.add(number);
        enableDrag(circle);

        return node;
    }
    // Connect two nodes with a line that dynamically updates its position
    private Line connectNode(Pane node1, Pane node2) {
        Circle circle1 = (Circle) node1.getChildren().get(0);
        Circle circle2 = (Circle) node2.getChildren().get(0);

        Line line = new Line();
        line.startXProperty().bind(node1.layoutXProperty().add(circle1.translateXProperty()));
        line.startYProperty().bind(node1.layoutYProperty().add(circle1.translateYProperty()));
        line.endXProperty().bind(node2.layoutXProperty().add(circle2.translateXProperty()));
        line.endYProperty().bind(node2.layoutYProperty().add(circle2.translateYProperty()));
        
        return line;
    }

    /*private Line connectNode(Pane node1, Pane node2) {
        //get circle from node.
        Circle circle1 = (Circle) node1.getChildren().get(0);
        Circle circle2 = (Circle) node2.getChildren().get(0);
        //index is 0 because we first added the circle, then the text.
        //to get text, we would do Text text = (Text) node1.getChildren().get(1);

        double x1 = circle1.getCenterX(); double x2 = circle2.getCenterX();
        double y1 = circle1.getCenterY(); double y2 = circle2.getCenterY();
        double r1 = circle1.getRadius(); double r2 = circle2.getRadius();
        
        //some fancy maths to connect the line in a shortest way between two nodes
        double deltaX = x2 - x1; double deltaY = y2 - y1; //get center difference vector
        double len = Math.sqrt(deltaX*deltaX + deltaY*deltaY); //standard length formula
        //normalize the vector 
        double dxNormalized = deltaX / len; 
        double dyNormalized = deltaY / len;

        double posX1 = x1 + dxNormalized * r1;
        double posY1 = y1 + dyNormalized * r1;
        double posX2 = x2 - dxNormalized * r2;
        double posY2 = y2 - dyNormalized * r2;


        //Line() takes 4 arguments, beginnning (x, y) coordinates and end (x, y) coordinates
        //so it starts in the center of first circle and ends in the center of the second circle!
        return new Line(posX1, posY1, posX2, posY2);
    }
        */

    private void enableDrag(Circle circle) {
        final double[] dragDelta = new double[2];
        circle.setOnMousePressed(event -> {
            dragDelta[0] = event.getSceneX();
            dragDelta[1] = event.getSceneY();
            circle.setStroke(Color.BLUE);
        });

        circle.setOnMouseDragged(event -> {
            double deltaX = event.getSceneX() - dragDelta[0];
            double deltaY = event.getSceneY() - dragDelta[1];
            circle.getParent().setLayoutX(event.getSceneX() - deltaX);
            circle.getParent().setLayoutY(event.getSceneY() - deltaY);
            dragDelta[0] = event.getSceneX();
            dragDelta[1] = event.getSceneY();
        });

        circle.setOnMouseReleased(event -> {
            circle.setStroke(Color.BLACK);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}



