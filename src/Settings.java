import javafx.application.Application;
import java.net.URL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


public class Settings extends Application {

    private boolean isDarkMode = false; // Flag to track the theme mode
    private MediaPlayer mediaPlayer;
    private boolean isMusicPlaying = false;

    @Override
    public void start(Stage primaryStage) {
        // Main layout
        StackPane root = new StackPane();
        root.setPrefSize(800, 600); // Main screen size

        // Settings icon
        ImageView settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/resources/settings-icon.png")));
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(50);
        settingsIcon.setOnMouseClicked(event -> showSettingsPopup(primaryStage));

        // Add settings icon to the root
        root.getChildren().add(settingsIcon);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(settingsIcon, new Insets(10));

        // Create and set the scene
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Group 16");
        primaryStage.show();

        //For debugging it couldn't find the mp3 file in recources file only when I moved it to the src file
    //     URL resourceUrl = getClass().getResource("/background.music.mp3");
    // if (resourceUrl == null) {
    //     System.out.println("Resource not found: /background.music.mp3");
    // } else {
    //     System.out.println("Resource found: " + resourceUrl.toExternalForm());
    // }

        // Initialize MediaPlayer
        String musicFile = "background.music.mp3"; // Simplified path since it's in the bin
        Media media = new Media(getClass().getResource(musicFile).toExternalForm());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop the music


    }

    // Method to display the settings popup
    private void showSettingsPopup(Stage ownerStage) {
        // Create a new Stage for the popup
        Stage popupStage = new Stage();
        popupStage.initOwner(ownerStage);
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        // Settings Panel
        BorderPane settingsPanel = new BorderPane();
        settingsPanel.setPadding(new Insets(15));
        settingsPanel.setPrefSize(350, 250); // Adjust panel size to a rectangle
    
        // Title at the top of the panel
        Label title = new Label("SETTINGS");
        title.setFont(Font.font("Arial Black", 30));
        title.setTextFill(Color.BLACK); // Default to black for light mode
    
        // Close Button ("X" in the top-right corner)
        Button closeButton = new Button("X");
        closeButton.setFont(Font.font("Arial Black", 20));
        closeButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: black;");
        closeButton.setOnAction(e -> popupStage.close());
    
        // Top layout: BorderPane to center the title
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        topBar.setCenter(title); // Center the title
        topBar.setRight(closeButton); // Place the close button on the right
    
        // Add the top bar to the settings panel
        settingsPanel.setTop(topBar);
    
        // Create UI components
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(10));
    
        Button restartButton = new Button("RESTART");
        Button quitButton = new Button("QUIT GAME");
        HBox musicToggle = createToggle("MUSIC");
        HBox soundToggle = createToggle("SOUND");

        // Apply the styleButton method
        styleButton(restartButton);
        styleButton(quitButton);
    
        // Add components to the content box
        contentBox.getChildren().addAll(restartButton, quitButton, musicToggle, soundToggle);
    
        // Toggle Button for switching modes
        ToggleButton modeToggle = new ToggleButton("Switch to Dark Mode");
        modeToggle.setOnAction(e -> {
            isDarkMode = !isDarkMode;
            if (isDarkMode) {
                modeToggle.setText("Switch to Light Mode");
                applyDarkModeStyles(settingsPanel, contentBox, title, closeButton); // Pass components for dark mode styling
            } else {
                modeToggle.setText("Switch to Dark Mode");
                applyLightModeStyles(settingsPanel, contentBox, title, closeButton); // Pass components for light mode styling
            }
        });
        contentBox.getChildren().add(modeToggle);
    
        // Add the content box to the settings panel
        settingsPanel.setCenter(contentBox);
    
        // Default to light mode initially
        applyLightModeStyles(settingsPanel, contentBox, title, closeButton);
    
        // Create the popup scene with only the settings panel
        Scene popupScene = new Scene(settingsPanel);
        popupStage.setScene(popupScene);
    
        // Show the popup
        popupStage.show();
    }
    
    
    // Apply styles for light mode
    private void applyLightModeStyles(BorderPane settingsPanel, VBox contentBox, Label title, Button closeButton) {
        settingsPanel.setStyle("-fx-background-color: #F2E9E1; -fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        title.setTextFill(Color.BLACK); // Title in black
        closeButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: black;"); // Close button in black

        // Update all text elements in the contentBox to black
        contentBox.getChildren().forEach(node -> {
            if (node instanceof Label) {
                ((Label) node).setTextFill(Color.BLACK);
            } else if (node instanceof Button) {
                ((Button) node).setStyle("-fx-background-color: #F2E9E1; -fx-border-color: black; -fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: black;");
                ((Button) node).setPrefWidth(200); // Ensure buttons have consistent width
            } else if (node instanceof HBox) {
                ((HBox) node).getChildren().forEach(child -> {
                    if (child instanceof Label) {
                        ((Label) child).setTextFill(Color.BLACK);
                    }
                });
            }
        });
    }

    // Apply styles for dark mode
    private void applyDarkModeStyles(BorderPane settingsPanel, VBox contentBox, Label title, Button closeButton) {
        settingsPanel.setStyle("-fx-background-color: #2A0202; -fx-border-color: white; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        title.setTextFill(Color.WHITE); // Title in white
        closeButton.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: white;"); // Close button in white

        // Update all text elements in the contentBox to white
        contentBox.getChildren().forEach(node -> {
            if (node instanceof Label) {
                ((Label) node).setTextFill(Color.WHITE);
            } else if (node instanceof Button) {
                ((Button) node).setStyle("-fx-background-color: #2A0202; -fx-border-color: white; -fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: white;");
                ((Button) node).setPrefWidth(200); // Ensure buttons have consistent width
            } else if (node instanceof HBox) {
                ((HBox) node).getChildren().forEach(child -> {
                    if (child instanceof Label) {
                        ((Label) child).setTextFill(Color.WHITE);
                    }
                });
            }
        });
    }



    // Style buttons
    private void styleButton(Button button) {
        button.setFont(Font.font("Arial Black", 22));
        button.setStyle("-fx-background-color: #D3D3D3; -fx-border-color: black; -fx-border-radius: 5; -fx-background-radius: 5;");
        button.setPrefWidth(200);
        button.setAlignment(Pos.CENTER);
        button.setEffect(new DropShadow(3, Color.BLACK));
    }

    // Create toggle switches
    private HBox createToggle(String labelText) {
    Label label = new Label(labelText);
    label.setFont(Font.font("Arial Black", 22));
    label.setTextFill(Color.BLACK);

    ToggleButton toggleButton = new ToggleButton("ON");
    toggleButton.setFont(Font.font("Arial Black", 22));
    toggleButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white; -fx-border-radius: 15; -fx-background-radius: 15;");

    // Check if the toggle is for music control
    if (labelText.equalsIgnoreCase("MUSIC")) {
        toggleButton.setOnAction(e -> {
            if (toggleButton.isSelected()) {
                toggleButton.setText("OFF");
                toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
                if (mediaPlayer != null) {
                    mediaPlayer.play();
                    isMusicPlaying = true;
                }
            } else {
                toggleButton.setText("ON");
                toggleButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white;");
                if (mediaPlayer != null) {
                    mediaPlayer.pause();
                    isMusicPlaying = false;
                }
            }
        });
    } else {
        // Existing toggle button behavior for other settings
        toggleButton.setOnAction(e -> {
            if (toggleButton.isSelected()) {
                toggleButton.setText("OFF");
                toggleButton.setStyle("-fx-background-color: #AAAAAA; -fx-text-fill: black;");
            } else {
                toggleButton.setText("ON");
                toggleButton.setStyle("-fx-background-color: #555555; -fx-text-fill: white;");
            }
        });
    }

    HBox toggleBox = new HBox(10, label, toggleButton);
    toggleBox.setAlignment(Pos.CENTER);
    return toggleBox;
    }

    @Override
    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }


    public static void main(String[] args) {
        launch(args);
    }
}



// Okay so innitially it only ran with the command: java --module-path "C:\Users\nisri\Downloads\graph-coloring-1\lib\javafx-sdk-17.0.13-win\lib" --add-modules javafx.controls,javafx.media -cp bin Settings
// But I changed the launch.json adding javafx.media and cwd to direct it to bin for the music. It now works with the button as well.
// For launch.json:  "vmArgs": "--module-path \"${workspaceFolder}/lib/javafx-sdk-17.0.13-win/lib\" --add-modules javafx.controls,javafx.fxml,javafx.media", "cwd": "${workspaceFolder}/bin"