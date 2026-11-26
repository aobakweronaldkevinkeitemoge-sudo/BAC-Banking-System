
package view;

import controller.BankingController;
import controller.AuthenticationController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private final BankingController bankingController;

    private final AuthenticationController authentication;

    public LoginView(BankingController bankingController) {

        this.bankingController = bankingController;

        this.authentication =
            new AuthenticationController(bankingController);
    }

    public void show(Stage stage) {

        Label title = new Label("BAC BANKING SYSTEM"); 

        title.getStyleClass().add("auth-title");

        Label subtitle = new Label(
            "Welcome to your banking portal");

        Label loginTitle = new Label("Customer Login");

        loginTitle.getStyleClass().add("form-title");

        Label usernameLabel = new Label("Username");

        TextField usernameField = new TextField();

        usernameField.setPromptText("Enter username");

        Label passwordLabel = new Label("Password");

        PasswordField passwordField = new PasswordField();

        passwordField.setPromptText("Enter password");

       Button loginButton = new Button("Login");

loginButton.setMaxWidth(Double.MAX_VALUE);
loginButton.getStyleClass().add("primary-button");
        Button registerButton =
            new Button("Register New Customer");

        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.getStyleClass().add("secondary-button");
        Label message = new Label();

        message.setWrapText(true);

        loginButton.setDefaultButton(true);

        // Handle login
      loginButton.setOnAction(e -> {

    String username = usernameField.getText();
    String password = passwordField.getText();

    try {

        if (authentication.login(username, password)) {

            BankingView bankingView = new BankingView(
                bankingController,
                authentication.getLoggedInCustomer()
            );

            bankingView.show(stage);

        } else {

            message.setStyle("-fx-text-fill: red;");
            message.setText("Invalid username or password");
        }

    } catch (Exception ex) {

        message.setStyle("-fx-text-fill: red;");
        message.setText("Unable to log in. Please try again.");

    } finally {

        passwordField.clear();
    }
});
        // Registration will be connected next
        registerButton.setOnAction(e -> {

    passwordField.clear();

    RegistrationView registrationView =
        new RegistrationView(bankingController);

    registrationView.show(stage);
});

        VBox form = new VBox(10);

        form.setPadding(new Insets(25));

        form.setMaxWidth(350);

    form.getStyleClass().add("auth-form");

        form.getChildren().addAll(
            loginTitle,
            usernameLabel,
            usernameField,
            passwordLabel,
            passwordField,
            loginButton,
            registerButton,
            message
        );

        VBox root = new VBox(15);

        root.setAlignment(Pos.CENTER);

        root.setPadding(new Insets(30));

        root.setStyle(
            "-fx-background-color: #e7f0f6;"
        );

        root.getChildren().addAll(
            title,
            subtitle,
            form
        );
Scene scene = new Scene(root, 600, 650);

scene.getStylesheets().add(
    getClass().getResource("banking.css").toExternalForm()
);

stage.setTitle("BAC Banking System - Login");
stage.setScene(scene);
stage.show();

    }
}