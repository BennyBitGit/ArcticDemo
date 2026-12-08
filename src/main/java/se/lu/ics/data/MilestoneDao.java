package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import se.lu.ics.models.Milestone;

/**
 * All SQL for the Milestone table.
 */
public class MilestoneDao {
    private ConnectionHandler connectionHandler;

    /**
     * @throws IOException if config.properties cannot be read
     */
    public MilestoneDao() throws IOException {
        connectionHandler = new ConnectionHandler();
    }

    /**
     * Saves a new milestone for a project. The database creates the MilestoneId.
     */
    public void insertMilestone(Milestone milestone) {
        String sql = "INSERT INTO MILESTONE (ProjectId, Name, Date) VALUES (?, ?, ?)";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, milestone.getProjectId());
            statement.setString(2, milestone.getName());
            statement.setDate(3, Date.valueOf(milestone.getDate()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Could not add the milestone.", e);
        }
    }

    /**
     * Finds the milestones of one project, sorted by date.
     */
    public List<Milestone> findMilestonesByProject(int projectId) {
        String sql = "SELECT MilestoneId, ProjectId, Name, Date FROM MILESTONE "
                + "WHERE ProjectId = ? ORDER BY Date";
        List<Milestone> milestones = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, projectId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    milestones.add(mapToMilestone(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Could not load the milestones.", e);
        }
        return milestones;
    }

    /**
     * Counts the milestones of one project.
     */
    public int countMilestonesByProject(int projectId) {
        String sql = "SELECT COUNT(*) AS MilestoneCount FROM MILESTONE WHERE ProjectId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, projectId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt("MilestoneCount");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not count the milestones.", e);
        }
    }

    /**
     * Deletes a milestone.
     *
     * @throws DaoException if no milestone has this ID
     */
    public void deleteMilestone(int milestoneId) {
        String sql = "DELETE FROM MILESTONE WHERE MilestoneId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, milestoneId);

            if (statement.executeUpdate() == 0) {
                throw new DaoException("No milestone with ID " + milestoneId + " was found.");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not remove the milestone.", e);
        }
    }

    /**
     * Creates a Milestone object from the current row of the result set.
     */
    private Milestone mapToMilestone(ResultSet resultSet) throws SQLException {
        return new Milestone(
                resultSet.getInt("MilestoneId"),
                resultSet.getInt("ProjectId"),
                resultSet.getString("Name"),
                resultSet.getDate("Date").toLocalDate());
    }
}
