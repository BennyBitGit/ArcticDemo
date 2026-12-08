package se.lu.ics.controllers;

import java.io.IOException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import se.lu.ics.data.DaoException;
import se.lu.ics.data.MetadataDao;
import se.lu.ics.models.TableRowCount;

/**
 * Controller for the Metadata tab (MetadataView.fxml). Each button shows the answer
 * to one metadata question in the list.
 */
public class MetadataController {
    @FXML
    private HBox hBoxContent;
    @FXML
    private Label labelResultTitle;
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
            hBoxContent.setDisable(true);
        }
    }

    @FXML
    private void handleShowColumnNames() {
        try {
            showResult("All columns in the database", metadataDao.findAllColumnNames());
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowPrimaryKeys() {
        try {
            showResult("All primary key constraints", metadataDao.findPrimaryKeyNames());
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowCheckConstraints() {
        try {
            showResult("All check constraints", metadataDao.findCheckConstraintNames());
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowNonIntegerColumns() {
        try {
            showResult("Columns in Consultant that are not of type INTEGER",
                    metadataDao.findNonIntegerConsultantColumns());
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowLargestTable() {
        try {
            TableRowCount largestTable = metadataDao.findLargestTable();
            showResult("The table with the most rows", List.of(largestTable.toString()));
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    /**
     * Shows a heading and a list of results.
     */
    private void showResult(String title, List<String> rows) {
        labelResultTitle.setText(title + " (" + rows.size() + " rows)");
        listViewMetadata.setItems(FXCollections.observableArrayList(rows));
        labelErrorMessage.setVisible(false);
    }

    private void displayErrorMessage(String message) {
        labelErrorMessage.setText(message);
        labelErrorMessage.setVisible(true);
    }
}
