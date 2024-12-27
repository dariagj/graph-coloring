package util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class PlayClickSound {
        // start settings panel methods
    private void playClickSound() { // Sound effect when clicking button
        if (isSoundOn) { // Play only if enabled
            try {
                String clickSoundPath = getClass().getResource("/sounds/clicking-sound.wav").toExternalForm();
                Media clickSound = new Media(clickSoundPath);
                MediaPlayer clickPlayer = new MediaPlayer(clickSound); // Create media player for sound
                clickPlayer.setOnEndOfMedia(clickPlayer::dispose); // Get rid of media player after playing
                clickPlayer.play();
                System.out.println("playClickSound called, isSoundOn = " + isSoundOn); //Trying to see when it is not being called but can't find it even when you can't hear it
            } catch (Exception e) {
                System.err.println("Error playing click sound: " + e.getMessage());
            }
        } 
    }
}
