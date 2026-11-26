
package controller;

import database.AuthenticationDAO;
import model.Customer;
import java.sql.SQLException;

public class AuthenticationController {

    private final AuthenticationDAO authenticationDAO;
    private final BankingController bankingController;

    public AuthenticationController(
            BankingController bankingController) {

        this.bankingController = bankingController;
        this.authenticationDAO = new AuthenticationDAO();
    }

    // Login
    public boolean login(String username, String password)
            throws SQLException {

        bankingController.logout();

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {

            return false;
        }

        String customerId =
            authenticationDAO.login(username, password);

        if (customerId == null) {
            return false;
        }

        Customer customer =
            bankingController.findCustomer(customerId);

        if (customer == null) {
            return false;
        }

        bankingController.startSession(customer);

        return true;
    }

    // Return logged-in customer
    public Customer getLoggedInCustomer() {

        return bankingController.getLoggedInCustomer();
    }

    // Check login status
    public boolean isLoggedIn() {

        return bankingController.isLoggedIn();
    }

    // Logout
    public void logout() {

        bankingController.logout();
    }
}
