package com.example.kejalink;

import com.example.kejalink.utils.AppSession;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class RegisterPropertyController implements Initializable {
    @FXML private Label lblLandlordName;
    @FXML private Label lblInitials;
    @FXML private TextField txtPropertyName;
    @FXML private ComboBox<String> cmbZone;

    @FXML private CheckBox chkBorehole;
    @FXML private CheckBox chkCouncil;

    @FXML private RadioButton radBasic;
    @FXML private RadioButton radCctv;
    @FXML private RadioButton radGuard;
    private ToggleGroup securityGroup;
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        if (AppSession.currentLandlordName != null && !AppSession.currentLandlordName.isEmpty()) {
            lblLandlordName.setText(AppSession.currentLandlordName);
            String firstLetter = AppSession.currentLandlordName.substring(0, 1).toUpperCase();
            lblInitials.setText(firstLetter);

        } else {
            lblLandlordName.setText("Guest Landlord");
            lblInitials.setText("G");
        }
        cmbZone.getItems().addAll("Kakamega Central", "Lurambi", "Milimani", "Amalemba", "Kefinco");
        securityGroup = new ToggleGroup();
        radBasic.setToggleGroup(securityGroup);
        radCctv.setToggleGroup(securityGroup);
        radGuard.setToggleGroup(securityGroup);
        radBasic.setSelected(true);
    }

    @FXML
    public void handleSaveProperty() {
        String propertyName = txtPropertyName.getText().trim();
        String selectedZoneName = cmbZone.getValue();

        if (propertyName.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Property / Apartment Name cannot be empty.");
            return;
        }
        if (selectedZoneName == null || selectedZoneName.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Please select a Local Area Zone.");
            return;
        }
        if (AppSession.currentLandlordId == -1) {
            showAlert(Alert.AlertType.ERROR, "Session Expired", "No active landlord session detected. Please log in again.");
            ViewSwitcher.switchTo("/com/example/kejalink/landlord/login.fxml");
            return;
        }

        List<String> waterSources = new ArrayList<>();
        if (chkBorehole.isSelected()) waterSources.add("Borehole");
        if (chkCouncil.isSelected()) waterSources.add("Municipal Council");
        String waterAvailabilityString = waterSources.isEmpty() ? "None Stated" : String.join(", ", waterSources);

        String securityType = "Basic";
        if (securityGroup.getSelectedToggle() != null) {
            RadioButton selectedRadio = (RadioButton) securityGroup.getSelectedToggle();
            securityType = selectedRadio.getText();
        }

        Connection conn = null;
        PreparedStatement zoneStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet rs = null;

        try {
            conn = Connect.connection();

            // 4. Look up the zone_id matching the selected zone_name
            String zoneSql = "SELECT zone_id FROM Zones WHERE zone_name = ?;";
            zoneStmt = conn.prepareStatement(zoneSql);
            zoneStmt.setString(1, selectedZoneName);
            rs = zoneStmt.executeQuery();

            int zoneId = -1;
            if (rs.next()) {
                zoneId = rs.getInt("zone_id");
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "The selected zone could not be found in the system.");
                return;
            }

            // 5. Insert the new record matching your exact schema columns
            String insertSql = "INSERT INTO properties (landlord_id, property_name, zone_id, water_availability, security_type) VALUES (?, ?, ?, ?, ?);";
            insertStmt = conn.prepareStatement(insertSql);

            insertStmt.setInt(1, AppSession.currentLandlordId);
            insertStmt.setString(2, propertyName);
            insertStmt.setInt(3, zoneId); // Inserts the integer foreign key ID
            insertStmt.setString(4, waterAvailabilityString);
            insertStmt.setString(5, securityType);

            insertStmt.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Property '" + propertyName + "' has been successfully registered!");


            ViewSwitcher.switchTo("/com/example/kejalink/landlord/room-form.fxml");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to save property records: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Safe explicit cleanup of database resource objects
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (zoneStmt != null) zoneStmt.close(); } catch (Exception e) {}
            try { if (insertStmt != null) insertStmt.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
    @FXML
    public void handleCancel() {
        txtPropertyName.clear();
    }
    @FXML public void goToRooms(){
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/room-form.fxml");
    }
    @FXML
    public void handleLogout() {
        AppSession.currentLandlordId = -1;
        AppSession.currentLandlordName = "";
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/login.fxml");
    }
    private void showAlert(Alert.AlertType type, String title, String context) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(context);
        alert.showAndWait();
    }

}
