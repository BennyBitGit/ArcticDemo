package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
     * Finds every project, sorted by start date.
     */
    public List<Project> findAllProjects() {
        String sql = "SELECT ProjectId, Name, StartDate, EndDate FROM Project ORDER BY StartDate";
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
     * Saves a new project. The end date may be null.
     */
    public void insertProject(Project project) {
        // TODO: INSERT INTO Project (Name, StartDate, EndDate) VALUES (?, ?, ?)
        //       Use statement.setDate(2, Date.valueOf(project.getStartDate()));
        //       For a null end date use statement.setNull(3, java.sql.Types.DATE);
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds one project by ID.
     */
    public Project findProjectById(int projectId) {
        // TODO: copy the pattern from ConsultantDao.findConsultantById
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the projects that every consultant works on.
     */
    public List<Project> findProjectsInvolvingAllConsultants() {
        // TODO: GROUP BY the project columns,
        //       HAVING COUNT(DISTINCT EmployeeId) = (SELECT COUNT(*) FROM Consultant)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Saves changes to an existing project.
     */
    public void updateProject(Project project) {
        // TODO: UPDATE Project SET Name = ?, StartDate = ?, EndDate = ? WHERE ProjectId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Deletes a project. Its assignments and milestones are deleted too (ON DELETE CASCADE).
     */
    public void deleteProject(int projectId) {
        // TODO: DELETE FROM Project WHERE ProjectId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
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
