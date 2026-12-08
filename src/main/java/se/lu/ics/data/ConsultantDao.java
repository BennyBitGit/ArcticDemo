package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
        String sql = "INSERT INTO CONSULTANT (FirstName, LastName, Title) VALUES (?, ?, ?)";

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
     * Saves a new consultant and adds them to a project in one transaction:
     * either both rows are saved, or neither is.
     */
    public void insertConsultantWithAssignment(Consultant consultant, int projectId, int hoursWorked) {
        String consultantSql = "INSERT INTO CONSULTANT (FirstName, LastName, Title) VALUES (?, ?, ?)";
        String assignmentSql = "INSERT INTO PROJECT_ASSIGNMENT (EmployeeId, ProjectId, HoursWorked) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = connectionHandler.getConnection()) {
            // Turn off auto-commit so nothing is saved until we call commit()
            connection.setAutoCommit(false);

            try (PreparedStatement consultantStatement =
                            connection.prepareStatement(consultantSql, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement assignmentStatement = connection.prepareStatement(assignmentSql)) {
                consultantStatement.setString(1, consultant.getFirstName());
                consultantStatement.setString(2, consultant.getLastName());
                consultantStatement.setString(3, consultant.getTitle());
                consultantStatement.executeUpdate();

                // Read the EmployeeId that the database just created
                int employeeId;
                try (ResultSet generatedKeys = consultantStatement.getGeneratedKeys()) {
                    generatedKeys.next();
                    employeeId = generatedKeys.getInt(1);
                }

                assignmentStatement.setInt(1, employeeId);
                assignmentStatement.setInt(2, projectId);
                assignmentStatement.setInt(3, hoursWorked);
                assignmentStatement.executeUpdate();

                connection.commit();
            } catch (SQLException e) {
                // Something failed: undo the consultant insert as well
                connection.rollback();
                throw e;
            }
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
        String sql = "SELECT EmployeeId, FirstName, LastName, Title FROM CONSULTANT WHERE EmployeeId = ?";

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
        String sql = "SELECT EmployeeId, FirstName, LastName, Title FROM CONSULTANT "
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
        String sql = "SELECT EmployeeId, FirstName, LastName, Title FROM CONSULTANT "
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
        String sql = "SELECT COUNT(*) AS ConsultantCount FROM CONSULTANT";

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
     * Finds the consultants that work on three projects or fewer, including those on none.
     */
    public List<Consultant> findConsultantsWithMaxThreeProjects() {
        // LEFT JOIN keeps consultants without any project; COUNT(pa.ProjectId) is then 0
        String sql = "SELECT c.EmployeeId, c.FirstName, c.LastName, c.Title "
                + "FROM CONSULTANT AS c "
                + "LEFT JOIN PROJECT_ASSIGNMENT AS pa ON pa.EmployeeId = c.EmployeeId "
                + "GROUP BY c.EmployeeId, c.FirstName, c.LastName, c.Title "
                + "HAVING COUNT(pa.ProjectId) <= 3 "
                + "ORDER BY c.LastName, c.FirstName";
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
     * Finds the consultant with the most hours in total, across all projects.
     *
     * @throws DaoException if nobody has worked any hours yet
     */
    public Consultant findHardestWorkingConsultant() {
        String sql = "SELECT TOP 1 c.EmployeeId, c.FirstName, c.LastName, c.Title "
                + "FROM CONSULTANT AS c "
                + "JOIN PROJECT_ASSIGNMENT AS pa ON pa.EmployeeId = c.EmployeeId "
                + "GROUP BY c.EmployeeId, c.FirstName, c.LastName, c.Title "
                + "ORDER BY SUM(pa.HoursWorked) DESC";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return mapToConsultant(resultSet);
            }
        } catch (SQLException e) {
            throw new DaoException("Could not find the hardest working consultant.", e);
        }
        throw new DaoException("No consultant has been added to a project yet.");
    }

    /**
     * Saves new name and title for an existing consultant. The ID is not changed.
     *
     * @throws DaoException if no consultant has this ID
     */
    public void updateConsultant(Consultant consultant) {
        String sql = "UPDATE CONSULTANT SET FirstName = ?, LastName = ?, Title = ? WHERE EmployeeId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, consultant.getFirstName());
            statement.setString(2, consultant.getLastName());
            statement.setString(3, consultant.getTitle());
            statement.setInt(4, consultant.getEmployeeId());

            // executeUpdate returns how many rows were changed
            if (statement.executeUpdate() == 0) {
                throw new DaoException("No consultant with ID " + consultant.getEmployeeId() + " was found.");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not update the consultant.", e);
        }
    }

    /**
     * Deletes a consultant. Their project assignments are deleted too (ON DELETE CASCADE).
     *
     * @throws DaoException if no consultant has this ID
     */
    public void deleteConsultant(int employeeId) {
        String sql = "DELETE FROM CONSULTANT WHERE EmployeeId = ?";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);

            if (statement.executeUpdate() == 0) {
                throw new DaoException("No consultant with ID " + employeeId + " was found.");
            }
        } catch (SQLException e) {
            throw new DaoException("Could not remove the consultant.", e);
        }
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
