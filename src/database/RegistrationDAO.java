
package database;

import java.sql.*;
import model.Customer;
import security.PasswordUtils;

public class RegistrationDAO {

    public void register(Customer customer,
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

        String salt = PasswordUtils.generateSalt();

        String hash = PasswordUtils.hashPassword(
            password, salt);

        String customerSQL = """
            INSERT INTO customers
            (customer_id, first_name, surname,
             address, contact_details, employed)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String userSQL = """
            INSERT INTO users
            (username, customer_id,
             password_hash, password_salt)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement customerStatement =
                    connection.prepareStatement(customerSQL);

                 PreparedStatement userStatement =
                    connection.prepareStatement(userSQL)) {

                // Save customer details
                customerStatement.setString(1,
                    customer.getCustomerId());

                customerStatement.setString(2,
                    customer.getFirstName());

                customerStatement.setString(3,
                    customer.getSurname());

                customerStatement.setString(4,
                    customer.getAddress());

                customerStatement.setString(5,
                    customer.getContactDetails());

                customerStatement.setBoolean(6,
                    customer.isEmployed());

                customerStatement.executeUpdate();

                // Save login credentials
                userStatement.setString(1, username);

                userStatement.setString(2,
                    customer.getCustomerId());

                userStatement.setString(3, hash);

                userStatement.setString(4, salt);

                userStatement.executeUpdate();

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();

                throw e;
            }
        }
    }
}
