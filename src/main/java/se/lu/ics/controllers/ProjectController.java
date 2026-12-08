package se.lu.ics.controllers;

import java.io.IOException;
import java.time.LocalDate;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import se.lu.ics.data.DaoException;
import se.lu.ics.data.ProjectAssignmentDao;
import se.lu.ics.data.ProjectDao;
import se.lu.ics.models.Project;

/**
 * Controller for the Projects tab (ProjectView.fxml).
 */
public class ProjectController {
    @FXML
    private VBox vBoxContent;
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
    private Label labelErrorMessage;

    private ProjectDao projectDao;
    private ProjectAssignmentDao projectAssignmentDao;

    /**
     * Runs automatically after the FXML file is loaded.
     */
    @FXML
    public void initialize() {
        tableColumnProjectId.setCellValueFactory(new PropertyValueFactory<>("projectId"));
        tableColumnName.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableColumnStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        tableColumnEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));

        try {
            projectDao = new ProjectDao();
            projectAssignmentDao = new ProjectAssignmentDao();
        } catch (IOException e) {
            displayErrorMessage(e.getMessage());
            vBoxContent.setDisable(true);
            return;
        }
        handleShowAllProjects();
    }

    @FXML
    private void handleShowAllProjects() {
        try {
            tableViewProjects.setItems(FXCollections.observableArrayList(projectDao.findAllProjects()));
            labelTotalHours.setText("Total hours on all projects: " + projectAssignmentDao.getTotalHours());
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
