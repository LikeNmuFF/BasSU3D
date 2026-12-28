package com.dormease.model;

import java.time.LocalDate;

/**
 * Represents a facility repair or maintenance ticket linked to a room.
 */
public class MaintenanceTicket {
    public static final String PRIORITY_LOW = "Low";
    public static final String PRIORITY_MEDIUM = "Medium";
    public static final String PRIORITY_HIGH = "High";

    public static final String STATUS_OPEN = "Open";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_RESOLVED = "Resolved";

    private String id;
    private String roomId;
    private String tenantId;
    private LocalDate dateLogged;
    private String category;
    private String priority;
    private String notes;
    private double repairCost;
    private String status;

    public MaintenanceTicket(String id, String roomId, String tenantId, LocalDate dateLogged,
                             String category, String priority, String notes,
                             double repairCost, String status) {
        this.id = id;
        this.roomId = roomId;
        this.tenantId = tenantId;
        this.dateLogged = dateLogged;
        this.category = category;
        this.priority = priority;
        this.notes = notes;
        this.repairCost = repairCost;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public LocalDate getDateLogged() { return dateLogged; }
    public void setDateLogged(LocalDate dateLogged) { this.dateLogged = dateLogged; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getRepairCost() { return repairCost; }
    public void setRepairCost(double repairCost) { this.repairCost = repairCost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
