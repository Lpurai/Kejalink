package com.example.kejalink;


import javafx.fxml.FXML;
import javafx.scene.control.*;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RegisterLandlordController {
    @FXML
    private TextField lname;
    @FXML private TextField lphone;
    @FXML private TextField lemail;
    @FXML private PasswordField lpassword;
    @FXML private Button registerLandlord;
    @FXML private Hyperlink navSignin;
    @FXML
    public void handleRegister() {
        String fullName = lname.getText().trim();
        String phone = lphone.getText().trim();
        String email = lemail.getText().trim();
        String password = lpassword.getText().trim();
        if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Registration Error", "All input fields are mandatory. Please fill out the form entirely to proceed.");
            return;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(emailRegex)) {
            showAlert(Alert.AlertType.ERROR, "Registration Error", "Invalid Email Address format. Please provide a standard address (e.g., user@example.com).");
            return;
        }
        if (phone.length() != 10 || !phone.matches("\\d+")) {
            showAlert(Alert.AlertType.ERROR, "Registration Error", "Invalid Username/Phone number. Must consist of exactly 10 numeric digits.");
            return;
        }

        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

        if (!password.matches(passwordPattern)) {
            showAlert(Alert.AlertType.ERROR, "Weak Password", "Password must be at least 8 characters long, contain an uppercase letter, a lowercase letter, a number, and a special character.");
            return;
        }
        String lookupSql = "SELECT phone_number FROM landlords WHERE phone_number = ?;";
        String insertSql = "INSERT INTO landlords(full_name, phone_number, email, password) VALUES(?,?,?,?);";
        try (Connection conn = Connect.connection();
             PreparedStatement lookupStmt = conn.prepareStatement(lookupSql)) {

            lookupStmt.setString(1, phone);
            try (ResultSet rs = lookupStmt.executeQuery()) {
                if (rs.next()) {
                    showAlert(Alert.AlertType.WARNING, "Registration Hold", "An account with this phone number username already exists in our system.");
                    return;
                }
            }
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, fullName);
                insertStmt.setString(2, phone);
                insertStmt.setString(3, email);
                insertStmt.setString(4, password);

                insertStmt.executeUpdate();

                showAlert(Alert.AlertType.INFORMATION, "Registration Success", "Account created successfully! Redirecting to login screen.");

                lname.clear();
                lphone.clear();
                lemail.clear();
                lpassword.clear();

            }

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Transaction Error", "Failed to save record: " + e.getMessage());
        }
    }
    @FXML
    public void navigateToLogin() {;

        ViewSwitcher.switchTo("/com/example/kejalink/landlord/login.fxml");}
    private void showAlert(Alert.AlertType type, String title, String contents) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(contents);
        alert.showAndWait();
    }
}
