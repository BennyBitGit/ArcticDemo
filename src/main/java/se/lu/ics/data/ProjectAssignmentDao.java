package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import se.lu.ics.models.ProjectAssignment;
import se.lu.ics.models.ProjectMember;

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
     * Adds an existing consultant to a project.
     */
    public void insertAssignment(ProjectAssignment assignment) {
        String sql = "INSERT INTO PROJECT_ASSIGNMENT (EmployeeId, ProjectId, HoursWorked) VALUES (?, ?, ?)";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, assignment.getEmployeeId());
            statement.setInt(2, assignment.getProjectId());
            statement.setInt(3, assignment.getHoursWorked());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Could not add the consultant to the project.", e);
        }
    }

    /**
     * Finds the consultants that work on a project, together with their hours on it.
     */
    public List<ProjectMember> findMembersByProject(int projectId) {
        String sql = "SELECT c.EmployeeId, c.FirstName, c.LastName, c.Title, pa.HoursWorked "
                + "FROM PROJECT_ASSIGNMENT AS pa "
                + "JOIN CONSULTANT AS c ON c.EmployeeId = pa.EmployeeId "
                + "WHERE pa.ProjectId = ? "
                + "ORDER BY c.LastName, c.FirstName";
        List<ProjectMember> members = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, projectId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    members.add(new ProjectMember(
                            resultSet.getInt("EmployeeId"),
                            resultSet.getString("FirstName"),
                            resultSet.getString("LastName"),
                            resultSet.getString("Title"),
                            resultSet.getInt("HoursWorked")));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Could not load the consultants on the project.", e);
        }
        return members;
    }

    /**
     * Changes the hours a consultant has worked on a project.
     *
     * @throws DaoException if the consultant is not on that project
     */
    public void updateHoursWorked(int employeeId, int projectId, int hoursWorked) {
        String sql = "UPDATE PROJECT_ASSIGNMENT SET HoursWorked = ? WHERE EmployeeId = ? AND ProjectId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, hoursWorked);
            statement.setInt(2, employeeId);
            statement.setInt(3, projectId);

            if (statement.executeUpdate() == 0) {
                throw new DaoException("That consultant does not work on that project.");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not update the hours.", e);
        }
    }

    /**
     * Adds up the hours of all consultants on all projects.
     */
    public int getTotalHours() {
        // COALESCE turns NULL into 0 when the table is empty
        String sql = "SELECT COALESCE(SUM(HoursWorked), 0) AS TotalHours FROM PROJECT_ASSIGNMENT";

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
     * Adds up the hours of one consultant on all their projects.
     */
    public int getTotalHoursByConsultant(int employeeId) {
        String sql = "SELECT COALESCE(SUM(HoursWorked), 0) AS TotalHours FROM PROJECT_ASSIGNMENT "
                + "WHERE EmployeeId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("TotalHours");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not calculate the consultant's hours.", e);
        }
    }

    /**
     * Calculates how large a share of all consultants work on a project, as a number
     * from 0.0 to 1.0. For example 0.75 means three out of four consultants.
     */
    public double getShareOfConsultantsOnProject(int projectId) {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM PROJECT_ASSIGNMENT WHERE ProjectId = ?) AS ProjectConsultants, "
                + "(SELECT COUNT(*) FROM CONSULTANT) AS AllConsultants";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, projectId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                int projectConsultants = resultSet.getInt("ProjectConsultants");
                int allConsultants = resultSet.getInt("AllConsultants");

                // Avoid dividing by zero when there are no consultants at all
                if (allConsultants == 0) {
                    return 0.0;
                }
                return (double) projectConsultants / allConsultants;
            }
        } catch (SQLException e) {
            throw new DaoException("Could not calculate the project's share of the consultants.", e);
        }
    }
}
