package com.example.kejalink;

public class RoomModel {
    private final String propertyName;
    private final String roomNumber;
    private final String roomType;
    private final double price;
    private final String status;

    public RoomModel(String propertyName, String roomNumber, String roomType, double price, String status) {
        this.propertyName = propertyName;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.status = status;
    }

    public String getPropertyName() { return propertyName; }
    public String getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public double getPrice() { return price; }
    public String getStatus() { return status; }
}