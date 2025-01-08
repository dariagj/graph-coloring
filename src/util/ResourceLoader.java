package util;

import java.io.InputStream;
import java.net.URL;

public class ResourceLoader {
    static ResourceLoader instance = new ResourceLoader();
    public static ResourceLoader getInstance() {
        return instance;
    }

    final String clickSoundPath =  getClass().getResource("/sounds/clicking-sound.wav").toExternalForm();
    final String lightMode = getClass().getResource("./../bin/styles/light-mode.css").toExternalForm();
    final String darkMode = getClass().getResource("./../bin/styles/dark-mode.css").toExternalForm();
    final String generalStyles = getClass().getResource("./../bin/styles/styles.css").toExternalForm();
    final String musicFile = getClass().getResource("/sounds/background.music.mp3").toExternalForm();
    final URL kingdomBackgroundImage = getClass().getResource("/images/Background_option_1.png");
    final URL gamemodesBackgroundImage = getClass().getResource("/images/Background_four_castles.png");
    final InputStream selectgraphBackgroundImage = getClass().getResourceAsStream("/images/Background_two_castles.png");
    final InputStream font = getClass().getResourceAsStream("LuckiestGuy-Regular.ttf");
    final InputStream darkModeSettings = getClass().getResourceAsStream("/images/settings-dark-mode.png");
    final InputStream lightModeSettings = getClass().getResourceAsStream("/images/settings-light-mode.png");

    public String getClickSoundPath() {
        return clickSoundPath;
    }
    public String getLightMode() {
        return lightMode;
    }
    public String getDarkMode() {
        return darkMode;
    }
    public String getGeneralStyles() {
        return generalStyles;
    }
    public String getMusicFile() {
        return musicFile;
    }
    public URL getKingdomBackgroundImage() {
        return kingdomBackgroundImage;
    }
    public URL getGamemodesBackgroundImage() {
        return gamemodesBackgroundImage;
    }
    public InputStream getSelectgraphBackgroundImage() {
        return selectgraphBackgroundImage;
    }
    public InputStream getFont() {
        return font;
    }
    public InputStream getDarkModeSettings() {
        return darkModeSettings;
    }
    public InputStream getLightModeSettings() {
        return lightModeSettings;
    }
}
