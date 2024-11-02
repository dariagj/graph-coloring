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

public class App extends Application {

    // List of vertices
    private List<Integer> vertices = new ArrayList<>();

    // Every little thing on the screen, except the window itself
    private Pane content;

    // for clarity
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

        // Example graph creation logic (replace with your actual graph input methods)
        for (int i = 0; i < 5; i++) {
            Pane node1 = createNode(100 + i * 300, 100 + Math.random() * 800, i);
            if (i > 0) {
                Pane node2 = (Pane) content.lookup("#node" + (i - 1));
                Line connectingLine = connectNode(node1, node2);
                content.getChildren().add(connectingLine);
            }
            content.getChildren().add(node1);
        }

        return content;
    }

    private Pane createNode(double posX, double posY, int number) {
        Circle circle = new Circle(CIRCLE_RADIUS);
        circle.setFill(Color.WHITE);
        circle.setStroke(Color.BLACK);

        Text nodeText = new Text(String.valueOf(number));
        nodeText.setFont(new Font(20));

        // Set the position of the text to be centered inside the circle
        nodeText.setLayoutX(-nodeText.getLayoutBounds().getWidth() / 2);
        nodeText.setLayoutY(nodeText.getLayoutBounds().getHeight() / 4);

        Pane node = new Pane(circle, nodeText);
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



