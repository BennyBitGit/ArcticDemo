package se.lu.ics.controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
import se.lu.ics.models.ProjectAssignment;
import se.lu.ics.models.ProjectMember;
import se.lu.ics.util.Dialogs;
import se.lu.ics.util.InputValidator;

/**
 * Controller for the Projects tab (ProjectView.fxml).
 */
public class ProjectController {
    // Warn when more than 60 % of all consultants work on the same project
    private static final double RESOURCE_WARNING_LIMIT = 0.6;
    private static final String NEW_PROJECT_TITLE = "New project";
    private static final String NO_PROJECT_MEMBERS_TITLE = "Consultants on the selected project";

    @FXML
    private HBox hBoxContent;
    @FXML
    private Label labelFormTitle;
    @FXML
    private TextField textFieldName;
    @FXML
    private DatePicker datePickerStartDate;
    @FXML
    private DatePicker datePickerEndDate;
    @FXML
    private Button buttonUpdate;
    @FXML
    private Button buttonRemove;
    @FXML
    private ComboBox<Consultant> comboBoxConsultant;
    @FXML
    private TextField textFieldHours;
    @FXML
    private Button buttonAddMember;
    @FXML
    private Button buttonUpdateHours;
    @FXML
    private TextField textFieldProjectId;
    @FXML
    private TableView<Project> tableViewProjects;
    @FXML
    private TableColumn<Project, Integer> tableColumnProjectId;
    @FXML
    private TableColumn<Project, String> tableColumnName;
    @FXML
    private TableColumn<Project, LocalDate> tableColumnStartDate;
    @FXML
    private TableColumn<Project, LocalDate> tableColumnEndDate;
    @FXML
    private Label labelTotalHours;
    @FXML
    private Label labelMembersTitle;
    @FXML
    private TableView<ProjectMember> tableViewMembers;
    @FXML
    private TableColumn<ProjectMember, Integer> tableColumnMemberId;
    @FXML
    private TableColumn<ProjectMember, String> tableColumnMemberFirstName;
    @FXML
    private TableColumn<ProjectMember, String> tableColumnMemberLastName;
    @FXML
    private TableColumn<ProjectMember, String> tableColumnMemberTitle;
    @FXML
    private TableColumn<ProjectMember, Integer> tableColumnMemberHours;
    @FXML
    private Label labelInfoMessage;
    @FXML
    private Label labelErrorMessage;

    private ProjectDao projectDao;
    private ConsultantDao consultantDao;
    private ProjectAssignmentDao projectAssignmentDao;

    // The project whose consultants are shown in the lower table
    private Project shownProject;

    /**
     * Runs automatically after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        tableColumnProjectId.setCellValueFactory(new PropertyValueFactory<>("projectId"));
        tableColumnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableColumnStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        tableColumnEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        tableColumnMemberId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        tableColumnMemberFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        tableColumnMemberLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tableColumnMemberTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        tableColumnMemberHours.setCellValueFactory(new PropertyValueFactory<>("hoursWorked"));

        // A bound button is greyed out automatically while nothing is selected in its table
        buttonUpdate.disableProperty().bind(tableViewProjects.getSelectionModel().selectedItemProperty().isNull());
        buttonRemove.disableProperty().bind(tableViewProjects.getSelectionModel().selectedItemProperty().isNull());
        buttonAddMember.disableProperty().bind(tableViewProjects.getSelectionModel().selectedItemProperty().isNull());
        buttonUpdateHours.disableProperty().bind(tableViewMembers.getSelectionModel().selectedItemProperty().isNull());

        try {
            projectDao = new ProjectDao();
            consultantDao = new ConsultantDao();
            projectAssignmentDao = new ProjectAssignmentDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            hBoxContent.setDisable(true);
            return;
        }
        handleShowAllProjects();
    }

    // ---------- Register, update and remove projects ----------

    @FXML
    private void handleRegisterProject() {
        Project project = readProjectForm(0);
        if (project == null) {
            return;
        }

        try {
            projectDao.insertProject(project);
            refreshProjects();
            handleClearForm();
            displayInfoMessage(project.getName() + " was registered.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateProject() {
        Project selected = tableViewProjects.getSelectionModel().getSelectedItem();
        if (selected == null) {
            displayErrorMessage("Select the project to update in the table first.");
            return;
        }
        Project project = readProjectForm(selected.getProjectId());
        if (project == null) {
            return;
        }

        try {
            projectDao.updateProject(project);
            refreshProjects();
            handleClearForm();
            displayInfoMessage(project.getName() + " was updated.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleRemoveProject() {
        Project selected = tableViewProjects.getSelectionModel().getSelectedItem();
        if (selected == null) {
            displayErrorMessage("Select the project to remove in the table first.");
            return;
        }
        if (!Dialogs.confirm("Remove " + selected.getName()
                + "? Its milestones and consultant assignments are removed too.")) {
            return;
        }

        try {
            projectDao.deleteProject(selected.getProjectId());
            handleClearForm();
            refreshProjects();
            displayInfoMessage(selected.getName() + " was removed.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleClearForm() {
        textFieldName.clear();
        datePickerStartDate.setValue(null);
        datePickerEndDate.setValue(null);
        tableViewProjects.getSelectionModel().clearSelection();
        labelFormTitle.setText(NEW_PROJECT_TITLE);
        clearMembers();
    }

    @FXML
    private void handleClearEndDate() {
        datePickerEndDate.setValue(null);
    }

    /**
     * Runs when the user clicks a project row or moves with the arrow keys:
     * copies the project into the form and shows its consultants.
     */
    @FXML
    private void handleProjectSelected() {
        Project selected = tableViewProjects.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        labelFormTitle.setText("Editing " + selected.getName() + " (ID " + selected.getProjectId() + ")");
        textFieldName.setText(selected.getName());
        datePickerStartDate.setValue(selected.getStartDate());
        datePickerEndDate.setValue(selected.getEndDate());

        try {
            showMembers(selected);
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    // ---------- Search ----------

    @FXML
    private void handleFindProjectById() {
        String text = textFieldProjectId.getText();
        if (!InputValidator.isWholeNumber(text)) {
            displayErrorMessage("Project ID must be a whole number.");
            return;
        }

        try {
            Project project = projectDao.findProjectById(Integer.parseInt(text.trim()));
            tableViewProjects.setItems(FXCollections.observableArrayList(project));
            tableViewProjects.getSelectionModel().select(project);
            handleProjectSelected();
            displayInfoMessage("Found " + project.getName() + ".");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowAllProjects() {
        try {
            refreshProjects();
            clearMessages();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowProjectsWithAllConsultants() {
        try {
            List<Project> projects = projectDao.findProjectsInvolvingAllConsultants();
            tableViewProjects.setItems(FXCollections.observableArrayList(projects));
            clearMembers();
            displayInfoMessage(projects.size() + " project(s) involve every consultant.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    // ---------- Consultants on the selected project ----------

    /**
     * Runs every time the consultant list opens, so new consultants show up.
     */
    @FXML
    private void handleLoadConsultants() {
        Consultant chosen = comboBoxConsultant.getValue();
        try {
            List<Consultant> consultants = consultantDao.findAllConsultants();
            comboBoxConsultant.setItems(FXCollections.observableArrayList(consultants));

            // Choose the same consultant again, if they still exist
            for (Consultant consultant : consultants) {
                if (chosen != null && consultant.getEmployeeId() == chosen.getEmployeeId()) {
                    comboBoxConsultant.setValue(consultant);
                }
            }
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleAddConsultantToProject() {
        Consultant consultant = comboBoxConsultant.getValue();
        if (shownProject == null || consultant == null) {
            displayErrorMessage("Select a project in the table and choose a consultant first.");
            return;
        }
        int hours = readHours();
        if (hours < 0) {
            return;
        }

        try {
            projectAssignmentDao.insertAssignment(
                    new ProjectAssignment(consultant.getEmployeeId(), shownProject.getProjectId(), hours));
            showMembers(shownProject);
            refreshTotalHours();
            comboBoxConsultant.setValue(null);
            textFieldHours.clear();
            displayInfoMessage(consultant + " was added to " + shownProject.getName() + ".");
            warnIfProjectTooLarge(shownProject);
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateHours() {
        ProjectMember member = tableViewMembers.getSelectionModel().getSelectedItem();
        if (shownProject == null || member == null) {
            displayErrorMessage("Click a consultant in the lower table first.");
            return;
        }
        int hours = readHours();
        if (hours < 0) {
            return;
        }

        try {
            projectAssignmentDao.updateHoursWorked(member.getEmployeeId(), shownProject.getProjectId(), hours);
            showMembers(shownProject);
            refreshTotalHours();
            textFieldHours.clear();
            displayInfoMessage("The hours for " + member + " were updated to " + hours + ".");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    /**
     * Runs when the user clicks a consultant in the lower table: puts their hours in the hours field.
     */
    @FXML
    private void handleMemberSelected() {
        ProjectMember member = tableViewMembers.getSelectionModel().getSelectedItem();
        if (member != null) {
            textFieldHours.setText(String.valueOf(member.getHoursWorked()));
        }
    }

    // ---------- Helpers ----------

    /**
     * Reads the name and date fields. Shows an error and returns null if something is wrong.
     */
    private Project readProjectForm(int projectId) {
        String name = textFieldName.getText().trim();
        LocalDate startDate = datePickerStartDate.getValue();
        LocalDate endDate = datePickerEndDate.getValue();

        if (name.isEmpty() || startDate == null) {
            displayErrorMessage("Please fill in a name and a start date. The end date is optional.");
            return null;
        }
        if (endDate != null && endDate.isBefore(startDate)) {
            displayErrorMessage("The end date cannot be before the start date.");
            return null;
        }
        return new Project(projectId, name, startDate, endDate);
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
     * Loads all projects into the upper table and updates the total hours.
     */
    private void refreshProjects() {
        tableViewProjects.setItems(FXCollections.observableArrayList(projectDao.findAllProjects()));
        clearMembers();
        refreshTotalHours();
    }

    private void refreshTotalHours() {
        labelTotalHours.setText("Total hours on all projects: " + projectAssignmentDao.getTotalHours());
    }

    /**
     * Shows the consultants of a project in the lower table.
     */
    private void showMembers(Project project) {
        shownProject = project;
        labelMembersTitle.setText("Consultants on " + project.getName());
        tableViewMembers.setItems(FXCollections.observableArrayList(
                projectAssignmentDao.findMembersByProject(project.getProjectId())));
    }

    private void clearMembers() {
        shownProject = null;
        labelMembersTitle.setText(NO_PROJECT_MEMBERS_TITLE);
        tableViewMembers.getItems().clear();
        textFieldHours.clear();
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
