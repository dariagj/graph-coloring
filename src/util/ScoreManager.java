package util;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;

public class ScoreManager {
    private static ScoreManager instance = new ScoreManager();
    public static ScoreManager getInstance() {
        return instance;
    }

    private int score;
    private int timePenaltyRate = 5; // Deduction rate after 2 minutes
    private int timePenaltyCount;
    private int extraColorPenalty = 5; //Penalty for using extra colors
    private Label scoreLabel;

    public ScoreManager() {
        score = 100; // Starting score
        scoreLabel = new Label("" + score);
        timePenaltyCount = 0;
    }

    public int getTimePenaltyCount() {
        return timePenaltyCount;
    }

    public Label getLabel() {
        return scoreLabel;
    }

    public void updateLabel() {
        scoreLabel.setText("" + score);
    }

    // Apply a time penalty based on elapsed time in seconds
    public void applyTimePenalty(int secondsElapsed) {
        if (secondsElapsed >= 120 && secondsElapsed % 20 == 0) { // Only apply penalties after 2 minutes
            //keep applying penalties dynamically every 20 seconds 
            decreaseScore(timePenaltyRate);
            timePenaltyCount++;
        }
    }

    // Apply a penalty for using extra colors
    public void applyExtraColorPenalty(int extraColors){
        decreaseScore(extraColors * extraColorPenalty);
    }

    // Calculate and get the final score, ensuring it doesn't fall below 0
    public int getFinalScore() {
        // return score;
        return Math.max(score, 0);
    }

    public void decreaseScore(int amount) {
        score -= amount;
        if (score < 0) score = 0;
    }

    // Display final score using a JavaFX alert dialog
    public void showScore() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Final Score");
        alert.setContentText("Your final score is: " + getFinalScore());
        alert.showAndWait();
    }

    // Method to reset the score for new game rounds
    public void resetScore() {
        score = 100;
        timePenaltyCount = 0;
        // updateLabel();
    }
}