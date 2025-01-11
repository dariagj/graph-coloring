package ui.components.buttons;

import graph.Graph;
import javafx.scene.control.Button;
import ui.components.GraphComponent;
import util.FinishGame;
import util.Warning;

public class FinishButton extends Button{
    public FinishButton() {
        this.setText("FINISH");
        this.getStyleClass().addAll("game-scene-button", "finish-button");
        this.setOnAction(e -> {
            Graph graph = GraphComponent.getInstance().getGraph();
                    if (graph.currentNodeNumber < graph.getVertexCount() + 1) {
                        Warning warning = new Warning("To finish the game, first color every node. Current node: " + graph.currentNodeNumber + ", VC: " + graph.getVertexCount());
                    }
            else {
                // :D
                FinishGame finishGame = new FinishGame();
                finishGame.finishGame();
                //finishes game
            }
        });
    }
}
