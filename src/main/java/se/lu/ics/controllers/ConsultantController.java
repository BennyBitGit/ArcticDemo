package se.lu.ics.controllers;

import java.io.IOException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import se.lu.ics.data.ConsultantDao;
import se.lu.ics.data.DaoException;
import se.lu.ics.models.Consultant;

/**
 * Controller for the Consultants tab (ConsultantView.fxml).
 */
public class ConsultantController {
    @FXML
    private VBox vBoxContent;
    @FXML
    private TextField textFieldFirstName;
    @FXML
    private TextField textFieldLastName;
    @FXML
    private TextField textFieldTitle;
    @FXML
    private TextField textFieldEmployeeId;
    @FXML
    private TextField textFieldSearchTitle;
    @FXML
    private TableView<Consultant> tableViewConsultants;
    @FXML
    private TableColumn<Consultant, Integer> tableColumnEmployeeId;
    @FXML
    private TableColumn<Consultant, String> tableColumnFirstName;
    @FXML
    private TableColumn<Consultant, String> tableColumnLastName;
    @FXML
    private TableColumn<Consultant, String> tableColumnTitle;
    @FXML
    private Label labelConsultantCount;
    @FXML
    private Label labelErrorMessage;

    private ConsultantDao consultantDao;

    /**
     * Runs automatically after the FXML file is loaded. The DAO is created here and not in a
     * constructor, because the @FXML fields (like labelErrorMessage) are still null in the constructor.
     */
    @FXML
    public void initialize() {
        // Each column shows one property; "employeeId" calls getEmployeeId() and so on
        tableColumnEmployeeId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        tableColumnFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        tableColumnLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tableColumnTitle.setCellValueFactory(new PropertyValueFactory<>("title"));

        try {
            consultantDao = new ConsultantDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            vBoxContent.setDisable(true);
            return;
        }
        handleShowAllConsultants();
    }

    @FXML
    private void handleRegisterConsultant() {
        String firstName = textFieldFirstName.getText().trim();
        String lastName = textFieldLastName.getText().trim();
        String title = textFieldTitle.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || title.isEmpty()) {
            displayErrorMessage("Please fill in first name, last name and title.");
            return;
        }

        try {
            consultantDao.insertConsultant(new Consultant(firstName, lastName, title));
            textFieldFirstName.clear();
            textFieldLastName.clear();
            textFieldTitle.clear();
            handleShowAllConsultants();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleFindConsultantById() {
        int employeeId;
        try {
            employeeId = Integer.parseInt(textFieldEmployeeId.getText().trim());
        } catch (NumberFormatException e) {
            displayErrorMessage("Employee ID must be a whole number.");
            return;
        }

        try {
            Consultant consultant = consultantDao.findConsultantById(employeeId);
            showConsultants(List.of(consultant));
            clearErrorMessage();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleFindConsultantsByTitle() {
        String title = textFieldSearchTitle.getText().trim();
        if (title.isEmpty()) {
            displayErrorMessage("Please write a title to search for.");
            return;
        }

        try {
            List<Consultant> consultants = consultantDao.findConsultantsByTitle(title);
            showConsultants(consultants);
            if (consultants.isEmpty()) {
                displayErrorMessage("No consultants have the title " + title + ".");
            } else {
                clearErrorMessage();
            }
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowAllConsultants() {
        try {
            showConsultants(consultantDao.findAllConsultants());
            labelConsultantCount.setText("Number of consultants: " + consultantDao.countConsultants());
            clearErrorMessage();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    /**
     * Puts a list of consultants into the table.
     */
    private void showConsultants(List<Consultant> consultants) {
        tableViewConsultants.setItems(FXCollections.observableArrayList(consultants));
    }

    private void displayErrorMessage(String message) {
        labelErrorMessage.setText(message);
    }

    private void clearErrorMessage() {
        labelErrorMessage.setText("");
    }
}
