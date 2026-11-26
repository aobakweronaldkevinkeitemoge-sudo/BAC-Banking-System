package view;

import controller.BankingController;
import model.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.format.DateTimeFormatter;

public class BankingView {

   private final BankingController controller;
private final Customer loggedInCustomer;

public BankingView(BankingController controller,
        Customer loggedInCustomer) {

    this.controller = controller;
    this.loggedInCustomer = loggedInCustomer;
}
    private TextArea output = new TextArea();

    private ComboBox<Customer> customerBox =
        new ComboBox<>();

    private ComboBox<String> accountBox =
        new ComboBox<>();

    public void show(Stage stage) {

        Label title = new Label(" BAC BANKING SYSTEM");

      title.getStyleClass().add("dashboard-title");

        Button openButton =
            new Button("Open Account");

        Button depositButton =
            new Button("Deposit");

        Button withdrawButton =
            new Button("Withdraw");

        Button balanceButton =
            new Button("View Balance");


        Button historyButton =
            new Button("Transaction History");

        customerBox.setPromptText("Select Customer");
        accountBox.setPromptText("Select Account");
        
        Button logoutButton = new Button("Logout");
logoutButton.getStyleClass().add("logout-button");
        customerBox.setConverter(
            new javafx.util.StringConverter<Customer>() {

                @Override
                public String toString(Customer customer) {
                    if (customer == null) {
                        return "";
                    }

                    return customer.getCustomerId()
                        + " - " + customer.getFullName();
                }

                @Override
                public Customer fromString(String text) {
                    return null;
                }
            }
        );

customerBox.setOnAction(e -> refreshAccounts());
customerBox.getItems().setAll(loggedInCustomer);
customerBox.setDisable(true);

if (!customerBox.getItems().isEmpty()) {
    customerBox.getSelectionModel().selectFirst();
    refreshAccounts();
}


        openButton.setOnAction(e -> openAccount());

        depositButton.setOnAction(e -> deposit());

        withdrawButton.setOnAction(e -> withdraw());

        balanceButton.setOnAction(e -> viewBalance());

        historyButton.setOnAction(e -> viewHistory());
       
        logoutButton.setOnAction(e -> {

    controller.logout();

    customerBox.getItems().clear();

    accountBox.getItems().clear();

    output.clear();

    new LoginView(controller).show(stage);
});
      
VBox menu = new VBox(12,
    openButton,
    depositButton,
    withdrawButton,
    balanceButton,
    historyButton,
    logoutButton
);

        menu.getStyleClass().add("sidebar");

        for (javafx.scene.Node node : menu.getChildren()) {
            if (node instanceof Button) {
                ((Button) node).setMaxWidth(Double.MAX_VALUE);
            }
        }
output.setEditable(false);
output.setPrefHeight(250);
output.setWrapText(true);

output.setText(
    "Welcome, " + loggedInCustomer.getFirstName() + "!\n\n" +
    "Welcome to BAC Banking System.\n\n" +
    "Select a bank account to view your balance,\n" +
    "deposit money, withdraw or view transactions."
);
        VBox content = new VBox(15,
            title,
            new Label("Customer"),
            customerBox,
            new Label("Bank Account"),
            accountBox,
            new Label("Account Information"),
            output
        );

        content.getStyleClass().add("content");

        BorderPane root = new BorderPane();

        root.setLeft(menu);
        root.setCenter(content);

        Scene scene = new Scene(root, 1000, 650);

scene.getStylesheets().add(
    getClass().getResource("banking.css").toExternalForm()
);

        stage.setTitle("Banking Management System");
        stage.setScene(scene);
        stage.show();
    }

    // Get input from the user
    private String getInput(String message) {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Banking System");
        dialog.setHeaderText(null);
        dialog.setContentText(message);

        return dialog.showAndWait().orElse(null);
    }



    // Open bank account
    private void openAccount() {

        try {

            Customer customer = customerBox.getValue();

            if (customer == null) {
                output.setText("Please select a customer.");
                return;
            }

            ChoiceDialog<String> dialog =
                new ChoiceDialog<>(
                    "Savings Account",
                    "Savings Account",
                    "Investment Account",
                    "Cheque Account"
                );

            dialog.setHeaderText("Select Account Type");

            String type =
                dialog.showAndWait().orElse(null);

            if (type == null) return;

            String input = getInput("Initial Deposit:");

            if (input == null) return;

            double amount = Double.parseDouble(input);

            String employerName = "";
            String employerAddress = "";

            if (type.equals("Cheque Account")) {

                if (!customer.isEmployed()) {
                    output.setText(
                        "Customer must be employed."
                    );
                    return;
                }

                employerName = getInput("Employer Name:");
                if (employerName == null) return;

                employerAddress =
                    getInput("Employer Address:");

                if (employerAddress == null) return;
            }

            Account account = controller.openAccount(
                customer, type, amount,
                employerName, employerAddress
            );

            refreshAccounts();

            accountBox.setValue(account.getAccountNumber());

            output.setText(
                "Account opened successfully!\n" +
                "Account Number: " +
                account.getAccountNumber() +
                "\nAccount Type: " +
                account.getAccountType() +
                "\nBalance: P" +
                String.format("%.2f", account.getBalance())
            );

        } catch (Exception e) {
            output.setText(e.getMessage());
        }
    }

    // Refresh customer accounts
    private void refreshAccounts() {

        accountBox.getItems().clear();
        accountBox.setValue(null);

        Customer customer = customerBox.getValue();

        if (customer != null) {

            for (Account account : customer.getAccounts()) {

                accountBox.getItems().add(
                    account.getAccountNumber()
                );
            }
        }
    }

    // Deposit money
    private void deposit() {

        try {

            String accountNumber = accountBox.getValue();

            if (accountNumber == null) {
                output.setText("Please select an account.");
                return;
            }

            String input = getInput("Deposit Amount:");

            if (input == null) return;

            double amount = Double.parseDouble(input);

            if (controller.deposit(loggedInCustomer, accountNumber, amount)) {

                output.setText("Deposit successful!");

            } else {
                output.setText("Invalid deposit amount.");
            }

        } catch (Exception e) {
            output.setText("Please enter a valid amount.");
        }
    }

    // Withdraw money
    private void withdraw() {

        try {

            String accountNumber = accountBox.getValue();

            if (accountNumber == null) {
                output.setText("Please select an account.");
                return;
            }

            String input = getInput("Withdrawal Amount:");

            if (input == null) return;

            double amount = Double.parseDouble(input);

            if (controller.withdraw(loggedInCustomer, accountNumber, amount)) {

                output.setText("Withdrawal successful!");

            } else {

                output.setText(
                    "Withdrawal failed. Check account " +
                    "type, amount or available balance."
                );
            }

        } catch (Exception e) {
            output.setText("Please enter a valid amount.");
        }
    }

    // Display account balance
    
private void viewBalance() {

    String accountNumber = accountBox.getValue();

    if (accountNumber == null) {
        output.setText("Please select an account.");
        return;
    }

    Account account = controller.findAccount(
        loggedInCustomer, accountNumber);

    if (account == null) {
        output.setText("Account not found.");
        return;
    }

    output.setText(
        "ACCOUNT DETAILS\n\n" +
        "Account Number: " +
        account.getAccountNumber() +
        "\nAccount Type: " +
        account.getAccountType() +
        "\nBalance: P" +
        String.format("%.2f", account.getBalance())
    );
}
    

    // Display transaction history
    private void viewHistory() {

        String accountNumber = accountBox.getValue();

        if (accountNumber == null) {
            output.setText("Please select an account.");
            return;
        }

        output.setText("TRANSACTION HISTORY\n\n");
for (Transaction transaction :
    controller.getTransactions(loggedInCustomer, accountNumber)) {
            output.appendText(
                transaction.getTransactionType() +
                " | P" +
                String.format("%.2f", transaction.getAmount()) +
               " | " + transaction.getDate().format(
    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
) + "\n"
            );
        }
    }
}