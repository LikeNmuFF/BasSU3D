package com.dormease.model;

import java.time.LocalDate;

/**
 * Represents a tenant profile and lease contract.
 */
public class Tenant {
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_MOVED_OUT = "Moved Out";

    private String id;
    private String fullName;
    private String contactNumber;
    private String emergencyContact;
    private String roomId;
    private String bedLabel;
    private LocalDate moveInDate;
    private LocalDate contractEndDate;
    private double securityDeposit;
    private String status;

    public Tenant(String id, String fullName, String contactNumber, String emergencyContact,
                  String roomId, String bedLabel, LocalDate moveInDate, LocalDate contractEndDate,
                  double securityDeposit, String status) {
        this.id = id;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.emergencyContact = emergencyContact;
        this.roomId = roomId;
        this.bedLabel = bedLabel;
        this.moveInDate = moveInDate;
        this.contractEndDate = contractEndDate;
        this.securityDeposit = securityDeposit;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getBedLabel() { return bedLabel; }
    public void setBedLabel(String bedLabel) { this.bedLabel = bedLabel; }

    public LocalDate getMoveInDate() { return moveInDate; }
    public void setMoveInDate(LocalDate moveInDate) { this.moveInDate = moveInDate; }

    public LocalDate getContractEndDate() { return contractEndDate; }
    public void setContractEndDate(LocalDate contractEndDate) { this.contractEndDate = contractEndDate; }

    public double getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(double securityDeposit) { this.securityDeposit = securityDeposit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isActive() {
        return STATUS_ACTIVE.equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return fullName + " (" + id + ")";
    }
}
