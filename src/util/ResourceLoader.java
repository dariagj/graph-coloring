package util;

import java.io.InputStream;
import java.net.URL;

public class ResourceLoader {
    static ResourceLoader instance = new ResourceLoader();
    public static ResourceLoader getInstance() {
        return instance;
    }

    final String clickSoundPath =  getClass().getResource("../resources/sounds/clicking-sound.wav").toExternalForm();
    final String lightMode = getClass().getResource("../resources/styles/light-mode.css").toExternalForm();
    final String darkMode = getClass().getResource("../resources/styles/dark-mode.css").toExternalForm();
    final String generalStyles = getClass().getResource("./../resources/styles/styles.css").toExternalForm();
    final String musicFile = getClass().getResource("../resources/sounds/background.music.mp3").toExternalForm();
    final URL kingdomBackgroundImage = getClass().getResource("../resources/images/Background_option_1.png");
    final URL gamemodesBackgroundImage = getClass().getResource("../resources/images/Background_four_castles.png");
    final InputStream selectgraphBackgroundImage = getClass().getResourceAsStream("../resources/images/Background_two_castles.png");
    final InputStream font = getClass().getResourceAsStream("../resources/fonts/LuckiestGuy-Regular.ttf");
    final InputStream darkModeSettings = getClass().getResourceAsStream("../resources/images/settings-dark-mode.png");
    final InputStream lightModeSettings = getClass().getResourceAsStream("../resources/images/settings-light-mode.png");

    public String getClickSoundPath() {
        System.out.println(clickSoundPath);
        return clickSoundPath;
    }
    public String getLightMode() {
        System.out.println(lightMode);
        return lightMode;
    }
    public String getDarkMode() {
        System.out.println(darkMode);
        return darkMode;
    }
    public String getGeneralStyles() {
        System.out.println("4!");
        return generalStyles;
    }
    public String getMusicFile() {
        System.out.println("5!");
        return musicFile;
    }
    public URL getKingdomBackgroundImage() {
        System.out.println("6!");
        return kingdomBackgroundImage;
    }
    public URL getGamemodesBackgroundImage() {
        System.out.println("7!");
        return gamemodesBackgroundImage;
    }
    public InputStream getSelectgraphBackgroundImage() {
        System.out.println("8!");
        return selectgraphBackgroundImage;
    }
    public InputStream getFont() {
        System.out.println("9!");
        return font;
    }
    public InputStream getDarkModeSettings() {
        System.out.println("10!");
        return darkModeSettings;
    }
    public InputStream getLightModeSettings() {
        System.out.println("11!");
        return lightModeSettings;
    }
}
