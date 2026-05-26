package com.example.kejalink;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.example.kejalink.utils.AppSession;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginLandlordController {

    @FXML private TextField user;
    @FXML private PasswordField pass;

    @FXML
    public void handleLogin() {
        String username = user.getText().trim();
        String password = pass.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(AlertType.ERROR, "Login Blank", "Please provide both your username (Phone Number) and password.");
            return;
        }

        String sql = "SELECT landlord_id, full_name FROM landlords WHERE phone_number = ? AND password = ?;";

        try (Connection conn = Connect.connection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    AppSession.currentLandlordId = rs.getInt("landlord_id");
                    AppSession.currentLandlordName = rs.getString("full_name");

                    showAlert(AlertType.INFORMATION, "Login Success", "Welcome back, " + AppSession.currentLandlordName + "!");

                    user.clear();
                    pass.clear();
                    ViewSwitcher.switchTo("/com/example/kejalink/landlord/register-property.fxml");

                } else {
                    showAlert(AlertType.ERROR, "Authentication Denied", "Invalid username or password. Please try again.");
                }
            }

        } catch (Exception e) {
            showAlert(AlertType.ERROR, "System Error", "Database processing issue: " + e.getMessage());
        }
    }

    @FXML
    public void navigateToRegister() {
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/register.fxml");
    }

    private void showAlert(AlertType type, String title, String context) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(context);
        alert.showAndWait();
    }
}