package com.hostel.controller;

import com.hostel.MainApp;
import com.hostel.model.LoginResponse;
import com.hostel.util.ApiClient;
import com.hostel.util.SessionManager;
import com.hostel.util.TaskRunner;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Map;

public class LoginController {

    @FXML private TextField identifierField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    @FXML
    private void handleLogin() {
        String identifier = identifierField.getText().trim();
        String password = passwordField.getText();

        if (identifier.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both Email/ID and password.");
            return;
        }

        errorLabel.setText("");
        loginButton.setDisable(true);
        loginButton.setText("Signing in...");

        TaskRunner.run(
            () -> ApiClient.post("/auth/login", Map.of("identifier", identifier, "password", password), LoginResponse.class),
            response -> {
                SessionManager.setSession(response.getToken(), response.getUser());
                String role = response.getUser().getRole();
                try {
                    if ("STUDENT".equals(role)) {
                        MainApp.setScene("/com/hostel/fxml/student_dashboard.fxml", 1050, 700);
                    } else {
                        MainApp.setScene("/com/hostel/fxml/warden_dashboard.fxml", 1100, 720);
                    }
                } catch (Exception ex) {
                    errorLabel.setText("Failed to load dashboard: " + ex.getMessage());
                    loginButton.setDisable(false);
                    loginButton.setText("Sign In");
                }
            },
            ex -> {
                errorLabel.setText(ex.getMessage());
                loginButton.setDisable(false);
                loginButton.setText("Sign In");
            }
        );
    }

    @FXML
    private void handleGoToRegister() {
        try {
            MainApp.setScene("/com/hostel/fxml/register.fxml", 480, 620);
        } catch (Exception ex) {
            errorLabel.setText("Failed to open register page: " + ex.getMessage());
        }
    }
}
