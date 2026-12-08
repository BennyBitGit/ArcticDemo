package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import se.lu.ics.models.ProjectAssignment;

/**
 * All SQL for the ProjectAssignment table (which consultant works on which project).
 */
public class ProjectAssignmentDao {
    private ConnectionHandler connectionHandler;

    /**
     * @throws IOException if config.properties cannot be read
     */
    public ProjectAssignmentDao() throws IOException {
        connectionHandler = new ConnectionHandler();
    }

    /**
     * Adds up the hours of all consultants on all projects.
     */
    public int getTotalHours() {
        // COALESCE turns NULL into 0 when the table is empty
        String sql = "SELECT COALESCE(SUM(HoursWorked), 0) AS TotalHours FROM ProjectAssignment";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt("TotalHours");
        } catch (SQLException e) {
            throw new DaoException("Could not calculate the total hours.", e);
        }
    }

    /**
     * Assigns a consultant to a project.
     */
    public void insertAssignment(ProjectAssignment assignment) {
        // TODO: INSERT INTO ProjectAssignment (EmployeeId, ProjectId, HoursWorked) VALUES (?, ?, ?)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Changes the hours a consultant has worked on a project.
     */
    public void updateHoursWorked(int employeeId, int projectId, int hoursWorked) {
        // TODO: UPDATE ProjectAssignment SET HoursWorked = ? WHERE EmployeeId = ? AND ProjectId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Adds up the hours of one consultant on all their projects.
     */
    public int getTotalHoursByConsultant(int employeeId) {
        // TODO: like getTotalHours, but with WHERE EmployeeId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Calculates how many percent of a project's hours one consultant has worked.
     */
    public double getConsultantShareOfProject(int employeeId, int projectId) {
        // TODO: consultant's hours on the project / all hours on the project * 100
        //       Watch out for division by zero when the project has no hours.
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
