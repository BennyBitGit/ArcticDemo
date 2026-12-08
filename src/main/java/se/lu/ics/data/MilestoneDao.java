package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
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
     * Finds the milestones of one project, sorted by date.
     */
    public List<Milestone> findMilestonesByProject(int projectId) {
        String sql = "SELECT MilestoneId, ProjectId, Name, MilestoneDate FROM Milestone "
                + "WHERE ProjectId = ? ORDER BY MilestoneDate";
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
     * Saves a new milestone.
     */
    public void insertMilestone(Milestone milestone) {
        // TODO: INSERT INTO Milestone (ProjectId, Name, MilestoneDate) VALUES (?, ?, ?)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Counts the milestones of one project.
     */
    public int countMilestonesByProject(int projectId) {
        // TODO: SELECT COUNT(*) FROM Milestone WHERE ProjectId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Deletes a milestone.
     */
    public void deleteMilestone(int milestoneId) {
        // TODO: DELETE FROM Milestone WHERE MilestoneId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Creates a Milestone object from the current row of the result set.
     */
    private Milestone mapToMilestone(ResultSet resultSet) throws SQLException {
        return new Milestone(
                resultSet.getInt("MilestoneId"),
                resultSet.getInt("ProjectId"),
                resultSet.getString("Name"),
                resultSet.getDate("MilestoneDate").toLocalDate());
    }
}
