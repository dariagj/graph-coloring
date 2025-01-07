package ui.components;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class SwitchToggle {
        private HBox switchToggle() {
        // Toggle switch for light/dark mode
        Label sunIcon = new Label("☀️");
        sunIcon.setStyle("-fx-font-size: 20;");
        Label moonIcon = new Label("🌙");
        moonIcon.setStyle("-fx-font-size: 20;");

        Region toggleSwitch = new Region(); // Switch background
        toggleSwitch.setId("toggle-switch");
        
        handle = new Region();
        handle.setId("handle");

        switchContainer = new StackPane(toggleSwitch, handle);
        switchContainer.setId("switch-container");
        
        HBox toggleContainer = new HBox(10, moonIcon, switchContainer, sunIcon); // Arrangement of icons and switch 
        toggleContainer.setId("toggle-container");
        //toggleContainer.setPadding(new Insets(5));

        return toggleContainer;
    }
}
