import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class App extends Application{ 

    //List of verticies
    private List<Integer> verticies = new ArrayList<Integer>();
    
    //Every little thing on the screen, except the window itself
    private Pane content; 

    //for clarity
    private final static int CIRCLE_RADIUS = 25;
    
    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(createContent(), 2560, 1440));
        stage.setFullScreen(true);
        stage.setTitle("Graph Coloring Demo");
        stage.show();
    }

    private Parent createContent() {
        content = new Pane();
        
        // showNodes(5);
        
        //changing something 
        ReadGraph readr = new ReadGraph("graph04_2022.txt");
        ColEdge[] e = readr.getEdgeList();
        for(ColEdge edge : e) {
            // System.out.println(edge.u + " " + edge.v);
            Pane startNode, endNode;
            if(verticies.contains(edge.u)) {
                startNode = (Pane) content.lookup("#node" + edge.u);
            } else {
                startNode = createNode(100+Math.random()*1500, 100+Math.random()*1500, edge.u);
                content.getChildren().add(startNode);
            }
            
            if(verticies.contains(edge.v)) {
                endNode = (Pane) content.lookup("#node" + edge.v);
            } else {
                endNode = createNode(100+Math.random()*1500, 100+Math.random()*1500, edge.v);
                content.getChildren().add(endNode);
            }
            
            Line connectingLine = connectNode(startNode, endNode);
            // System.out.println("TEST");
            content.getChildren().add(connectingLine);
        }
        // Pane node6 = createNode(200, 300, 6);
        // Pane node7 = createNode(150, 250, 7);
        // Line line = connectNode(node6, node7);
        // Pane node
        // content.getChildren().addAll(node6, node7, line);


        return content;
    }

    
    //createNode: creates a pane which contains a circle and a number in the center
    //inputs: starting positions, and a number which will be displayed in the center
    private Pane createNode(double posX, double posY, int number) {
        //creating a circle requires 3 fields: posX, (position on X axis),
        // posY, and its radius 
        Circle circle = new Circle(posX, posY, CIRCLE_RADIUS); 
        circle.setFill(Color.WHITE); //color inside the circle
        circle.setStroke(Color.BLACK); //outline color

        String numberString = String.valueOf(number); //convert our number to String

        //creating a text is similar, but the last field is the string that will be seen
        //in this case, we want the number of the node to be displayed.
        Text nodeText = new Text(posX, posY, numberString);
        nodeText.setFont(new Font(20));

         // Set the initial position of the text at the center of the circle
        // We adjust by half the text's width and height to center it
        nodeText.setX(circle.getCenterX() - nodeText.getBoundsInLocal().getWidth() / 2);
        nodeText.setY(circle.getCenterY() + nodeText.getBoundsInLocal().getHeight() / 4); // Adjust Y for baseline
        //It makes the text perfectly inside the center of a circle


        Pane node = new Pane();
        
        node.getChildren().addAll(circle, nodeText); //add everything to a single pane
        node.setId("node" + numberString); //set id in case we want to find the pane
        
        verticies.add(number); // add vertex to the array

        return node;
    }

    //connectNode: connects two nodes in a shortest way possible
    private Line connectNode(Pane node1, Pane node2) {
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
    
    //showNodes: takes n and creates n nodes
    private void showNodes(int n) {
        int i = 0;
        //add n pairs of nodes
        while(i < n - 1) {
            Pane node1;
            //if the vertex is inside the array, it already exists on the screen
            //if it already exists on the screen we don't need to add it
            //instead we find it using content.lookup(id);
            if(verticies.contains(i)) node1 = (Pane) content.lookup("#node" + i); //found one that already is displayed.
            else {
                //create a node. For x, each time we move by 60 px to the right
                //so that the nodes aren't all in one place
                //For y, a little bit of randomness so that it looks more fun and not just a straight line.
                node1 = createNode(100+i*60, 100 + Math.random()*100, i);
                content.getChildren().add(node1);
            }

            Pane node2;
            //now we do i+1
            //you can notice that on the second iteration we will try adding i=1 and i=2, and on previous cycle we added i=0 and i=1,
            //so there will be only one element added (i=2), and so on

            if(verticies.contains(i+1)) node2 = (Pane) content.lookup("#node" + i+1);
            else {
                //same thing here as in previous if-else
                node2 = createNode(100+(i+1)*60, 100+Math.random()*100, i+1);
                content.getChildren().add(node2);
            }
            //line that connects center of the node1 to center of node2 
            Line connectingLine = connectNode(node1, node2);
            content.getChildren().add(connectingLine);

            i++;
        }
    }

    public static void main(String args[]) {
        launch(args);
    }
}
