package se.lu.ics.controllers;

import java.io.FileNotFoundException;

import javafx.application.HostServices;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import se.lu.ics.util.ExcelFileOpener;

/**
 * Controller for the main window (MainView.fxml). Each tab has its own controller;
 * this one only handles the top bar.
 */
public class MainController {
    private static final String EXCEL_FILE_PATH = "excel/arcticbyte_data.xlsx";

    @FXML
    private Label labelErrorMessage;

    private HostServices hostServices;

    /**
     * Called by App after the window is loaded.
     */
    public void setHostServices(HostServices hostServices) {
        this.hostServices = hostServices;
    }

    @FXML
    private void handleOpenExcelFile() {
        try {
            ExcelFileOpener excelFileOpener = new ExcelFileOpener(hostServices);
            excelFileOpener.openFile(EXCEL_FILE_PATH);
            clearErrorMessage();
        } catch (FileNotFoundException e) {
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
