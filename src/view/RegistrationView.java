
package view;

import controller.BankingController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegistrationView {

    private final BankingController controller;

    public RegistrationView(BankingController controller) {

        this.controller = controller;
    }

    public void show(Stage stage) {

        Label title = new Label("Customer Registration");

        title.getStyleClass().add("auth-title");

        TextField firstName = new TextField();
        firstName.setPromptText("First name");

        TextField surname = new TextField();
        surname.setPromptText("Surname");

        TextField address = new TextField();
        address.setPromptText("Address");

        TextField contact = new TextField();
        contact.setPromptText("Contact details");

        CheckBox employed =
            new CheckBox("Currently employed");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm password");

        Button registerButton = new Button("Register");

        registerButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.getStyleClass().add("primary-button");

        Button backButton = new Button("Back to Login");

        backButton.getStyleClass().add("secondary-button");
        Label message = new Label();
        message.setWrapText(true);

        // Register a new customer
        registerButton.setOnAction(e -> {

            message.setStyle("-fx-text-fill: red;");

            if (!password.getText().equals(
                    confirmPassword.getText())) {

                message.setText("Passwords do not match");

                return;
            }

            try {

                controller.registerSecureCustomer(
                    firstName.getText(),
                    surname.getText(),
                    address.getText(),
                    contact.getText(),
                    employed.isSelected(),
                    username.getText(),
                    password.getText()
                );

                password.clear();
                confirmPassword.clear();

                Alert alert = new Alert(
                    Alert.AlertType.INFORMATION);

                alert.setTitle("Registration Successful");

                alert.setHeaderText(
                    "Customer registered successfully");

                alert.setContentText(
                    "You can now log in using your credentials.");

                alert.showAndWait();

                new LoginView(controller).show(stage);

            } catch (Exception ex) {

                message.setText(ex.getMessage());
            }
        });

        // Return to login
        backButton.setOnAction(e -> {

            password.clear();
            confirmPassword.clear();

            new LoginView(controller).show(stage);
        });

        VBox form = new VBox(8);

        form.setPadding(new Insets(25));

       form.setMaxWidth(450);

       form.getStyleClass().add("auth-form");

        form.getChildren().addAll(
            title,
            new Label("First Name"),
            firstName,
            new Label("Surname"),
            surname,
            new Label("Address"),
            address,
            new Label("Contact Details"),
            contact,
            employed,
            new Separator(),
            new Label("Username"),
            username,
            new Label("Password"),
            password,
            new Label("Confirm Password"),
            confirmPassword,
            registerButton,
            backButton,
            message
        );

        VBox root = new VBox(15);

        root.setAlignment(Pos.CENTER);

        root.setPadding(new Insets(20));

        root.setStyle(
            "-fx-background-color: #e7f0f6;"
        );

        root.getChildren().add(form);

        ScrollPane scrollPane = new ScrollPane(root);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
       Scene scene = new Scene(scrollPane, 600, 750);

scene.getStylesheets().add(
    getClass().getResource("banking.css").toExternalForm()
);

stage.setTitle("BAC Banking System - Registration");

stage.setScene(scene);

stage.show();
    }
}
