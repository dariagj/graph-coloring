package ui.components.buttons;

import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

import graph.Graph;
import graph.Node;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import ui.components.ColorPalette;
import ui.components.GraphComponent;
import ui.scenes.Game;
import util.ScoreManager;
import util.Warning;

public class GiveUpButton extends Button {
    public GiveUpButton() {
        this.setText("GIVE UP");
        this.getStyleClass().addAll("game-scene-button", "giveup-button");
        this.setOnAction(e -> {
            GraphComponent gc = GraphComponent.getInstance();
            Graph graph = gc.getGraph();

            if(graph.getChromaticNumber() > ColorPalette.BASE_COLORS.length + 1) {
                Warning warning = new Warning("Sorry, there isn't even enough colors on color palette to color it");
                return;
            }
            
            ArrayList<Integer> colors = graph.getColors();
            Map<Integer, Node> nodeMap = gc.getNodeMap();
            ArrayList<Node> nodes  = new ArrayList<>();
            //generate random ints to get random colors from pallete
            int[] random_ints = new Random()
            .ints(1, ColorPalette.BASE_COLORS.length + 1).distinct().limit(ColorPalette.BASE_COLORS.length).toArray();
            for(Node node : nodeMap.values()) {
                Pane pane = node.getPane();
                Circle circle = (Circle) pane.getChildren().get(0);
                circle.setFill(Color.WHITE);
                nodes.add(node);
            }
            
            Timeline timeline = new Timeline();
            // We'll increment the time offset for each node
            double timeOffset = 0.0;
            if(Game.orderMatters()) {
                nodes.sort((n1, n2) -> Integer.compare(n1.getNumberInOrder(), n2.getNumberInOrder()));
            }
            graph.getVertexCount();
            graph.currentNodeNumber = 1;
            for(Node node : nodes) {
                KeyFrame keyFrame = new KeyFrame(Duration.seconds(timeOffset), event -> {
                    Pane pane = node.getPane();
                    Circle circle = (Circle) pane.getChildren().get(0);
                    //random number on a color palette from node's color in colors list
                    int color_number = random_ints[colors.get(node.getId()-1) + 1];
                    Color color = ColorPalette.BASE_COLORS[color_number-1];
                    circle.setFill(color);
                    node.setColor(color);
                    if (!gc.getUsedColors().containsKey(color))
                        gc.getUsedColors().put(color, gc.getUsedColors().getOrDefault(color, 0) + 1);
                    graph.currentNodeNumber++;
                    gc.getNodeNumberListener().set(graph.currentNodeNumber);
                });
                timeline.getKeyFrames().add(keyFrame);
                timeOffset += 0.5;  
            }

            timeline.play();
            ScoreManager.getInstance().decreaseScore(100);
        });
    }
}
