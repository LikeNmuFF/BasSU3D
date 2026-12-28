package com.dormease.controller;

import com.dormease.model.MaintenanceTicket;
import com.dormease.service.MaintenanceService;

import java.util.List;

/**
 * Mediates maintenance ticket logging, filtering, and status updates.
 */
public class MaintenanceController {
    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    public List<MaintenanceTicket> getTickets(String statusFilter, String priorityFilter) {
        return maintenanceService.filterTickets(statusFilter, priorityFilter);
    }

    public MaintenanceTicket logTicket(String roomId, String tenantId, String category,
                                       String priority, String notes, String costText) {
        double cost = parseOptionalDouble(costText, "Repair cost");
        return maintenanceService.logTicket(roomId, tenantId, category, priority, notes, cost);
    }

    public MaintenanceTicket updateTicket(String ticketId, String status, String notes, String costText) {
        double cost = parseOptionalDouble(costText, "Repair cost");
        return maintenanceService.updateTicket(ticketId, status, notes, cost);
    }

    public double getTotalRepairCost() {
        return maintenanceService.getTotalRepairCost();
    }

    private double parseOptionalDouble(String raw, String field) {
        if (raw == null || raw.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(raw.trim().replace(",", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }
}
