package com.dormease.service;

import com.dormease.model.Room;
import com.dormease.model.Tenant;
import com.dormease.repository.RoomRepository;
import com.dormease.repository.TenantRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages room inventory, bed capacity checks, and automatic status updates.
 */
public class RoomService {
    private final RoomRepository roomRepo;
    private final TenantRepository tenantRepo;
    private final AuthService authService;

    public RoomService(RoomRepository roomRepo, TenantRepository tenantRepo, AuthService authService) {
        this.roomRepo = roomRepo;
        this.tenantRepo = tenantRepo;
        this.authService = authService;
    }

    public List<Room> getAllRooms(boolean includeInactive) {
        List<Room> all = roomRepo.findAll();
        if (includeInactive) {
            return all;
        }
        List<Room> active = new ArrayList<>();
        for (Room r : all) {
            if (r.isActive()) {
                active.add(r);
            }
        }
        return active;
    }

    public Room getRoomById(String roomId) {
        return roomRepo.findById(roomId);
    }

    public int getOccupiedCount(String roomId) {
        int count = 0;
        for (Tenant t : tenantRepo.findAll()) {
            if (t.isActive() && roomId.equals(t.getRoomId())) {
                count++;
            }
        }
        return count;
    }

    public int getAvailableSlots(Room room) {
        if (room == null || !room.isActive() || Room.STATUS_MAINTENANCE.equals(room.getStatus())) {
            return 0;
        }
        return Math.max(0, room.getCapacity() - getOccupiedCount(room.getId()));
    }

    public List<Room> searchRooms(String query, String statusFilter) {
        String q = query == null ? "" : query.trim().toLowerCase();
        String filter = statusFilter == null ? "All" : statusFilter.trim();
        List<Room> result = new ArrayList<>();
        for (Room r : getAllRooms(false)) {
            boolean matchesQuery = q.isEmpty()
                || r.getRoomNumber().toLowerCase().contains(q)
                || r.getType().toLowerCase().contains(q)
                || ("floor " + r.getFloor()).contains(q);
            boolean matchesStatus = "All".equalsIgnoreCase(filter) || r.getStatus().equalsIgnoreCase(filter);
            if (matchesQuery && matchesStatus) {
                result.add(r);
            }
        }
        return result;
    }

    public Room addRoom(String roomNumber, int floor, String type, int capacity, double monthlyRate) {
        authService.requireAdmin();
        validateRoomFields(roomNumber, floor, capacity, monthlyRate);
        List<Room> rooms = roomRepo.findAll();
        for (Room existing : rooms) {
            if (existing.isActive() && existing.getRoomNumber().equalsIgnoreCase(roomNumber.trim())) {
                throw new IllegalArgumentException("Room " + roomNumber.trim() + " already exists.");
            }
        }
        String id = "RM-" + roomNumber.trim().replaceAll("\\s+", "").toUpperCase();
        // Avoid ID clash with a previously deactivated room sharing the same number
        if (findById(rooms, id) != null) {
            id = id + "-" + (rooms.size() + 1);
        }
        Room room = new Room(id, roomNumber.trim(), floor, type, capacity, monthlyRate, Room.STATUS_AVAILABLE, true);
        rooms.add(room);
        roomRepo.saveAll(rooms);
        return room;
    }

    public Room updateRoom(String roomId, String roomNumber, int floor, String type,
                           int capacity, double monthlyRate, boolean underMaintenance) {
        authService.requireAdmin();
        validateRoomFields(roomNumber, floor, capacity, monthlyRate);
        List<Room> rooms = roomRepo.findAll();
        Room target = findById(rooms, roomId);
        if (target == null) {
            throw new IllegalArgumentException("Room not found: " + roomId);
        }
        int occupied = getOccupiedCount(roomId);
        if (capacity < occupied) {
            throw new IllegalArgumentException(
                "Capacity cannot be less than currently occupied beds (" + occupied + ").");
        }
        for (Room other : rooms) {
            if (other.isActive() && !other.getId().equals(roomId)
                    && other.getRoomNumber().equalsIgnoreCase(roomNumber.trim())) {
                throw new IllegalArgumentException("Room " + roomNumber.trim() + " already exists.");
            }
        }
        target.setRoomNumber(roomNumber.trim());
        target.setFloor(floor);
        target.setType(type);
        target.setCapacity(capacity);
        target.setMonthlyRate(monthlyRate);
        target.setStatus(underMaintenance ? Room.STATUS_MAINTENANCE : computeStatus(occupied, capacity));
        roomRepo.saveAll(rooms);
        return target;
    }

    public void deactivateRoom(String roomId) {
        authService.requireAdmin();
        int occupied = getOccupiedCount(roomId);
        if (occupied > 0) {
            throw new IllegalStateException(
                "Cannot deactivate a room with " + occupied + " active tenant(s). Move them out first.");
        }
        List<Room> rooms = roomRepo.findAll();
        Room target = findById(rooms, roomId);
        if (target == null) {
            throw new IllegalArgumentException("Room not found: " + roomId);
        }
        target.setActive(false);
        roomRepo.saveAll(rooms);
    }

    public void refreshRoomStatus(String roomId) {
        if (roomId == null || roomId.isEmpty()) {
            return;
        }
        List<Room> rooms = roomRepo.findAll();
        Room room = findById(rooms, roomId);
        if (room == null || !room.isActive()) {
            return;
        }
        if (Room.STATUS_MAINTENANCE.equals(room.getStatus())) {
            return;
        }
        int occupied = getOccupiedCount(roomId);
        room.setStatus(computeStatus(occupied, room.getCapacity()));
        roomRepo.saveAll(rooms);
    }

    public String computeStatus(int occupied, int capacity) {
        if (occupied <= 0) {
            return Room.STATUS_AVAILABLE;
        }
        if (occupied >= capacity) {
            return Room.STATUS_FULL;
        }
        return Room.STATUS_PARTIAL;
    }

    private void validateRoomFields(String roomNumber, int floor, int capacity, double monthlyRate) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number is required.");
        }
        if (floor <= 0) {
            throw new IllegalArgumentException("Floor must be at least 1.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be at least 1 bed.");
        }
        if (monthlyRate < 0) {
            throw new IllegalArgumentException("Monthly rate cannot be negative.");
        }
    }

    private Room findById(List<Room> rooms, String id) {
        for (Room r : rooms) {
            if (r.getId().equals(id)) {
                return r;
            }
        }
        return null;
    }
}
