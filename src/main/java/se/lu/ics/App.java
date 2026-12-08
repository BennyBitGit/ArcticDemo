package se.lu.ics;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.lu.ics.controllers.MainController;

/**
 * Starts the ArcticByte application and shows the main window.
 */
public class App extends Application {
    private static final String MAIN_VIEW_PATH = "/fxml/MainView.fxml";
    private static final String WINDOW_TITLE = "ArcticByte";

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(MAIN_VIEW_PATH));
        Parent root = loader.load();

        // The main controller needs HostServices to open the Excel file
        MainController mainController = loader.getController();
        mainController.setHostServices(getHostServices());

        primaryStage.setTitle(WINDOW_TITLE);
        primaryStage.setScene(new Scene(root, 900, 600));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
