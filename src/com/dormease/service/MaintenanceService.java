package com.dormease.service;

import com.dormease.model.MaintenanceTicket;
import com.dormease.model.Room;
import com.dormease.repository.TicketRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages room repair tickets, priority/status filtering, and maintenance cost totals.
 */
public class MaintenanceService {
    private final TicketRepository ticketRepo;
    private final RoomService roomService;
    private final AuthService authService;

    public MaintenanceService(TicketRepository ticketRepo, RoomService roomService, AuthService authService) {
        this.ticketRepo = ticketRepo;
        this.roomService = roomService;
        this.authService = authService;
    }

    public List<MaintenanceTicket> getAllTickets() {
        return ticketRepo.findAll();
    }

    public List<MaintenanceTicket> filterTickets(String statusFilter, String priorityFilter) {
        String status = statusFilter == null ? "All" : statusFilter.trim();
        String priority = priorityFilter == null ? "All" : priorityFilter.trim();
        List<MaintenanceTicket> result = new ArrayList<>();
        for (MaintenanceTicket t : ticketRepo.findAll()) {
            boolean matchesStatus = "All".equalsIgnoreCase(status) || t.getStatus().equalsIgnoreCase(status);
            boolean matchesPriority = "All".equalsIgnoreCase(priority) || t.getPriority().equalsIgnoreCase(priority);
            if (matchesStatus && matchesPriority) {
                result.add(t);
            }
        }
        return result;
    }

    public MaintenanceTicket logTicket(String roomId, String tenantId, String category,
                                       String priority, String notes, double repairCost) {
        authService.requireAuthenticated();
        Room room = roomService.getRoomById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Please select a valid room.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (notes == null || notes.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue notes are required.");
        }
        if (repairCost < 0) {
            throw new IllegalArgumentException("Repair cost cannot be negative.");
        }
        double effectiveCost = authService.isAdmin() ? repairCost : 0.0;
        List<MaintenanceTicket> tickets = ticketRepo.findAll();
        MaintenanceTicket ticket = new MaintenanceTicket(
            nextId(tickets), roomId, tenantId == null ? "" : tenantId,
            LocalDate.now(), category.trim(), priority, notes.trim(),
            effectiveCost, MaintenanceTicket.STATUS_OPEN
        );
        tickets.add(ticket);
        ticketRepo.saveAll(tickets);
        return ticket;
    }

    public MaintenanceTicket updateTicket(String ticketId, String status, String notes, double repairCost) {
        authService.requireAuthenticated();
        if (repairCost < 0) {
            throw new IllegalArgumentException("Repair cost cannot be negative.");
        }
        List<MaintenanceTicket> tickets = ticketRepo.findAll();
        for (MaintenanceTicket t : tickets) {
            if (t.getId().equals(ticketId)) {
                t.setStatus(status);
                if (notes != null && !notes.trim().isEmpty()) {
                    t.setNotes(notes.trim());
                }
                if (authService.isAdmin()) {
                    t.setRepairCost(repairCost);
                }
                ticketRepo.saveAll(tickets);
                return t;
            }
        }
        throw new IllegalArgumentException("Ticket not found: " + ticketId);
    }

    public double getTotalRepairCost() {
        double total = 0.0;
        for (MaintenanceTicket t : ticketRepo.findAll()) {
            total += t.getRepairCost();
        }
        return total;
    }

    public int countOpenTickets() {
        int count = 0;
        for (MaintenanceTicket t : ticketRepo.findAll()) {
            if (!MaintenanceTicket.STATUS_RESOLVED.equalsIgnoreCase(t.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int countHighPriorityOpen() {
        int count = 0;
        for (MaintenanceTicket t : ticketRepo.findAll()) {
            if (!MaintenanceTicket.STATUS_RESOLVED.equalsIgnoreCase(t.getStatus())
                    && MaintenanceTicket.PRIORITY_HIGH.equalsIgnoreCase(t.getPriority())) {
                count++;
            }
        }
        return count;
    }

    private String nextId(List<MaintenanceTicket> tickets) {
        int max = 3000;
        for (MaintenanceTicket t : tickets) {
            if (t.getId().startsWith("MT-")) {
                try {
                    max = Math.max(max, Integer.parseInt(t.getId().substring(3)));
                } catch (NumberFormatException ignored) {}
            }
        }
        return "MT-" + (max + 1);
    }
}
