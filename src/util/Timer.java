package util;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

public class Timer {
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



