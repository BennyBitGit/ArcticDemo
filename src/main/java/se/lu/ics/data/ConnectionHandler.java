package se.lu.ics.data;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Reads the database settings from config.properties and opens connections to the database.
 * The settings live in a file (not in the code) so the password never ends up on GitHub.
 */
public class ConnectionHandler {
    private static final String PROPERTIES_FILE_PATH = "/config/config.properties";

    private String connectionUrl;

    /**
     * Reads config.properties and builds the connection URL.
     *
     * @throws IOException if config.properties is missing or cannot be read
     */
    public ConnectionHandler() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = getClass().getResourceAsStream(PROPERTIES_FILE_PATH)) {
            if (input == null) {
                throw new IOException("Could not find src/main/resources" + PROPERTIES_FILE_PATH
                        + ". Copy config.properties.example to config.properties and fill in your values.");
            }
            properties.load(input);
        }

        String server = properties.getProperty("database.server");
        String port = properties.getProperty("database.port");
        String databaseName = properties.getProperty("database.name");
        String user = properties.getProperty("database.user");
        String password = properties.getProperty("database.password");

        connectionUrl = "jdbc:sqlserver://" + server + ":" + port + ";"
                + "database=" + databaseName + ";"
                + "user=" + user + ";"
                + "password=" + password + ";"
                + "encrypt=true;"
                + "trustServerCertificate=true;";
    }

    /**
     * Opens a new connection. Close it when you are done, preferably with try-with-resources.
     *
     * @return an open connection to the database
     * @throws SQLException if the database cannot be reached or the login fails
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(connectionUrl);
    }
}
