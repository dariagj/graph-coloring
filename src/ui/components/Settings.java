package ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import ui.scenes.Game;
import ui.scenes.GameModes;
import ui.scenes.RulesScene;
import ui.scenes.SceneManager;
import ui.scenes.Scenes;
import util.ClickSound;
import util.RestartGame;

public class Settings {

    private static Settings instance = new Settings();
    public static Settings getInstance() {
        return instance;
    } 

    Scene popupScene;
    Stage popupStage;
    // Add settings button to scenes
    public StackPane addSettingsButton() {
        ImageView settingsIcon;
        if (Scenes.isDarkMode) {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-dark-mode.png")));
        } else {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-light-mode.png")));
        }
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(40);
        
        StackPane settingsPane = new StackPane();
        
        settingsPane.setOnMouseClicked(event -> {ClickSound.play(); showInGameSettingsPopup();}); // Open settings on click
        settingsPane.getStyleClass().add("settings-pane"); 
        settingsPane.setPrefSize(50, 40);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT); // Align icon to top right
        StackPane.setMargin(settingsIcon, new Insets(10));
        settingsPane.getChildren().add(settingsIcon); // Add settings icon to the pane
        return settingsPane;
    }
    // Add settings button to the game scene
    public StackPane addSettingsToGame() {
        ImageView settingsIcon;
        if (Scenes.isDarkMode) { // Load appropriate settings icon base on mode (D/L)
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-dark-mode.png")));
        } else {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-light-mode.png")));
        }
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(40);
    
        StackPane settingsPane = new StackPane(settingsIcon);
        settingsPane.setPrefSize(50, 40);

        // Open settings popup and stop timer when pane is open
        settingsPane.setOnMouseClicked(e -> {
            showInGameSettingsPopup();
            if(Game.getGameTimer() != null) Game.getGameTimer().stop();
        });
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT); // Align setting icon to the top right of the game
        StackPane.setMargin(settingsIcon, new Insets(10));
        // gameWindow.setTop(settingsPane);

        return settingsPane;
    }
        // Config settings UI components and layout
    public void setupSettings() {
        // Settings Panel
        BorderPane settingsPanel = new BorderPane();
        settingsPanel.setPadding(new Insets(15));
        settingsPanel.setPrefSize(350, 250);
        
        // Title at the top of the panel
        Label title = new Label("SETTINGS");
        title.getStyleClass().add("settings-title");
    
        // Close Button ("X" in the top-right corner)
        Button closeButton = new Button("X");
        closeButton.getStyleClass().add("settings-close-button");
        closeButton.setOnAction(e -> {
            
            popupStage.close(); // Close pupup when X is clicked
            if(Game.getGameTimer() != null) Game.getGameTimer().start(); // Resume game timer
        });

    
        // Top layout: BorderPane to center the title
        BorderPane topBar = new BorderPane();
        topBar.setPadding(new Insets(10));
        topBar.setCenter(title);
        topBar.setRight(closeButton);
    
        // Add the top bar to the settings panel
        settingsPanel.setTop(topBar);
        settingsPanel.getStyleClass().add("settings-popup");
    
        // Create UI components
        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(10));
    
        Button restartButton = new Button("RESTART");
        Button quitButton = new Button("QUIT GAME");
        HBox musicToggle = new SettingsToggle("MUSIC");
        HBox soundToggle = new SettingsToggle("SOUND");

        Button rulesButton = new Button("RULES");
        rulesButton.getStyleClass().add("settings-button");
        rulesButton.setOnAction(e -> {
            
            popupStage.close(); // CLose settings popup
            Stage rulesStage = new Stage(); // Create new stage for rules
            rulesStage.initOwner(SceneManager.getInstance().getPrimaryStage()); // Set primary stage as the owner
            rulesStage.initModality(Modality.APPLICATION_MODAL); // Make rules window modal
            SceneManager.getInstance().switchScene(RulesScene.init()); 
            rulesStage.showAndWait(); // SHow rules window until closed
        });
    
        // ToggleButton modeToggle = new ToggleButton("Switch to Dark Mode");
        // modeToggle.setOnAction(e -> {
        //     toggleDarkMode(popupStage.getScene());
        //     if (isDarkMode) modeToggle.setText("Switch to Light Mode");
        //     else modeToggle.setText("Switch to Dark Mode");
        // });
        // contentBox.getChildren().add(modeToggle);
    
        // Apply CSS classes for buttons
        restartButton.getStyleClass().add("restart-quit-button");
        quitButton.getStyleClass().add("restart-quit-button");
        rulesButton.getStyleClass().add("restart-quit-button");

        // Button actions
        quitButton.setOnAction(e -> {
            
            System.out.println("Quit clicked"); // Log action
            Game.currentMode = Game.Mode.NO_MODE_SELECTED; // Reset game mode
            popupStage.close();
            SceneManager.getInstance().switchScene(GameModes.init()); // Resturn to game modes scene
        });
    
        restartButton.setOnAction(e -> {
            
            System.out.println("Restart clicked"); // Log action
            RestartGame game = new RestartGame();
            game.restart(); // Restart the game 
            popupStage.close();
        });
    
        // Add components to the content box
        contentBox.getChildren().addAll(restartButton, quitButton, rulesButton, musicToggle, soundToggle);
    
        // Add the content box to the settings panel
        settingsPanel.setCenter(contentBox);
    
        // Apply current mode (light/dark)
        popupScene = new Scenes().createSceneWithStyles(settingsPanel, 1400, 1000);
    
    }
     // Show the in game settins popup
    private void showInGameSettingsPopup() {
        Stage popupStage = new Stage();
        popupStage.initOwner(SceneManager.getInstance().getPrimaryStage()); // Set the primary stage as the owner
        popupStage.initModality(Modality.APPLICATION_MODAL); // Make the popup modal
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        
        popupStage.setScene(popupScene);
    
        popupStage.show();
    } 
    // end settings panel methods
}
