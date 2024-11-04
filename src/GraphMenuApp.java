import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GraphMenuApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create buttons for the menu
        Button selectGraphButton = new Button("Select a Graph from File");
        Button randomGraphButton = new Button("Generate a Random Graph");

        // Set action for the 'Select a Graph' button
        selectGraphButton.setOnAction(e -> {
            // Code to handle file selection logic
            System.out.println("Select a graph option chosen.");
        });

        // Set action for the 'Generate a Random Graph' button
        randomGraphButton.setOnAction(e -> {
            // Code to handle random graph generation logic
            System.out.println("Generate a random graph option chosen.");
        });

        // Layout for the buttons
        VBox vbox = new VBox(10, selectGraphButton, randomGraphButton);
        vbox.setStyle("-fx-padding: 20; -fx-alignment: center;");

        // Set up the scene and stage
        Scene scene = new Scene(vbox, 300, 200);
        primaryStage.setTitle("Graph Menu");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}