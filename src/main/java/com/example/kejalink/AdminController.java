package com.example.kejalink;

import com.example.kejalink.utils.AppSession;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class AdminController implements Initializable {

    @FXML private Label lblTotalProperties;
    @FXML private Label lblTotalRooms;
    @FXML private Label lblTotalValue;

    @FXML private TableView<RoomModel> tblRooms;
    @FXML private TableColumn<RoomModel, String> colProperty;
    @FXML private TableColumn<RoomModel, String> colRoomNo;
    @FXML private TableColumn<RoomModel, String> colType;
    @FXML private TableColumn<RoomModel, Double> colPrice;
    @FXML private TableColumn<RoomModel, String> colStatus;

    private final ObservableList<RoomModel> roomList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        colProperty.setCellValueFactory(new PropertyValueFactory<>("propertyName"));
        colRoomNo.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        refreshDashboard();
    }

    @FXML
    public void refreshDashboard() {
        if (AppSession.currentLandlordId == -1) {
            System.out.println("⚠️ Warning: No active landlord session found for Admin Dashboard.");
            return;
        }

        loadSummaryCards();
        loadTableInventory();
    }

    private void loadSummaryCards() {

        String propSql = "SELECT COUNT(*) FROM properties WHERE landlord_id = ?;";
        String roomSql = "SELECT COUNT(*) FROM rooms r JOIN properties p ON r.property_id = p.property_id WHERE p.landlord_id = ?;";
        String valueSql = "SELECT SUM(r.price) FROM rooms r JOIN properties p ON r.property_id = p.property_id WHERE p.landlord_id = ?;";

        try (Connection conn = Connect.connection()) {

            try (PreparedStatement ps = conn.prepareStatement(propSql)) {
                ps.setInt(1, AppSession.currentLandlordId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) lblTotalProperties.setText(String.valueOf(rs.getInt(1)));
                }
            }


            try (PreparedStatement ps = conn.prepareStatement(roomSql)) {
                ps.setInt(1, AppSession.currentLandlordId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) lblTotalRooms.setText(String.valueOf(rs.getInt(1)));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(valueSql)) {
                ps.setInt(1, AppSession.currentLandlordId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        double totalVal = rs.getDouble(1);
                        lblTotalValue.setText(String.format("%,.2Main f", totalVal));
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error compiling statistics dashboard counters: " + e.getMessage());
        }
    }

    private void loadTableInventory() {
        roomList.clear();
        String sql = "SELECT p.property_name, r.room_number, t.type, r.price, r.current_occupancy, r.max_capacity " +
                "FROM rooms r " +
                "JOIN properties p ON r.property_id = p.property_id " +
                "JOIN room_type t ON r.room_type_id = t.type_id " +
                "WHERE p.landlord_id = ? " +
                "ORDER BY p.property_name ASC, r.room_number ASC;";

        try (Connection conn = Connect.connection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, AppSession.currentLandlordId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String propName = rs.getString("property_name");
                    String rNum = rs.getString("room_number");
                    String rType = rs.getString("type");
                    double rPrice = rs.getDouble("price");

                    int currentOccupancy = rs.getInt("current_occupancy");
                    int maxCapacity = rs.getInt("max_capacity");

                    String statusText = (currentOccupancy >= maxCapacity) ? "Full" : "Vacant";

                    roomList.add(new RoomModel(propName, rNum, rType, rPrice, statusText));
                }
            }

            tblRooms.setItems(roomList);

        } catch (Exception e) {
            System.out.println("Error binding room status grid summary details: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleRegisterNewRoom() {
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/room-form.fxml");
    }

    @FXML
    public void handleLogOut() {
        AppSession.currentLandlordId = -1; // Wipe active session data references safely
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/login.fxml");
    }
}