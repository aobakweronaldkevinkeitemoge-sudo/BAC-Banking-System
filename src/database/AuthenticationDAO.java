
package database;

import java.sql.*;
import security.PasswordUtils;

public class AuthenticationDAO {

    // Check whether a username already exists
    public boolean usernameExists(String username)
            throws SQLException {

        String sql = """
            SELECT username FROM users
            WHERE username = ?
            """;

        try (Connection connection =
                DatabaseConnection.getConnection();
                PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result =
                    statement.executeQuery()) {

                return result.next();
            }
        }
    }

    // Create login credentials for a customer
    public void registerUser(String customerId,
            String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                "Username cannot be empty");
        }

        if (password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                "Password must contain at least 8 characters");
        }

        username = username.trim();

        if (usernameExists(username)) {

            throw new IllegalArgumentException(
                "Username already exists");
        }

        String salt = PasswordUtils.generateSalt();

        String hash = PasswordUtils.hashPassword(
            password, salt);

        String sql = """
            INSERT INTO users
            (username, customer_id,
             password_hash, password_salt)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection =
                DatabaseConnection.getConnection();
                PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, customerId);
            statement.setString(3, hash);
            statement.setString(4, salt);

            statement.executeUpdate();
        }
    }

    // Verify login credentials
    public String login(String username, String password)
            throws SQLException {

        if (username == null || password == null) {
            return null;
        }

        String sql = """
            SELECT customer_id, password_hash,
                   password_salt
            FROM users
            WHERE username = ?
            """;

        try (Connection connection =
                DatabaseConnection.getConnection();
                PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1, username.trim());

            try (ResultSet result =
                    statement.executeQuery()) {

                if (result.next()) {

                    String hash =
                        result.getString("password_hash");

                    String salt =
                        result.getString("password_salt");

                    if (PasswordUtils.verifyPassword(
                            password, salt, hash)) {

                        return result.getString(
                            "customer_id");
                    }
                }
            }
        }

        return null;
    }
}
