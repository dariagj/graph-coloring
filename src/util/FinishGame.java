package util;
import ui.components.GraphComponent;

public class FinishGame {
   
    private void finishGame() {
        
        int numColorsUsed = GraphComponent.getUsedColors().size();

        System.out.println("Used " + numColorsUsed + " colors, needed to use " + currentGraph.getChromaticNumber() + " colors");
        scoreManager.applyExtraColorPenalty(numColorsUsed - currentGraph.getChromaticNumber());
        scoreManager.updateLabel();
        gameTimer.stop();
        showFinishPopup(scoreManager.getFinalScore());
    }    
}
