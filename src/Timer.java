import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

class Timer {
    protected Timeline timeline;          // Timeline for updating the timer
    protected int secondsElapsed = 0;     // Track elapsed time in seconds
    protected boolean isRunning;

    public void start() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsElapsed++;
               
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);  // Repeat indefinitely until stopped
        timeline.play();
        isRunning = true;
    }

    // Stop the timer
    public void stop() {
        if (timeline != null) {
            timeline.stop();
        }
        isRunning = false;
    }

    public int getSecondsElapsed() {
        return secondsElapsed;
    }
}

class GameTimer extends Timer {
    private Label timerLabel;
    protected ScoreManager scoreManager;
    public GameTimer(Pane root, ScoreManager scoreManager) {
        this.secondsElapsed = 0;
        this.scoreManager = scoreManager;
        // Initialize and configure the timer label
        timerLabel = new Label("Time: 00:00");
        // timerLabel.setStyle("-fx-text-fill: #FFFFFF;");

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
        start();
	}

    public String getTimeText() {
        return timerLabel.getText();
    }


}

class ReadGraphTimer extends Timer {
    final int TIME_LIMIT = 10;
}