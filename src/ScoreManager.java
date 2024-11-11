import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

class ScoreManager {
    private int score;
    private int colorConflictPenalty = 5; //Penalty for conflicting colors
    private int timePenaltyRate = 5; // Deduction rate after 2 minutes
    private int extraColorPenalty = 5; //Penalty for using extra colors

    public ScoreManager() {
        score = 100; // Starting score
    }

    // Apply a time penalty based on elapsed time in seconds
    public void applyTimePenalty(int secondsElapsed) {
        if (secondsElapsed > 120) { // Only apply penalties after 2 minutes
            int penaltyTime = secondsElapsed - 120; // Calculate time past the second minute
            int penaltyIntervals = penaltyTime / 20; // Count 20-second intervals
            int timePenalty = penaltyIntervals * timePenaltyRate; // Apply 5-point penalty for each interval
            score -= timePenalty;
        }
    }

    // Apply penalty for each color conflict
    public void applyConflictPenalty(int conflicts) {
        score -= conflicts * colorConflictPenalty;
    }

    // Apply a penalty for using extra colors
    public void applyExtraColorPenalty(int extraColors){
        score -= extraColors * extraColorPenalty;
    }

    // Calculate and get the final score, ensuring it doesn't fall below 0
    public int getFinalScore() {
        return Math.max(score, 0);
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
    }
}


class GameTimer {
    private Timeline timeline;          // Timeline for updating the timer
    private int secondsElapsed = 0;     // Track elapsed time in seconds
    private Label timerLabel;           // Label to display elapsed time on the UI

    public GameTimer(Pane root) {
        // Initialize and configure the timer label
        timerLabel = new Label("Time: 00:00");
        timerLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: black;");  // Style of the timer text
        timerLabel.setLayoutX(10);  // Positioning the label at top-left corner
        timerLabel.setLayoutY(10);

        // Add the timer label to the root pane of the game
        root.getChildren().add(timerLabel);
    }

    // Start the timer
    public void start() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsElapsed++;       // Increment elapsed time
            updateTimerLabel();     // Update the displayed time
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);  // Repeat indefinitely until stopped
        timeline.play();
    }

    // Stop the timer
    public void stop() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    // Update the timer label display
    private void updateTimerLabel() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timerLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
    }

    // Get the total time elapsed in seconds
    public int getSecondsElapsed() {
        return secondsElapsed;
    }
}