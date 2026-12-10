package com.hostel.controller;

import com.hostel.MainApp;
import com.hostel.util.ApiClient;
import com.hostel.util.TaskRunner;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Map;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;

    @FXML
    private void handleRegister() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (name.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            errorLabel.setText("All fields are required.");
            return;
        }

        if (!email.endsWith("@bmsce.ac.in")) {
            errorLabel.setText("Email must end with @bmsce.ac.in.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Password and Confirm Password do not match.");
            return;
        }

        errorLabel.setText("");
        registerButton.setDisable(true);
        registerButton.setText("Registering...");

        TaskRunner.run(
            () -> ApiClient.post("/auth/register", Map.of(
                    "name", name,
                    "username", username,
                    "email", email,
                    "password", password,
                    "confirmPassword", confirmPassword
            ), Map.class),
            res -> {
                TaskRunner.showInfo("Registration Successful", "Account created! Please log in with your credentials.");
                handleGoToLogin();
            },
            ex -> {
                errorLabel.setText(ex.getMessage());
                registerButton.setDisable(false);
                registerButton.setText("Register");
            }
        );
    }

    @FXML
    private void handleGoToLogin() {
        try {
            MainApp.setScene("/com/hostel/fxml/login.fxml", 480, 520);
        } catch (Exception ex) {
            errorLabel.setText("Failed to open login page: " + ex.getMessage());
        }
    }
}
