package com.example.calculations.window;

import com.example.calculations.Database;
import com.example.calculations.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class Login {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (Database.authenticateUser(username, password)) {
            MainApp.showOhmScene();
        } else {
            errorLabel.setText("Неверный логин или пароль");
        }
    }


    @FXML
    private void openRegister(ActionEvent event) {
        MainApp.showRegisterScene();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #ff4d4d;");
        errorLabel.setVisible(true);
    }
}