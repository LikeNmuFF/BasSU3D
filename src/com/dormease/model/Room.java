package com.dormease.model;

/**
 * Represents a boarding house room and its bed capacity.
 */
public class Room {
    public static final String TYPE_SINGLE = "Single";
    public static final String TYPE_DOUBLE = "Double";
    public static final String TYPE_BED_SPACER = "Bed-Spacer";

    public static final String STATUS_AVAILABLE = "Available";
    public static final String STATUS_PARTIAL = "Partially Occupied";
    public static final String STATUS_FULL = "Full";
    public static final String STATUS_MAINTENANCE = "Under Maintenance";

    private String id;
    private String roomNumber;
    private int floor;
    private String type;
    private int capacity;
    private double monthlyRate;
    private String status;
    private boolean active;

    public Room(String id, String roomNumber, int floor, String type, int capacity,
                double monthlyRate, String status, boolean active) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.type = type;
        this.capacity = capacity;
        this.monthlyRate = monthlyRate;
        this.status = status;
        this.active = active;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getMonthlyRate() { return monthlyRate; }
    public void setMonthlyRate(double monthlyRate) { this.monthlyRate = monthlyRate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ")";
    }
}
