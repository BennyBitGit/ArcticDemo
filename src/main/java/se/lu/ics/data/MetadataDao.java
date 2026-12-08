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
 * The same queries are also in sql/metadata_queries.sql.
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
     * Finds every column in the database, written as "Table.Column".
     */
    public List<String> findAllColumnNames() {
        String sql = "SELECT TABLE_NAME + '.' + COLUMN_NAME AS ColumnName "
                + "FROM INFORMATION_SCHEMA.COLUMNS "
                + "ORDER BY TABLE_NAME, ORDINAL_POSITION";
        return findNames(sql, "ColumnName", "Could not load the column names.");
    }

    /**
     * Finds the names of all primary key constraints.
     */
    public List<String> findPrimaryKeyNames() {
        String sql = "SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS "
                + "WHERE CONSTRAINT_TYPE = 'PRIMARY KEY' "
                + "ORDER BY CONSTRAINT_NAME";
        return findNames(sql, "CONSTRAINT_NAME", "Could not load the primary keys.");
    }

    /**
     * Finds the names of all check constraints.
     */
    public List<String> findCheckConstraintNames() {
        String sql = "SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS "
                + "ORDER BY CONSTRAINT_NAME";
        return findNames(sql, "CONSTRAINT_NAME", "Could not load the check constraints.");
    }

    /**
     * Finds the columns in the Consultant table that are not of type int.
     */
    public List<String> findNonIntegerConsultantColumns() {
        String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_NAME = 'CONSULTANT' AND DATA_TYPE <> 'int' "
                + "ORDER BY ORDINAL_POSITION";
        return findNames(sql, "COLUMN_NAME", "Could not load the Consultant columns.");
    }

    /**
     * Finds the table with the most rows.
     *
     * @throws DaoException if the database has no tables
     */
    public TableRowCount findLargestTable() {
        // sys.partitions knows the row count of every table; index_id 0 or 1 is the table itself
        String sql = "SELECT TOP 1 t.name AS TableName, SUM(p.rows) AS NumberOfRows "
                + "FROM sys.tables AS t "
                + "JOIN sys.partitions AS p ON p.object_id = t.object_id "
                + "WHERE p.index_id IN (0, 1) "
                + "GROUP BY t.name "
                + "ORDER BY NumberOfRows DESC";

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return new TableRowCount(resultSet.getString("TableName"), resultSet.getInt("NumberOfRows"));
            }
        } catch (SQLException e) {
            throw new DaoException("Could not find the largest table.", e);
        }
        throw new DaoException("The database has no tables.");
    }

    /**
     * Runs a query that returns one text column and collects the values in a list.
     * All the "find names" methods above use this, so the JDBC code is only written once.
     */
    private List<String> findNames(String sql, String columnLabel, String errorMessage) {
        List<String> names = new ArrayList<>();

        try (Connection connection = connectionHandler.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                names.add(resultSet.getString(columnLabel));
            }
        } catch (SQLException e) {
            throw new DaoException(errorMessage, e);
        }
        return names;
    }
}
