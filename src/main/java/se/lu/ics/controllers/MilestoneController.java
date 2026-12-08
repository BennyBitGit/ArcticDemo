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
import se.lu.ics.data.DaoException;
import se.lu.ics.data.MilestoneDao;
import se.lu.ics.data.ProjectDao;
import se.lu.ics.models.Milestone;
import se.lu.ics.models.Project;
import se.lu.ics.util.Dialogs;

/**
 * Controller for the Milestones tab (MilestoneView.fxml).
 */
public class MilestoneController {
    // Same rule as CK_Milestone_MilestoneDate in the database
    private static final LocalDate EARLIEST_MILESTONE_DATE = LocalDate.of(2022, 1, 1);

    @FXML
    private HBox hBoxContent;
    @FXML
    private ComboBox<Project> comboBoxProject;
    @FXML
    private TextField textFieldName;
    @FXML
    private DatePicker datePickerDate;
    @FXML
    private Button buttonAdd;
    @FXML
    private Label labelMilestonesTitle;
    @FXML
    private TableView<Milestone> tableViewMilestones;
    @FXML
    private TableColumn<Milestone, Integer> tableColumnMilestoneId;
    @FXML
    private TableColumn<Milestone, String> tableColumnName;
    @FXML
    private TableColumn<Milestone, LocalDate> tableColumnDate;
    @FXML
    private Label labelTablePlaceholder;
    @FXML
    private Label labelMilestoneCount;
    @FXML
    private Button buttonRemove;
    @FXML
    private Label labelInfoMessage;
    @FXML
    private Label labelErrorMessage;

    private ProjectDao projectDao;
    private MilestoneDao milestoneDao;

    // The project whose milestones are shown in the table
    private Project shownProject;

    /**
     * Runs automatically after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        tableColumnMilestoneId.setCellValueFactory(new PropertyValueFactory<>("milestoneId"));
        tableColumnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableColumnDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        // A bound button is greyed out automatically until it can be used
        buttonAdd.disableProperty().bind(comboBoxProject.valueProperty().isNull());
        buttonRemove.disableProperty().bind(tableViewMilestones.getSelectionModel().selectedItemProperty().isNull());

        try {
            projectDao = new ProjectDao();
            milestoneDao = new MilestoneDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            hBoxContent.setDisable(true);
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

    /**
     * Runs when the user picks a project in the list: shows its milestones right away.
     */
    @FXML
    private void handleProjectChosen() {
        Project project = comboBoxProject.getValue();
        if (project == null) {
            return;
        }

        try {
            showMilestones(project);
            clearMessages();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleAddMilestone() {
        if (shownProject == null) {
            displayErrorMessage("Choose a project first.");
            return;
        }
        String name = textFieldName.getText().trim();
        LocalDate date = datePickerDate.getValue();

        if (name.isEmpty() || date == null) {
            displayErrorMessage("Please fill in a name and a date for the milestone.");
            return;
        }
        if (date.isBefore(EARLIEST_MILESTONE_DATE)) {
            displayErrorMessage("A milestone cannot be dated before " + EARLIEST_MILESTONE_DATE + ".");
            return;
        }

        try {
            milestoneDao.insertMilestone(new Milestone(shownProject.getProjectId(), name, date));
            showMilestones(shownProject);
            textFieldName.clear();
            datePickerDate.setValue(null);
            displayInfoMessage(name + " was added to " + shownProject.getName() + ".");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleRemoveMilestone() {
        Milestone selected = tableViewMilestones.getSelectionModel().getSelectedItem();
        if (selected == null) {
            displayErrorMessage("Select the milestone to remove in the table first.");
            return;
        }
        if (!Dialogs.confirm("Remove the milestone " + selected.getName() + "?")) {
            return;
        }

        try {
            milestoneDao.deleteMilestone(selected.getMilestoneId());
            showMilestones(shownProject);
            displayInfoMessage(selected.getName() + " was removed.");
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    /**
     * Shows the milestones of a project in the table, and how many there are.
     */
    private void showMilestones(Project project) {
        shownProject = project;
        labelMilestonesTitle.setText("Milestones in " + project.getName());
        labelTablePlaceholder.setText(project.getName() + " has no milestones yet.");
        tableViewMilestones.setItems(FXCollections.observableArrayList(
                milestoneDao.findMilestonesByProject(project.getProjectId())));
        labelMilestoneCount.setText("Number of milestones: "
                + milestoneDao.countMilestonesByProject(project.getProjectId()));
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
