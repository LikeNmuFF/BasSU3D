package com.dormease.service;

import com.dormease.model.Room;
import com.dormease.model.Tenant;
import com.dormease.repository.TenantRepository;
import com.dormease.util.DateUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages tenant profiles, room assignments, expiring-contract alerts, and move-outs.
 */
public class TenantService {
    public static final int EXPIRING_DAYS_THRESHOLD = 30;

    private final TenantRepository tenantRepo;
    private final RoomService roomService;
    private final AuthService authService;

    public TenantService(TenantRepository tenantRepo, RoomService roomService, AuthService authService) {
        this.tenantRepo = tenantRepo;
        this.roomService = roomService;
        this.authService = authService;
    }

    public List<Tenant> getAllTenants() {
        return tenantRepo.findAll();
    }

    public List<Tenant> getActiveTenants() {
        List<Tenant> active = new ArrayList<>();
        for (Tenant t : tenantRepo.findAll()) {
            if (t.isActive()) {
                active.add(t);
            }
        }
        return active;
    }

    public Tenant getTenantById(String tenantId) {
        return tenantRepo.findById(tenantId);
    }

    public List<Tenant> searchTenants(String query, String filter) {
        String q = query == null ? "" : query.trim().toLowerCase();
        String mode = filter == null ? "All" : filter.trim();
        LocalDate today = LocalDate.now();
        List<Tenant> result = new ArrayList<>();

        for (Tenant t : tenantRepo.findAll()) {
            Room room = roomService.getRoomById(t.getRoomId());
            String roomNo = room == null ? "" : room.getRoomNumber().toLowerCase();
            boolean matchesQuery = q.isEmpty()
                || t.getId().toLowerCase().contains(q)
                || t.getFullName().toLowerCase().contains(q)
                || t.getContactNumber().toLowerCase().contains(q)
                || roomNo.contains(q);

            boolean matchesFilter;
            if ("Active".equalsIgnoreCase(mode)) {
                matchesFilter = t.isActive();
            } else if ("Expiring Soon".equalsIgnoreCase(mode)) {
                matchesFilter = t.isActive()
                    && (DateUtil.isExpiringWithin(t.getContractEndDate(), today, EXPIRING_DAYS_THRESHOLD)
                        || DateUtil.isExpired(t.getContractEndDate(), today));
            } else if ("Moved Out".equalsIgnoreCase(mode)) {
                matchesFilter = !t.isActive();
            } else {
                matchesFilter = true;
            }

            if (matchesQuery && matchesFilter) {
                result.add(t);
            }
        }
        return result;
    }

    public Tenant registerTenant(String fullName, String contactNumber, String emergencyContact,
                                 String roomId, String bedLabel, LocalDate moveInDate,
                                 LocalDate contractEndDate, double securityDeposit) {
        authService.requireAuthenticated();
        validateTenant(fullName, contactNumber, emergencyContact, moveInDate, contractEndDate, securityDeposit);

        Room room = roomService.getRoomById(roomId);
        if (room == null || !room.isActive()) {
            throw new IllegalArgumentException("Selected room does not exist or is inactive.");
        }
        if (Room.STATUS_MAINTENANCE.equals(room.getStatus())) {
            throw new IllegalStateException("Room " + room.getRoomNumber() + " is under maintenance.");
        }
        if (roomService.getAvailableSlots(room) <= 0) {
            throw new IllegalStateException("Room " + room.getRoomNumber() + " has no available bed slots.");
        }

        List<Tenant> tenants = tenantRepo.findAll();
        String id = nextId(tenants);
        Tenant tenant = new Tenant(
            id, fullName.trim(), contactNumber.trim(), emergencyContact.trim(),
            roomId, bedLabel == null ? "Bed A" : bedLabel.trim(),
            moveInDate, contractEndDate, securityDeposit, Tenant.STATUS_ACTIVE
        );
        tenants.add(tenant);
        tenantRepo.saveAll(tenants);
        roomService.refreshRoomStatus(roomId);
        return tenant;
    }

    public Tenant updateTenant(String tenantId, String fullName, String contactNumber, String emergencyContact,
                               String roomId, String bedLabel, LocalDate moveInDate,
                               LocalDate contractEndDate, double securityDeposit) {
        authService.requireAuthenticated();
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tenant full name is required.");
        }
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number is required.");
        }

        List<Tenant> tenants = tenantRepo.findAll();
        Tenant target = findById(tenants, tenantId);
        if (target == null) {
            throw new IllegalArgumentException("Tenant not found: " + tenantId);
        }

        String oldRoomId = target.getRoomId();
        boolean isAdmin = authService.isAdmin();

        target.setContactNumber(contactNumber.trim());
        target.setEmergencyContact(emergencyContact == null ? "" : emergencyContact.trim());

        if (isAdmin) {
            validateTenant(fullName, contactNumber, emergencyContact, moveInDate, contractEndDate, securityDeposit);
            if (target.isActive() && !oldRoomId.equals(roomId)) {
                Room newRoom = roomService.getRoomById(roomId);
                if (newRoom == null || !newRoom.isActive()) {
                    throw new IllegalArgumentException("Selected room does not exist.");
                }
                if (roomService.getAvailableSlots(newRoom) <= 0) {
                    throw new IllegalStateException("Room " + newRoom.getRoomNumber() + " is already full.");
                }
            }
            target.setFullName(fullName.trim());
            target.setRoomId(roomId);
            target.setBedLabel(bedLabel == null ? target.getBedLabel() : bedLabel.trim());
            target.setMoveInDate(moveInDate);
            target.setContractEndDate(contractEndDate);
            target.setSecurityDeposit(securityDeposit);
        }

        tenantRepo.saveAll(tenants);
        if (!oldRoomId.equals(target.getRoomId())) {
            roomService.refreshRoomStatus(oldRoomId);
            roomService.refreshRoomStatus(target.getRoomId());
        }
        return target;
    }

    public Tenant renewContract(String tenantId, LocalDate newEndDate) {
        authService.requireAdmin();
        if (newEndDate == null) {
            throw new IllegalArgumentException("New contract end date is required.");
        }
        List<Tenant> tenants = tenantRepo.findAll();
        Tenant target = findById(tenants, tenantId);
        if (target == null) {
            throw new IllegalArgumentException("Tenant not found: " + tenantId);
        }
        if (!target.isActive()) {
            throw new IllegalStateException("Cannot renew a contract for a moved-out tenant.");
        }
        if (!newEndDate.isAfter(target.getMoveInDate())) {
            throw new IllegalArgumentException("Contract end date must be after move-in date.");
        }
        target.setContractEndDate(newEndDate);
        tenantRepo.saveAll(tenants);
        return target;
    }

    public Tenant moveOutTenant(String tenantId) {
        authService.requireAdmin();
        List<Tenant> tenants = tenantRepo.findAll();
        Tenant target = findById(tenants, tenantId);
        if (target == null) {
            throw new IllegalArgumentException("Tenant not found: " + tenantId);
        }
        if (!target.isActive()) {
            throw new IllegalStateException("Tenant is already marked as moved out.");
        }
        String freedRoomId = target.getRoomId();
        target.setStatus(Tenant.STATUS_MOVED_OUT);
        tenantRepo.saveAll(tenants);
        roomService.refreshRoomStatus(freedRoomId);
        return target;
    }

    public int countExpiringContracts(LocalDate today) {
        int count = 0;
        for (Tenant t : getActiveTenants()) {
            if (DateUtil.isExpiringWithin(t.getContractEndDate(), today, EXPIRING_DAYS_THRESHOLD)
                    || DateUtil.isExpired(t.getContractEndDate(), today)) {
                count++;
            }
        }
        return count;
    }

    private void validateTenant(String fullName, String contactNumber, String emergencyContact,
                                LocalDate moveInDate, LocalDate contractEndDate, double securityDeposit) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number is required.");
        }
        if (emergencyContact == null || emergencyContact.trim().isEmpty()) {
            throw new IllegalArgumentException("Emergency contact is required.");
        }
        if (moveInDate == null || contractEndDate == null) {
            throw new IllegalArgumentException("Move-in and contract end dates are required.");
        }
        if (contractEndDate.isBefore(moveInDate)) {
            throw new IllegalArgumentException("Contract end date cannot be earlier than move-in date.");
        }
        if (securityDeposit < 0) {
            throw new IllegalArgumentException("Security deposit cannot be negative.");
        }
    }

    private Tenant findById(List<Tenant> tenants, String id) {
        for (Tenant t : tenants) {
            if (t.getId().equals(id)) {
                return t;
            }
        }
        return null;
    }

    private String nextId(List<Tenant> tenants) {
        int max = 1000;
        for (Tenant t : tenants) {
            if (t.getId().startsWith("T-")) {
                try {
                    max = Math.max(max, Integer.parseInt(t.getId().substring(2)));
                } catch (NumberFormatException ignored) {}
            }
        }
        return "T-" + (max + 1);
    }
}
