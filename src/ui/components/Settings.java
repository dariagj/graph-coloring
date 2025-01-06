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

public class Settings {
    // Add settings button to scenes
    private StackPane addSettingsButton() {
        ImageView settingsIcon;
        if (isDarkMode) {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-dark-mode.png")));
        } else {
            settingsIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/settings-light-mode.png")));
        }
        settingsIcon.setFitWidth(50);
        settingsIcon.setFitHeight(40);
        
        StackPane settingsPane = new StackPane();
        
        settingsPane.setOnMouseClicked(event -> {playClickSound(); showInGameSettingsPopup();}); // Open settings on click
        settingsPane.getStyleClass().add("settings-pane"); 
        settingsPane.setPrefSize(50, 40);
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT); // Align icon to top right
        StackPane.setMargin(settingsIcon, new Insets(10));
        settingsPane.getChildren().add(settingsIcon); // Add settings icon to the pane
        return settingsPane;
    }
    // Add settings button to the game scene
    private StackPane addSettingsToGame() {
        ImageView settingsIcon;
        if (isDarkMode) { // Load appropriate settings icon base on mode (D/L)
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
            if(gameTimer != null) gameTimer.stop();
        });
        StackPane.setAlignment(settingsIcon, Pos.TOP_RIGHT); // Align setting icon to the top right of the game
        StackPane.setMargin(settingsIcon, new Insets(10));
        // gameWindow.setTop(settingsPane);

        return settingsPane;
    }
        // Config settings UI components and layout
    private void setupSettings() {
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
            if(gameTimer != null) gameTimer.start(); // Resume game timer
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
        HBox musicToggle = createToggle("MUSIC");
        HBox soundToggle = createToggle("SOUND");

        Button rulesButton = new Button("RULES");
        rulesButton.getStyleClass().add("settings-button");
        rulesButton.setOnAction(e -> {
            
            popupStage.close(); // CLose settings popup
            Stage rulesStage = new Stage(); // Create new stage for rules
            rulesStage.initOwner(primaryStage); // Set primary stage as the owner
            rulesStage.initModality(Modality.APPLICATION_MODAL); // Make rules window modal
            rulesStage.setScene(createRulesScene()); 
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
            currentMode = Mode.NO_MODE_SELECTED; // Reset game mode
            popupStage.close();
            primaryStage.setScene(gameModes()); // Resturn to game modes scene
        });
    
        restartButton.setOnAction(e -> {
            
            System.out.println("Restart clicked"); // Log action
            restartGame(); // Restart the game 
            popupStage.close();
        });
    
        // Add components to the content box
        contentBox.getChildren().addAll(restartButton, quitButton, rulesButton, musicToggle, soundToggle);
    
        // Add the content box to the settings panel
        settingsPanel.setCenter(contentBox);
    
        // Apply current mode (light/dark)
        popupScene = new Scene(settingsPanel);
        popupScene.getStylesheets().add(generalStyles);
        applyCurrentMode(popupScene); // Apply current mode to the scene
        addGlobalButtonSound(popupScene); // Add click sound for buttons
    
    }
     // Show the in game settins popup
    private void showInGameSettingsPopup() {
        popupStage = new Stage();
        popupStage.initOwner(primaryStage); // Set the primary stage as the owner
        popupStage.initModality(Modality.APPLICATION_MODAL); // Make the popup modal
        popupStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
    
        
        popupStage.setScene(popupScene);
    
        popupStage.show();
    } 
    // end settings panel methods
}
