package com.example;

import java.io.IOException;
import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }

    @FXML
    private void switchToThird() throws IOException {
        App.setRoot("noUndo");
    }

    @FXML
    private void switchToFourth() throws IOException {
        App.setRoot("Timer");
    }
}
