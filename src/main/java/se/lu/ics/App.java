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
    private static final String STYLESHEET_PATH = "/css/style.css";
    private static final String WINDOW_TITLE = "ArcticByte";

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(MAIN_VIEW_PATH));
        Parent root = loader.load();

        // The main controller needs HostServices to open the Excel file
        MainController mainController = loader.getController();
        mainController.setHostServices(getHostServices());

        Scene scene = new Scene(root, 1200, 800);
        // The stylesheet decides colours, fonts and the look of buttons for all views
        scene.getStylesheets().add(getClass().getResource(STYLESHEET_PATH).toExternalForm());

        primaryStage.setTitle(WINDOW_TITLE);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
