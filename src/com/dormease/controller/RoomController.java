package com.dormease.controller;

import com.dormease.model.Room;
import com.dormease.service.RoomService;

import java.util.List;

/**
 * Mediates room allocation actions and numeric input parsing for Swing views.
 */
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    public List<Room> getRooms(String query, String statusFilter) {
        return roomService.searchRooms(query, statusFilter);
    }

    public List<Room> getActiveRooms() {
        return roomService.getAllRooms(false);
    }

    public Room getRoomById(String roomId) {
        return roomService.getRoomById(roomId);
    }

    public int getOccupiedCount(String roomId) {
        return roomService.getOccupiedCount(roomId);
    }

    public int getAvailableSlots(Room room) {
        return roomService.getAvailableSlots(room);
    }

    public Room addRoom(String roomNumber, String floorText, String type,
                        String capacityText, String rateText) {
        int floor = parseInt(floorText, "Floor");
        int capacity = parseInt(capacityText, "Capacity");
        double rate = parseDouble(rateText, "Monthly rate");
        return roomService.addRoom(roomNumber, floor, type, capacity, rate);
    }

    public Room updateRoom(String roomId, String roomNumber, String floorText, String type,
                           String capacityText, String rateText, boolean underMaintenance) {
        int floor = parseInt(floorText, "Floor");
        int capacity = parseInt(capacityText, "Capacity");
        double rate = parseDouble(rateText, "Monthly rate");
        return roomService.updateRoom(roomId, roomNumber, floor, type, capacity, rate, underMaintenance);
    }

    public void deactivateRoom(String roomId) {
        roomService.deactivateRoom(roomId);
    }

    private int parseInt(String raw, String field) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }

    private double parseDouble(String raw, String field) {
        try {
            return Double.parseDouble(raw.trim().replace(",", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }
}
