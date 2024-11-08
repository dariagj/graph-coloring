import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;

class ScoreManager {
    private int score;
    private int colorConflictPenalty = 10;
    private int timePenaltyRate = 5; // Deduction rate after one minute

    public ScoreManager() {
        score = 100; // Starting score
    }

    // Apply a time penalty based on elapsed time in seconds
    public void applyTimePenalty(int secondsElapsed) {
        if (secondsElapsed > 60) { // Only apply penalties after one minute
            int penaltyTime = secondsElapsed - 60; // Calculate time past the first minute
            int penaltyIntervals = penaltyTime / 10; // Count 10-second intervals
            int timePenalty = penaltyIntervals * timePenaltyRate; // Apply 5-point penalty for each interval
            score -= timePenalty;
        }
    }

    // Apply penalty for each color conflict
    public void applyConflictPenalty(int conflicts) {
        score -= conflicts * colorConflictPenalty;
    }

    // Calculate and get the final score, ensuring it doesn't fall below zero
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

    // Optional method to reset the score for new game rounds
    public void resetScore() {
        score = 100;
    }
}


class GameTimer {
    private Timeline timeline;          // Timeline for updating the timer
    private int secondsElapsed = 0;     // Track elapsed time in seconds
    private Label timerLabel;           // Label to display elapsed time on the UI

    public GameTimer(Label timerLabel) {
        this.timerLabel = timerLabel;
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