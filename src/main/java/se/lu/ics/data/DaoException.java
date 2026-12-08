package se.lu.ics.data;

import java.sql.SQLException;

/**
 * Thrown by the DAO classes when something goes wrong with the database.
 * The message is written for the user, so the controller can show it in the GUI as it is.
 */
public class DaoException extends RuntimeException {
    // SQL Server error codes (see SQLException.getErrorCode())
    private static final int ERROR_DUPLICATE_KEY = 2627;
    private static final int ERROR_DUPLICATE_UNIQUE_INDEX = 2601;
    private static final int ERROR_CONSTRAINT_BROKEN = 547;
    private static final int ERROR_VALUE_MISSING = 515;
    private static final int ERROR_LOGIN_FAILED = 18456;

    /**
     * Use this when the problem is not an SQLException, for example "no consultant found".
     */
    public DaoException(String message) {
        super(message);
    }

    /**
     * Use this in a catch block for SQLException. A short explanation of the
     * SQL error is added after your message.
     */
    public DaoException(String message, SQLException cause) {
        super(message + " " + explain(cause), cause);
    }

    /**
     * Turns an SQL Server error into a sentence that a user can understand.
     */
    private static String explain(SQLException e) {
        int errorCode = e.getErrorCode();

        if (errorCode == ERROR_DUPLICATE_KEY || errorCode == ERROR_DUPLICATE_UNIQUE_INDEX) {
            return "A row with the same key already exists.";
        }
        if (errorCode == ERROR_CONSTRAINT_BROKEN) {
            return "The data breaks a rule in the database (a foreign key or check constraint).";
        }
        if (errorCode == ERROR_VALUE_MISSING) {
            return "A required value is missing.";
        }
        if (errorCode == ERROR_LOGIN_FAILED) {
            return "Login failed. Check the user and password in config.properties.";
        }

        // SQL states that start with "08" mean the connection itself failed
        String sqlState = e.getSQLState();
        if (sqlState != null && sqlState.startsWith("08")) {
            return "Could not connect to the database. Check the server and port in config.properties.";
        }

        return "Database message: " + e.getMessage();
    }
}
