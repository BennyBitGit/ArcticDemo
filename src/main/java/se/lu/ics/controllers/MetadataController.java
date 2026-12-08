package se.lu.ics.controllers;

import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import se.lu.ics.data.DaoException;
import se.lu.ics.data.MetadataDao;

/**
 * Controller for the Metadata tab (MetadataView.fxml).
 * Add one button and one handler per metadata question, like handleShowColumnNames.
 */
public class MetadataController {
    @FXML
    private VBox vBoxContent;
    @FXML
    private ListView<String> listViewMetadata;
    @FXML
    private Label labelErrorMessage;

    private MetadataDao metadataDao;

    /**
     * Runs automatically after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        try {
            metadataDao = new MetadataDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            vBoxContent.setDisable(true);
        }
    }

    @FXML
    private void handleShowColumnNames() {
        try {
            listViewMetadata.setItems(FXCollections.observableArrayList(metadataDao.findAllColumnNames()));
            clearErrorMessage();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    private void displayErrorMessage(String message) {
        labelErrorMessage.setText(message);
    }

    private void clearErrorMessage() {
        labelErrorMessage.setText("");
    }
}
