package ui.components;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import util.Timer;
import util.ScoreManager;

public class GameTimer extends Timer {
    public Label timerLabel;
    protected ScoreManager scoreManager;
    public GameTimer(Pane root, ScoreManager scoreManager) {
        this.secondsElapsed = 0;
        this.scoreManager = scoreManager;
        // Initialize and configure the timer label
        timerLabel = new Label("Time: 00:00");

        // Add the timer label to the root pane of the game
        root.getChildren().add(timerLabel);
    }
    
    @Override
    public void start() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsElapsed++;       // Increment elapsed time
            updateTimerLabel();     // Update the displayed time
            scoreManager.applyTimePenalty(secondsElapsed); //keep trying to apply penalty if over 120 seconds
            scoreManager.updateLabel();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);  // Repeat indefinitely until stopped
        timeline.play();
    }

    private void updateTimerLabel() {
        int minutes = secondsElapsed / 60;
        int seconds = secondsElapsed % 60;
        timerLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
    }

    public void restartTimer() {
		secondsElapsed = 0;
        updateTimerLabel();
        stop();
        start();
	}

    public String getTimeText() {
        return timerLabel.getText();
    }


}