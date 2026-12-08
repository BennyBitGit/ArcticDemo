package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import se.lu.ics.models.Project;

/**
 * All SQL for the Project table.
 */
public class ProjectDao {
    private ConnectionHandler connectionHandler;

    /**
     * @throws IOException if config.properties cannot be read
     */
    public ProjectDao() throws IOException {
        connectionHandler = new ConnectionHandler();
    }

    /**
     * Saves a new project. The database creates the ProjectId. The end date may be null.
     */
    public void insertProject(Project project) {
        String sql = "INSERT INTO PROJECT (Name, StartDate, EndDate) VALUES (?, ?, ?)";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, project.getName());
            setProjectDates(statement, project, 2);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Could not register the project.", e);
        }
    }

    /**
     * Finds one project by ID.
     *
     * @throws DaoException if no project has this ID
     */
    public Project findProjectById(int projectId) {
        String sql = "SELECT ProjectId, Name, StartDate, EndDate FROM PROJECT WHERE ProjectId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, projectId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapToProject(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Could not find the project.", e);
        }
        throw new DaoException("No project with ID " + projectId + " was found.");
    }

    /**
     * Finds every project, sorted by start date.
     */
    public List<Project> findAllProjects() {
        String sql = "SELECT ProjectId, Name, StartDate, EndDate FROM PROJECT ORDER BY StartDate";
        List<Project> projects = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                projects.add(mapToProject(resultSet));
            }
        } catch (SQLException e) {
            throw new DaoException("Could not load the projects.", e);
        }
        return projects;
    }

    /**
     * Finds the projects that every consultant in the company works on.
     */
    public List<Project> findProjectsInvolvingAllConsultants() {
        // A project qualifies when its number of consultants equals the number of all consultants
        String sql = "SELECT p.ProjectId, p.Name, p.StartDate, p.EndDate "
                + "FROM PROJECT AS p "
                + "JOIN PROJECT_ASSIGNMENT AS pa ON pa.ProjectId = p.ProjectId "
                + "GROUP BY p.ProjectId, p.Name, p.StartDate, p.EndDate "
                + "HAVING COUNT(pa.EmployeeId) = (SELECT COUNT(*) FROM CONSULTANT) "
                + "ORDER BY p.StartDate";
        List<Project> projects = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                projects.add(mapToProject(resultSet));
            }
        } catch (SQLException e) {
            throw new DaoException("Could not load the projects.", e);
        }
        return projects;
    }

    /**
     * Saves new name and dates for an existing project. The ID is not changed.
     *
     * @throws DaoException if no project has this ID
     */
    public void updateProject(Project project) {
        String sql = "UPDATE PROJECT SET Name = ?, StartDate = ?, EndDate = ? WHERE ProjectId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, project.getName());
            setProjectDates(statement, project, 2);
            statement.setInt(4, project.getProjectId());

            if (statement.executeUpdate() == 0) {
                throw new DaoException("No project with ID " + project.getProjectId() + " was found.");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not update the project.", e);
        }
    }

    /**
     * Deletes a project. Its assignments and milestones are deleted too (ON DELETE CASCADE).
     *
     * @throws DaoException if no project has this ID
     */
    public void deleteProject(int projectId) {
        String sql = "DELETE FROM PROJECT WHERE ProjectId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, projectId);

            if (statement.executeUpdate() == 0) {
                throw new DaoException("No project with ID " + projectId + " was found.");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not remove the project.", e);
        }
    }

    /**
     * Puts the start date and end date into the statement, starting at parameter number firstIndex.
     * A missing end date is stored as NULL.
     */
    private void setProjectDates(PreparedStatement statement, Project project, int firstIndex)
            throws SQLException {
        statement.setDate(firstIndex, Date.valueOf(project.getStartDate()));

        if (project.getEndDate() == null) {
            statement.setNull(firstIndex + 1, Types.DATE);
        } else {
            statement.setDate(firstIndex + 1, Date.valueOf(project.getEndDate()));
        }
    }

    /**
     * Creates a Project object from the current row of the result set.
     */
    private Project mapToProject(ResultSet resultSet) throws SQLException {
        // EndDate can be NULL in the database, so check before converting it
        LocalDate endDate = null;
        Date sqlEndDate = resultSet.getDate("EndDate");
        if (sqlEndDate != null) {
            endDate = sqlEndDate.toLocalDate();
        }

        return new Project(
                resultSet.getInt("ProjectId"),
                resultSet.getString("Name"),
                resultSet.getDate("StartDate").toLocalDate(),
                endDate);
    }
}
