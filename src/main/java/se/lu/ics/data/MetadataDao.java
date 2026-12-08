package se.lu.ics.data;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import se.lu.ics.models.TableRowCount;

/**
 * Questions about the database itself (tables, columns, constraints) instead of its data.
 * The finished SQL for every question is in sql/metadata_queries.sql.
 */
public class MetadataDao {
    private ConnectionHandler connectionHandler;

    /**
     * @throws IOException if config.properties cannot be read
     */
    public MetadataDao() throws IOException {
        connectionHandler = new ConnectionHandler();
    }

    /**
     * Finds every column in our four tables, written as "Table.Column".
     */
    public List<String> findAllColumnNames() {
        String sql = "SELECT TABLE_NAME, COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_NAME IN ('Consultant', 'Project', 'ProjectAssignment', 'Milestone') "
                + "ORDER BY TABLE_NAME, ORDINAL_POSITION";
        List<String> columnNames = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                columnNames.add(resultSet.getString("TABLE_NAME") + "." + resultSet.getString("COLUMN_NAME"));
            }
        } catch (SQLException e) {
            throw new DaoException("Could not load the column names.", e);
        }
        return columnNames;
    }

    /**
     * Finds the names of all primary key constraints.
     */
    public List<String> findPrimaryKeyNames() {
        // TODO: copy the query from sql/metadata_queries.sql and follow findAllColumnNames
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the names of all check constraints.
     */
    public List<String> findCheckConstraintNames() {
        // TODO: copy the query from sql/metadata_queries.sql and follow findAllColumnNames
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the columns in the Consultant table that are not of type int.
     */
    public List<String> findNonIntegerConsultantColumns() {
        // TODO: copy the query from sql/metadata_queries.sql and follow findAllColumnNames
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Finds the table with the most rows.
     */
    public TableRowCount findLargestTable() {
        // TODO: copy the query from sql/metadata_queries.sql,
        //       then return new TableRowCount(tableName, rowCount)
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
