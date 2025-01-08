package util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import ui.scenes.Game;

public class ClickSound {
        // start settings panel methods
    public static void play() { // Sound effect when clicking button
        if (Game.isSoundOn) { // Play only if enabled
            try {
                String clickSoundPath = ResourceLoader.getInstance().clickSoundPath;
                Media clickSound = new Media(clickSoundPath);
                MediaPlayer clickPlayer = new MediaPlayer(clickSound); // Create media player for sound
                clickPlayer.setOnEndOfMedia(clickPlayer::dispose); // Get rid of media player after playing
                clickPlayer.play();
                System.out.println("playClickSound called, isSoundOn = " + Game.isSoundOn); //Trying to see when it is not being called but can't find it even when you can't hear it
            } catch (Exception e) {
                System.err.println("Error playing click sound: " + e.getMessage());
            }
        } 
    }
}
