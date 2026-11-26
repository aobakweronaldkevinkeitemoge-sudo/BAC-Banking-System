
package database;

import java.sql.*;
import java.time.YearMonth;
import java.time.LocalDateTime;

public class InterestDAO {

    // Process interest once per calendar month
    public boolean processMonthlyInterest()
            throws SQLException {

        String month = YearMonth.now().toString();

        String createTable = """
            CREATE TABLE IF NOT EXISTS interest_log (
                processed_month TEXT PRIMARY KEY
            )
            """;

        String recordMonth = """
            INSERT OR IGNORE INTO interest_log
            (processed_month)
            VALUES (?)
            """;

        String selectAccounts = """
            SELECT account_number, account_type, balance
            FROM accounts
            WHERE account_type IN
            ('Savings Account', 'Investment Account')
            """;

        String updateBalance = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
            """;

        String saveTransaction = """
            INSERT INTO transactions
            (account_number, transaction_type,
             amount, transaction_date)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Create interest tracking table
                try (Statement statement =
                        connection.createStatement()) {

                    statement.execute(createTable);
                }

                // Prevent duplicate monthly interest
                try (PreparedStatement statement =
                        connection.prepareStatement(recordMonth)) {

                    statement.setString(1, month);

                    if (statement.executeUpdate() == 0) {

                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement select =
                        connection.prepareStatement(selectAccounts);

                     PreparedStatement update =
                        connection.prepareStatement(updateBalance);

                     PreparedStatement transaction =
                        connection.prepareStatement(saveTransaction);

                     ResultSet result = select.executeQuery()) {

                    while (result.next()) {

                        String number =
                            result.getString("account_number");

                        String type =
                            result.getString("account_type");

                        double balance =
                            result.getDouble("balance");

                        double rate;

                        if (type.equals("Savings Account")) {

                            rate = 0.0005;

                        } else {

                            rate = 0.05;
                        }

                        double interest =
                            Math.round(balance * rate * 100.0)
                            / 100.0;

                        if (interest <= 0) {
                            continue;
                        }

                        double newBalance =
                            Math.round(
                                (balance + interest) * 100.0
                            ) / 100.0;

                        // Update account balance
                        update.setDouble(1, newBalance);
                        update.setString(2, number);

                        if (update.executeUpdate() != 1) {
                            throw new SQLException(
                                "Account update failed");
                        }

                        // Record interest transaction
                        transaction.setString(1, number);
                        transaction.setString(2, "Interest");
                        transaction.setDouble(3, interest);

                        transaction.setString(4,
                            LocalDateTime.now().toString());

                        transaction.executeUpdate();
                    }
                }

                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();

                throw e;
            }
        }
    }
}
