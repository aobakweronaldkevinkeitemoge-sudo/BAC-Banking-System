
package application;

import javafx.application.Application;
import javafx.stage.Stage;

import controller.BankingController;
import view.LoginView;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        BankingController controller =
            new BankingController();

        LoginView loginView =
            new LoginView(controller);

        loginView.show(stage);
    }

    public static void main(String[] args) {

        launch(args);
    }
}
