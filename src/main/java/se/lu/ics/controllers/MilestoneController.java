package se.lu.ics.controllers;

import java.io.IOException;
import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import se.lu.ics.data.DaoException;
import se.lu.ics.data.MilestoneDao;
import se.lu.ics.data.ProjectDao;
import se.lu.ics.models.Milestone;
import se.lu.ics.models.Project;

/**
 * Controller for the Milestones tab (MilestoneView.fxml).
 */
public class MilestoneController {
    @FXML
    private VBox vBoxContent;
    @FXML
    private ComboBox<Project> comboBoxProject;
    @FXML
    private TableView<Milestone> tableViewMilestones;
    @FXML
    private TableColumn<Milestone, Integer> tableColumnMilestoneId;
    @FXML
    private TableColumn<Milestone, String> tableColumnName;
    @FXML
    private TableColumn<Milestone, LocalDate> tableColumnDate;
    @FXML
    private Label labelErrorMessage;

    private ProjectDao projectDao;
    private MilestoneDao milestoneDao;

    /**
     * Runs automatically after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        tableColumnMilestoneId.setCellValueFactory(new PropertyValueFactory<>("milestoneId"));
        tableColumnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableColumnDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        try {
            projectDao = new ProjectDao();
            milestoneDao = new MilestoneDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            vBoxContent.setDisable(true);
            return;
        }
        handleRefreshProjects();
    }

    /**
     * Loads the projects into the ComboBox. The ComboBox shows Project.toString(), the name.
     */
    @FXML
    private void handleRefreshProjects() {
        try {
            comboBoxProject.setItems(FXCollections.observableArrayList(projectDao.findAllProjects()));
            clearErrorMessage();
        } catch (DaoException e) {
            displayErrorMessage(e.getMessage());
        }
    }

    @FXML
    private void handleShowMilestones() {
        Project selectedProject = comboBoxProject.getValue();
        if (selectedProject == null) {
            displayErrorMessage("Please choose a project first.");
            return;
        }

        try {
            tableViewMilestones.setItems(FXCollections.observableArrayList(
                    milestoneDao.findMilestonesByProject(selectedProject.getProjectId())));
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
