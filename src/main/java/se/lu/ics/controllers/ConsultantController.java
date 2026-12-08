package se.lu.ics.controllers;

import java.io.IOException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import se.lu.ics.data.ConsultantDao;
import se.lu.ics.data.DaoException;
import se.lu.ics.data.ProjectAssignmentDao;
import se.lu.ics.data.ProjectDao;
import se.lu.ics.models.Consultant;
import se.lu.ics.models.Project;
import se.lu.ics.util.Dialogs;
import se.lu.ics.util.InputValidator;

/**
 * Controller for the Consultants tab (ConsultantView.fxml).
 */
public class ConsultantController {
    // Warn when more than 60 % of all consultants work on the same project
    private static final double RESOURCE_WARNING_LIMIT = 0.6;
    private static final String NEW_CONSULTANT_TITLE = "New consultant";

    @FXML
    private HBox hBoxContent;
    @FXML
    private Label labelFormTitle;
    @FXML
    private TextField textFieldFirstName;
    @FXML
    private TextField textFieldLastName;
    @FXML
    private TextField textFieldTitle;
    @FXML
    private ComboBox<Project> comboBoxProject;
    @FXML
    private TextField textFieldHours;
    @FXML
    private Button buttonUpdate;
    @FXML
    private Button buttonRemove;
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
    private Label labelSelectedHours;
    @FXML
    private Label labelInfoMessage;
    @FXML
    private Label labelErrorMessage;

    private ConsultantDao consultantDao;
    private ProjectDao projectDao;
    private ProjectAssignmentDao projectAssignmentDao;

    /**
     * Runs automatically after the FXML file is loaded. The DAOs are created here and not in a
     * constructor, because the @FXML fields (like labelErrorMessage) are still null in the constructor.
     */
    @FXML
    public void initialize() {
        // Each column shows one property; "employeeId" calls getEmployeeId() and so on
        tableColumnEmployeeId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        tableColumnFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        tableColumnLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tableColumnTitle.setCellValueFactory(new PropertyValueFactory<>("title"));

        // A bound button is greyed out automatically while nothing is selected in the table
        buttonUpdate.disableProperty().bind(tableViewConsultants.getSelectionModel().selectedItemProperty().isNull());
        buttonRemove.disableProperty().bind(tableViewConsultants.getSelectionModel().selectedItemProperty().isNull());
        // The hours field is only needed when a project is chosen
        textFieldHours.disableProperty().bind(comboBoxProject.valueProperty().isNull());

        try {
            consultantDao = new ConsultantDao();
            projectDao = new ProjectDao();
            projectAssignmentDao = new ProjectAssignmentDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            hBoxContent.setDisable(true);
            return;
        }
        handleShowAllConsultants();
    }

    // ---------- Register, update and remove ----------

    @FXML
    private void handleRegisterConsultant() {
        Consultant consultant = readConsultantForm(0);
        if (consultant == null) {
            return;
        }
        Project project = comboBoxProject.getValue();

        try {
            if (project == null) {
                consultantDao.insertConsultant(consultant);
                refreshConsultants();
                displayInfoMessage(consultant + " was registered.");
            } else {
                int hours = readHours();
                if (hours < 0) {
                    return;
                }
                // Saves the consultant and the project assignment in one transaction
                consultantDao.insertConsultantWithAssignment(consultant, project.getProjectId(), hours);
                refreshConsultants();
                displayInfoMessage(consultant + " was registered and added to " + project.getName() + ".");
                warnIfProjectTooLarge(project);
            }
            handleClearForm();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateConsultant() {
        Consultant selected = tableViewConsultants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            displayErrorMessage("Select the consultant to update in the table first.");
            return;
        }
        Consultant consultant = readConsultantForm(selected.getEmployeeId());
        if (consultant == null) {
            return;
        }

        try {
            consultantDao.updateConsultant(consultant);
            refreshConsultants();
            handleClearForm();
            displayInfoMessage(consultant + " was updated.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleRemoveConsultant() {
        Consultant selected = tableViewConsultants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            displayErrorMessage("Select the consultant to remove in the table first.");
            return;
        }
        if (!Dialogs.confirm("Remove " + selected + "? They are also removed from all their projects.")) {
            return;
        }

        try {
            consultantDao.deleteConsultant(selected.getEmployeeId());
            handleClearForm();
            refreshConsultants();
            displayInfoMessage(selected + " was removed.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleClearForm() {
        textFieldFirstName.clear();
        textFieldLastName.clear();
        textFieldTitle.clear();
        textFieldHours.clear();
        comboBoxProject.setValue(null);
        tableViewConsultants.getSelectionModel().clearSelection();
        labelFormTitle.setText(NEW_CONSULTANT_TITLE);
        labelSelectedHours.setText("");
    }

    @FXML
    private void handleClearProjectChoice() {
        comboBoxProject.setValue(null);
        textFieldHours.clear();
    }

    /**
     * Runs when the user clicks a row or moves with the arrow keys:
     * copies the consultant into the form and shows their hours.
     */
    @FXML
    private void handleConsultantSelected() {
        Consultant selected = tableViewConsultants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        labelFormTitle.setText("Editing " + selected + " (ID " + selected.getEmployeeId() + ")");
        textFieldFirstName.setText(selected.getFirstName());
        textFieldLastName.setText(selected.getLastName());
        textFieldTitle.setText(selected.getTitle());

        try {
            int hours = projectAssignmentDao.getTotalHoursByConsultant(selected.getEmployeeId());
            labelSelectedHours.setText("Total hours for " + selected + ": " + hours);
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    /**
     * Runs every time the project list opens, so new projects from the Projects tab show up.
     */
    @FXML
    private void handleLoadProjects() {
        Project chosen = comboBoxProject.getValue();
        try {
            List<Project> projects = projectDao.findAllProjects();
            comboBoxProject.setItems(FXCollections.observableArrayList(projects));

            // Choose the same project again, if it still exists
            for (Project project : projects) {
                if (chosen != null && project.getProjectId() == chosen.getProjectId()) {
                    comboBoxProject.setValue(project);
                }
            }
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    // ---------- Search ----------

    @FXML
    private void handleFindConsultantById() {
        String text = textFieldEmployeeId.getText();
        if (!InputValidator.isWholeNumber(text)) {
            displayErrorMessage("Employee ID must be a whole number.");
            return;
        }

        try {
            Consultant consultant = consultantDao.findConsultantById(Integer.parseInt(text.trim()));
            showConsultants(List.of(consultant));
            displayInfoMessage("Found " + consultant + ".");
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
            displayInfoMessage(consultants.size() + " consultant(s) have the title " + title + ".");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowAllConsultants() {
        try {
            refreshConsultants();
            clearMessages();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowMaxThreeProjects() {
        try {
            showConsultants(consultantDao.findConsultantsWithMaxThreeProjects());
            displayInfoMessage("Showing consultants who work on three projects or fewer.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowHardestWorking() {
        try {
            Consultant consultant = consultantDao.findHardestWorkingConsultant();
            int hours = projectAssignmentDao.getTotalHoursByConsultant(consultant.getEmployeeId());
            showConsultants(List.of(consultant));
            displayInfoMessage(consultant + " is the hardest working consultant with " + hours + " hours.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    // ---------- Helpers ----------

    /**
     * Reads the name and title fields. Shows an error and returns null if something is missing.
     */
    private Consultant readConsultantForm(int employeeId) {
        String firstName = textFieldFirstName.getText().trim();
        String lastName = textFieldLastName.getText().trim();
        String title = textFieldTitle.getText().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || title.isEmpty()) {
            displayErrorMessage("Please fill in first name, last name and title.");
            return null;
        }
        return new Consultant(employeeId, firstName, lastName, title);
    }

    /**
     * Reads the hours field. Shows an error and returns -1 if it is not a whole number of 0 or more.
     */
    private int readHours() {
        String text = textFieldHours.getText();
        if (!InputValidator.isWholeNumber(text)) {
            displayErrorMessage("Hours must be a whole number of 0 or more.");
            return -1;
        }
        return Integer.parseInt(text.trim());
    }

    /**
     * Shows a warning if more than 60 % of all consultants now work on the project.
     */
    private void warnIfProjectTooLarge(Project project) {
        double share = projectAssignmentDao.getShareOfConsultantsOnProject(project.getProjectId());
        if (share > RESOURCE_WARNING_LIMIT) {
            Dialogs.showWarning("Project uses many resources",
                    project.getName() + " now has " + Math.round(share * 100)
                            + " % of all consultants, which is more than 60 % of the company's resources.");
        }
    }

    /**
     * Loads all consultants into the table and updates the count.
     */
    private void refreshConsultants() {
        showConsultants(consultantDao.findAllConsultants());
        labelConsultantCount.setText("Number of consultants: " + consultantDao.countConsultants());
    }

    private void showConsultants(List<Consultant> consultants) {
        tableViewConsultants.setItems(FXCollections.observableArrayList(consultants));
    }

    private void displayInfoMessage(String message) {
        labelInfoMessage.setText(message);
        labelInfoMessage.setVisible(true);
        labelErrorMessage.setVisible(false);
    }

    private void displayErrorMessage(String message) {
        labelErrorMessage.setText(message);
        labelErrorMessage.setVisible(true);
        labelInfoMessage.setVisible(false);
    }

    private void clearMessages() {
        labelInfoMessage.setVisible(false);
        labelErrorMessage.setVisible(false);
    }
}
