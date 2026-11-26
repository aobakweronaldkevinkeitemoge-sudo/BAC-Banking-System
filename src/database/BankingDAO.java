
package database;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class BankingDAO {

    // Save customer details
    public void saveCustomer(Customer customer)
            throws SQLException {

        String sql = """
            INSERT INTO customers
            (customer_id, first_name, surname,
             address, contact_details, employed)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection =
                DatabaseConnection.getConnection();
                PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerId());
            statement.setString(2, customer.getFirstName());
            statement.setString(3, customer.getSurname());
            statement.setString(4, customer.getAddress());
            statement.setString(5, customer.getContactDetails());
            statement.setBoolean(6, customer.isEmployed());

            statement.executeUpdate();
        }
    }

    // Save a new bank account and its initial deposit
    public void saveAccount(Customer customer, Account account)
            throws SQLException {

        String sql = """
            INSERT INTO accounts
            (account_number, customer_id, account_type,
             balance, employer_name, employer_address)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1,
                    account.getAccountNumber());

                statement.setString(2,
                    customer.getCustomerId());

                statement.setString(3,
                    account.getAccountType());

                statement.setDouble(4,
                    account.getBalance());

                if (account instanceof ChequeAccount) {

                    ChequeAccount cheque =
                        (ChequeAccount) account;

                    statement.setString(5,
                        cheque.getEmployerName());

                    statement.setString(6,
                        cheque.getEmployerAddress());

                } else {

                    statement.setNull(5, Types.VARCHAR);
                    statement.setNull(6, Types.VARCHAR);
                }

                statement.executeUpdate();

                if (account.getBalance() > 0) {

                    Transaction transaction = new Transaction(
                        account.getAccountNumber(),
                        "Deposit",
                        account.getBalance(),
                        LocalDateTime.now());

                    saveTransaction(connection, transaction);
                }

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }
        }
    }

    // Update balance and record transaction together
    public void updateBalanceAndTransaction(
            Account account, Transaction transaction)
            throws SQLException {

        String sql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
            """;

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setDouble(1,
                    account.getBalance());

                statement.setString(2,
                    account.getAccountNumber());

                int rows = statement.executeUpdate();

                if (rows != 1) {
                    throw new SQLException("Account not found");
                }

                saveTransaction(connection, transaction);

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }
        }
    }

    // Save transaction history
    private void saveTransaction(Connection connection,
            Transaction transaction) throws SQLException {

        String sql = """
            INSERT INTO transactions
            (account_number, transaction_type,
             amount, transaction_date)
            VALUES (?, ?, ?, ?)
            """;

        try (PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setString(1,
                transaction.getAccountNumber());

            statement.setString(2,
                transaction.getTransactionType());

            statement.setDouble(3,
                transaction.getAmount());

            statement.setString(4,
                transaction.getDate().toString());

            statement.executeUpdate();
        }
    }
    
    public ArrayList<Customer> loadCustomers()
            throws SQLException {

        ArrayList<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        try (Connection connection =
                DatabaseConnection.getConnection();
                Statement statement =
                connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {

                Customer customer = new Customer(
                    result.getString("customer_id"),
                    result.getString("first_name"),
                    result.getString("surname"),
                    result.getString("address"),
                    result.getString("contact_details"),
                    result.getBoolean("employed")
                );

                customers.add(customer);
            }
        }

        return customers;
    }

    public ArrayList<Account> loadAccounts(
            ArrayList<Customer> customers)
            throws SQLException {

        ArrayList<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts";

        try (Connection connection =
                DatabaseConnection.getConnection();
                Statement statement =
                connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {

                String number =
                    result.getString("account_number");

                String type =
                    result.getString("account_type");

                double balance =
                    result.getDouble("balance");

                String customerId =
                    result.getString("customer_id");

                Customer owner = null;

                for (Customer customer : customers) {

                    if (customer.getCustomerId()
                            .equals(customerId)) {

                        owner = customer;
                        break;
                    }
                }

                if (owner == null) {
                    throw new SQLException(
                        "Account owner not found");
                }

                Account account;

                switch (type) {

                    case "Savings Account":

                        account = new SavingsAccount(
                            number, balance);
                        break;

                    case "Investment Account":

                        account = new InvestmentAccount(
                            number, balance, true);
                        break;

                    case "Cheque Account":

                        account = new ChequeAccount(
                            number, balance,
                            owner.isEmployed(),
                            result.getString("employer_name"),
                            result.getString("employer_address")
                        );
                        break;

                    default:
                        throw new SQLException(
                            "Unknown account type");
                }

                accounts.add(account);
                owner.addAccount(account);
            }
        }

        return accounts;
    }

    public ArrayList<Transaction> loadTransactions()
            throws SQLException {

        ArrayList<Transaction> transactions =
            new ArrayList<>();

        String sql = """
            SELECT * FROM transactions
            ORDER BY transaction_id
            """;

        try (Connection connection =
                DatabaseConnection.getConnection();
                Statement statement =
                connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {

                Transaction transaction = new Transaction(
                    result.getString("account_number"),
                    result.getString("transaction_type"),
                    result.getDouble("amount"),
                    LocalDateTime.parse(
                        result.getString("transaction_date"))
                );

                transactions.add(transaction);
            }
        }

        return transactions;
    }

}
