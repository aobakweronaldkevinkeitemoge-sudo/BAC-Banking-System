
package database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseSetup {

    public static void createTables() throws SQLException {

        String customers = """
            CREATE TABLE IF NOT EXISTS customers (
                customer_id TEXT PRIMARY KEY,
                first_name TEXT NOT NULL,
                surname TEXT NOT NULL,
                address TEXT NOT NULL,
                contact_details TEXT NOT NULL,
                employed INTEGER NOT NULL
            )
            """;

        String accounts = """
            CREATE TABLE IF NOT EXISTS accounts (
                account_number TEXT PRIMARY KEY,
                customer_id TEXT NOT NULL,
                account_type TEXT NOT NULL,
                balance REAL NOT NULL CHECK(balance >= 0),
                employer_name TEXT,
                employer_address TEXT,
                FOREIGN KEY (customer_id)
                    REFERENCES customers(customer_id)
            )
            """;

        String transactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                account_number TEXT NOT NULL,
                transaction_type TEXT NOT NULL,
                amount REAL NOT NULL CHECK(amount > 0),
                transaction_date TEXT NOT NULL,
                FOREIGN KEY (account_number)
                    REFERENCES accounts(account_number)
            )
            """;

        String users = """
            CREATE TABLE IF NOT EXISTS users (
                username TEXT PRIMARY KEY,
                customer_id TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                password_salt TEXT NOT NULL,
                FOREIGN KEY (customer_id)
                    REFERENCES customers(customer_id)
            )
            """;

        try (Connection connection =
                DatabaseConnection.getConnection();
                Statement statement =
                connection.createStatement()) {

            connection.setAutoCommit(false);

            try {
                statement.execute(customers);
                statement.execute(accounts);
                statement.execute(transactions);
                statement.execute(users);

                connection.commit();

                System.out.println(
                    "All database tables created successfully!");

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public static void main(String[] args) {

        try {
            createTables();

            BankingDAO dao = new BankingDAO();

            var customers = dao.loadCustomers();
            var accounts = dao.loadAccounts(customers);
            var transactions = dao.loadTransactions();

            System.out.println(
                "Saved customers: " + customers.size());

            System.out.println(
                "Saved accounts: " + accounts.size());

            System.out.println(
                "Saved transactions: " + transactions.size());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
