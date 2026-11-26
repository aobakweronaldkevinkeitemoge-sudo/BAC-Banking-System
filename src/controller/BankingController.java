
package controller;

import model.*;
import database.BankingDAO;
import database.DatabaseSetup;
import java.sql.SQLException;
import java.util.ArrayList;
import database.RegistrationDAO;
import database.InterestDAO;

public class BankingController {

    private BankingDAO dao = new BankingDAO();
    private RegistrationDAO registrationDAO = new RegistrationDAO();
    private final InterestDAO interestDAO = new InterestDAO();
    private ArrayList<Customer> customers;
    private ArrayList<Account> accounts;
    private ArrayList<Transaction> transactions;
    private Customer loggedInCustomer;

    private int customerCounter = 1;
    private int accountCounter = 1001;

    // Load saved information when the system starts
    public BankingController() {

        try {

            DatabaseSetup.createTables();
boolean interestProcessed =
    interestDAO.processMonthlyInterest();

if (interestProcessed) {

    System.out.println(
        "Monthly interest processed successfully.");

} else {

    System.out.println(
        "Monthly interest already processed.");
}
            customers = dao.loadCustomers();
            accounts = dao.loadAccounts(customers);
            transactions = dao.loadTransactions();

            for (Customer customer : customers) {

                int id = Integer.parseInt(
                    customer.getCustomerId().substring(1));

                customerCounter = Math.max(
                    customerCounter, id + 1);
            }

            for (Account account : accounts) {

                int number = Integer.parseInt(
                    account.getAccountNumber().substring(3));

                accountCounter = Math.max(
                    accountCounter, number + 1);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Unable to load database: " + e.getMessage(), e);
        }
    }


    // Find customer
    Customer findCustomer(String customerId) {

        for (Customer customer : customers) {

            if (customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }

        return null;
    }

    // Open account
    public Account openAccount(Customer customer,
            String accountType, double initialDeposit,
            String employerName, String employerAddress) {

       if (loggedInCustomer == null
        || customer != loggedInCustomer) {

    throw new SecurityException(
        "Access denied. Please log in.");
}
        String accountNumber = "ACC" + accountCounter;

        Account account;

        switch (accountType) {

            case "Savings Account":

                account = new SavingsAccount(
                    accountNumber, initialDeposit);
                break;

            case "Investment Account":

                account = new InvestmentAccount(
                    accountNumber, initialDeposit);
                break;

            case "Cheque Account":

                account = new ChequeAccount(
                    accountNumber, initialDeposit,
                    customer.isEmployed(),
                    employerName, employerAddress);
                break;

            default:

                throw new IllegalArgumentException(
                    "Invalid account type");
        }

        try {

            dao.saveAccount(customer, account);

            accounts.add(account);
            customer.addAccount(account);
            accountCounter++;

            if (initialDeposit > 0) {

                transactions.add(new Transaction(
                    accountNumber, "Deposit", initialDeposit));
            }

            return account;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Account could not be saved: " + e.getMessage(), e);
        }
    }

    // Find account
private Account findAccount(String accountNumber) {

        for (Account account : accounts) {

            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }

        return null;
    }

    // Deposit money
  private boolean deposit(String accountNumber, double amount) {

        Account account = findAccount(accountNumber);

        if (account == null || !Double.isFinite(amount)
                || amount <= 0
                || !Double.isFinite(account.getBalance() + amount)) {
            return false;
        }

        double oldBalance = account.getBalance();

        if (!account.deposit(amount)) {
            return false;
        }

        Transaction transaction = new Transaction(
            accountNumber, "Deposit", amount);

        try {

            dao.updateBalanceAndTransaction(
                account, transaction);

            transactions.add(transaction);

            return true;

        } catch (SQLException e) {

            account.restoreBalance(oldBalance);

            throw new IllegalStateException(
                "Database error during deposit: " + e.getMessage(), e);
        }
    }

    // Withdraw money
    private boolean withdraw(String accountNumber, double amount) {

        Account account = findAccount(accountNumber);

        if (account == null || !Double.isFinite(amount)
                || amount <= 0) {
            return false;
        }

        double oldBalance = account.getBalance();

        if (!account.withdraw(amount)) {
            return false;
        }

        Transaction transaction = new Transaction(
            accountNumber, "Withdrawal", amount);

        try {

            dao.updateBalanceAndTransaction(
                account, transaction);

            transactions.add(transaction);

            return true;

        } catch (SQLException e) {

            account.restoreBalance(oldBalance);

            throw new IllegalStateException(
                "Database error during withdrawal: " + e.getMessage(), e);
        }
    }

    

    // Return transaction history
    public ArrayList<Transaction> getTransactions(
        Customer customer, String accountNumber) {

    if (!ownsAccount(customer, accountNumber)) {

        throw new SecurityException(
            "Access denied to this account");
    }

    ArrayList<Transaction> history = new ArrayList<>();

    for (Transaction transaction : transactions) {

        if (transaction.getAccountNumber()
                .equals(accountNumber)) {

            history.add(transaction);
        }
    }

    return history;
}
    public Customer registerSecureCustomer(
            String firstName, String surname,
            String address, String contactDetails,
            boolean employed, String username,
            String password) {

        if (firstName.isBlank() || surname.isBlank()
                || address.isBlank()
                || contactDetails.isBlank()) {

            throw new IllegalArgumentException(
                "Please complete all customer details");
        }

        String customerId = "C" + customerCounter;

        Customer customer = new Customer(
            customerId,
            firstName,
            surname,
            address,
            contactDetails,
            employed
        );

        try {

            registrationDAO.register(
                customer, username, password);

            customers.add(customer);

            customerCounter++;

            return customer;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Registration failed. Username may already exist.",
                e);
        }
    }
public boolean ownsAccount(Customer customer,
        String accountNumber) {

    if (loggedInCustomer == null
            || customer != loggedInCustomer
            || accountNumber == null) {

        return false;
    }

    for (Account account : loggedInCustomer.getAccounts()) {

        if (account.getAccountNumber()
                .equals(accountNumber)) {

            return true;
        }
    }

    return false;
}
public boolean deposit(Customer customer,
        String accountNumber, double amount) {

    if (!ownsAccount(customer, accountNumber)) {

        throw new SecurityException(
            "Access denied to this account");
    }

    return deposit(accountNumber, amount);
}

public boolean withdraw(Customer customer,
        String accountNumber, double amount) {

    if (!ownsAccount(customer, accountNumber)) {

        throw new SecurityException(
            "Access denied to this account");
    }

    return withdraw(accountNumber, amount);
}

public Account findAccount(Customer customer,
        String accountNumber) {

    if (!ownsAccount(customer, accountNumber)) {

        throw new SecurityException(
            "Access denied to this account");
    }

    return findAccount(accountNumber);
}
void startSession(Customer customer) {

    if (customer == null || !customers.contains(customer)) {

        throw new SecurityException("Invalid customer");
    }

    loggedInCustomer = customer;
}

public Customer getLoggedInCustomer() {

    return loggedInCustomer;
}

public boolean isLoggedIn() {

    return loggedInCustomer != null;
}

public void logout() {

    loggedInCustomer = null;
}
}
