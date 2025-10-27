package com.example.calculations.window;

import com.example.calculations.Database;
import com.example.calculations.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class Register {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private Label messageLabel;

    @FXML
    private void initialize() {
        messageLabel.setVisible(false);
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String email = emailField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showMessage("Все поля обязательны!", "#ff4d4d");
            return;
        }

        if (Database.registerUser(username, password, email)) {
            showMessage("Регистрация успешна! Теперь войдите.", "#4CAF50");
        } else {
            showMessage("Ошибка: имя пользователя или email уже заняты.", "#ff4d4d");
        }
    }

    private void showMessage(String msg, String color) {
        messageLabel.setText(msg);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
        messageLabel.setVisible(true);
    }

    @FXML
    private void backToLogin() {
        MainApp.showLoginScene();
    }
}
