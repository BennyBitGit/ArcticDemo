package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import se.lu.ics.models.Consultant;

/**
 * All SQL for the Consultant table. Every method opens its own connection with
 * try-with-resources, so the connection is always closed again, even after an error.
 */
public class ConsultantDao {
    private ConnectionHandler connectionHandler;

    /**
     * @throws IOException if config.properties cannot be read
     */
    public ConsultantDao() throws IOException {
        connectionHandler = new ConnectionHandler();
    }

    /**
     * Saves a new consultant. The database creates the EmployeeId.
     */
    public void insertConsultant(Consultant consultant) {
        String sql = "INSERT INTO Consultant (FirstName, LastName, Title) VALUES (?, ?, ?)";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, consultant.getFirstName());
            statement.setString(2, consultant.getLastName());
            statement.setString(3, consultant.getTitle());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Could not register the consultant.", e);
        }
    }

    /**
     * Finds one consultant by ID.
     *
     * @throws DaoException if no consultant has this ID
     */
    public Consultant findConsultantById(int employeeId) {
        String sql = "SELECT EmployeeId, FirstName, LastName, Title FROM Consultant WHERE EmployeeId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapToConsultant(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Could not find the consultant.", e);
        }
        throw new DaoException("No consultant with ID " + employeeId + " was found.");
    }

    /**
     * Finds all consultants with exactly this title.
     */
    public List<Consultant> findConsultantsByTitle(String title) {
        String sql = "SELECT EmployeeId, FirstName, LastName, Title FROM Consultant "
                + "WHERE Title = ? ORDER BY LastName, FirstName";
        List<Consultant> consultants = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    consultants.add(mapToConsultant(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Could not search for consultants.", e);
        }
        return consultants;
    }

    /**
     * Finds every consultant, sorted by name.
     */
    public List<Consultant> findAllConsultants() {
        String sql = "SELECT EmployeeId, FirstName, LastName, Title FROM Consultant "
                + "ORDER BY LastName, FirstName";
        List<Consultant> consultants = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                consultants.add(mapToConsultant(resultSet));
            }
        } catch (SQLException e) {
            throw new DaoException("Could not load the consultants.", e);
        }
        return consultants;
    }

    /**
     * Counts all consultants.
     */
    public int countConsultants() {
        String sql = "SELECT COUNT(*) AS ConsultantCount FROM Consultant";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt("ConsultantCount");
        } catch (SQLException e) {
            throw new DaoException("Could not count the consultants.", e);
        }
    }

    /**
     * Saves a new consultant and assigns them to a project in one transaction:
     * either both rows are saved, or neither is.
     */
    public void insertConsultantWithAssignment(Consultant consultant, int projectId, int hoursWorked) {
        // TODO:
        // 1. connection.setAutoCommit(false);
        // 2. INSERT the consultant with prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        //    and read the new EmployeeId from statement.getGeneratedKeys()
        // 3. INSERT INTO ProjectAssignment (EmployeeId, ProjectId, HoursWorked) VALUES (?, ?, ?)
        // 4. connection.commit(); and in the catch block: connection.rollback();
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the consultants that work on a given project.
     */
    public List<Consultant> findConsultantsByProject(int projectId) {
        // TODO: JOIN Consultant with ProjectAssignment, WHERE ProjectId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the consultants that work on at most three projects.
     */
    public List<Consultant> findConsultantsWithMaxThreeProjects() {
        // TODO: LEFT JOIN ProjectAssignment, GROUP BY the consultant columns,
        //       HAVING COUNT(ProjectId) <= 3
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the consultant with the most hours in total.
     */
    public Consultant findHardestWorkingConsultant() {
        // TODO: SELECT TOP 1 ... GROUP BY the consultant columns ORDER BY SUM(HoursWorked) DESC
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Saves changes to an existing consultant.
     */
    public void updateConsultant(Consultant consultant) {
        // TODO: UPDATE Consultant SET FirstName = ?, LastName = ?, Title = ? WHERE EmployeeId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Deletes a consultant. Their project assignments are deleted too (ON DELETE CASCADE).
     */
    public void deleteConsultant(int employeeId) {
        // TODO: DELETE FROM Consultant WHERE EmployeeId = ?
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Creates a Consultant object from the current row of the result set.
     */
    private Consultant mapToConsultant(ResultSet resultSet) throws SQLException {
        return new Consultant(
                resultSet.getInt("EmployeeId"),
                resultSet.getString("FirstName"),
                resultSet.getString("LastName"),
                resultSet.getString("Title"));
    }
}
