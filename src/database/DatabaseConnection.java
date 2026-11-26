package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:sqlite:banking.db";
    static {
        System.out.println("Database location: " +
            new java.io.File("banking.db").getAbsolutePath());
    }
   
    public static Connection getConnection()
            throws SQLException {

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "SQLite JDBC driver not found", e);
        }

        Connection connection =
            DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println(connection.isValid(2)
                ? "Database connected successfully!"
                : "Database connection is not valid.");

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }
}