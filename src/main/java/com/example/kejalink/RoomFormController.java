package com.example.kejalink;


import com.example.kejalink.utils.AppSession;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class RoomFormController implements Initializable {

    @FXML private ComboBox<String> cmbProperty;
    @FXML private TextField txtRoomNumber;
    @FXML private ComboBox<String> cmbRoomType;
    @FXML private TextField txtMaxCapacity;
    @FXML private ComboBox<String> cmbPaymentMethod;
    @FXML private TextField price;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        if (cmbProperty == null || cmbRoomType == null || cmbPaymentMethod == null) {
            System.out.println("❌ Critical Error: One or more ComboBox elements failed to bind from FXML!");
            return;
        }

        if (AppSession.currentLandlordId == -1) {
            System.out.println("⚠️ Warning: No active landlord session detected.");
            return;
        }

        loadLandlordProperties();
        loadRoomTypes();
        loadPaymentMethods();
    }

    private void loadLandlordProperties() {
        cmbProperty.getItems().clear();
        String sql = "SELECT property_name FROM properties WHERE landlord_id = ?;";
        try (Connection conn = Connect.connection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, AppSession.currentLandlordId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    cmbProperty.getItems().add(rs.getString("property_name"));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading landlord properties: " + e.getMessage());
        }
    }

    private void loadRoomTypes() {
        cmbRoomType.getItems().clear();
        String sql = "SELECT type FROM room_type;";
        try (Connection conn = Connect.connection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                cmbRoomType.getItems().add(rs.getString("type"));
            }
        } catch (Exception e) {
            System.out.println("Error loading room types: " + e.getMessage());
        }
    }

    private void loadPaymentMethods() {
        cmbPaymentMethod.getItems().clear();
        String sql = "SELECT payment_method FROM payment_type;";
        try (Connection conn = Connect.connection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                cmbPaymentMethod.getItems().add(rs.getString("payment_method"));
            }
        } catch (Exception e) {
            System.out.println("Error loading payment methods: " + e.getMessage());
        }
    }

    @FXML
    public void handleUploadRoom() {
        String selectedProperty = cmbProperty.getValue();
        String roomNumber = txtRoomNumber.getText().trim();
        String selectedType = cmbRoomType.getValue();
        String maxCapStr = txtMaxCapacity.getText().trim();
        String selectedPayment = cmbPaymentMethod.getValue();
        String priceStr = price.getText().trim();

        if (selectedProperty == null || roomNumber.isEmpty() || selectedType == null ||
                maxCapStr.isEmpty() || selectedPayment == null || priceStr.isEmpty()) {
            showAlert(AlertType.ERROR, "Validation Error", "All input fields must be filled out.");
            return;
        }

        try {
            int maxCapacity = Integer.parseInt(maxCapStr);
            double roomPrice = Double.parseDouble(priceStr);

            try (Connection conn = Connect.connection()) {

                String pSql = "SELECT property_id FROM properties WHERE property_name = ? AND landlord_id = ?;";
                int propertyId = -1;
                try (PreparedStatement pstmt = conn.prepareStatement(pSql)) {
                    pstmt.setString(1, selectedProperty);
                    pstmt.setInt(2, AppSession.currentLandlordId);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) propertyId = rs.getInt("property_id");
                    }
                }

                String tSql = "SELECT type_id FROM room_type WHERE type = ?;";
                int roomTypeId = -1;
                try (PreparedStatement pstmt = conn.prepareStatement(tSql)) {
                    pstmt.setString(1, selectedType);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) roomTypeId = rs.getInt("type_id");
                    }
                }

                String paySql = "SELECT payment_type_id FROM payment_type WHERE payment_method = ?;";
                int paymentTypeId = -1;
                try (PreparedStatement pstmt = conn.prepareStatement(paySql)) {
                    pstmt.setString(1, selectedPayment);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) paymentTypeId = rs.getInt("payment_type_id");
                    }
                }

                String insertSql = "INSERT INTO rooms (property_id, room_number, room_type_id, max_capacity, current_occupancy, payment_type_id, price) VALUES (?, ?, ?, ?, ?, ?, ?);";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, propertyId);
                    insertStmt.setString(2, roomNumber);
                    insertStmt.setInt(3, roomTypeId);
                    insertStmt.setInt(4, maxCapacity);
                    insertStmt.setInt(5, 0); // Defaulting current occupancy to empty/zero
                    insertStmt.setInt(6, paymentTypeId);
                    insertStmt.setDouble(7, roomPrice); // Sets individual pricing index data entry inside target table field boundary row securely

                    insertStmt.executeUpdate();
                }

                showAlert(AlertType.INFORMATION, "Room Saved", "Room " + roomNumber + " has been successfully added to your property portfolio!");
                clearFields();

            }
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Input Error", "Please enter valid numeric values for room capacity and pricing fields.");
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Database Error", "Failed to compile room entry data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleGoBack() {
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/register-property.fxml");
    }

    @FXML
    public void handleGoToAdmin() {
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/admin.fxml");
    }

    private void clearFields() {
        txtRoomNumber.clear();
        txtMaxCapacity.clear();
        price.clear();
        cmbRoomType.getSelectionModel().clearSelection();
        cmbPaymentMethod.getSelectionModel().clearSelection();
    }

    private void showAlert(AlertType type, String title, String context) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(context);
        alert.showAndWait();
    }
}