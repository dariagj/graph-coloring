package ui.components;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class SwitchToggle extends HBox{
        public SwitchToggle() {
            // Toggle switch for light/dark mode
            Label sunIcon = new Label("☀️");
            sunIcon.setStyle("-fx-font-size: 20;");
            Label moonIcon = new Label("🌙");
            moonIcon.setStyle("-fx-font-size: 20;");

            Region toggleSwitch = new Region(); // Switch background
            toggleSwitch.setId("toggle-switch");
            
            Region handle = new Region();
            handle.setId("handle");

            StackPane switchContainer = new StackPane(toggleSwitch, handle);
            switchContainer.setId("switch-container");
            this.setSpacing(10);
            this.getChildren().addAll(moonIcon, switchContainer, sunIcon);
            this.setId("toggle-container");
            //toggleContainer.setPadding(new Insets(5));

        
    }
}
