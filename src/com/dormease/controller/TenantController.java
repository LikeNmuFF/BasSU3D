package com.dormease.controller;

import com.dormease.model.Tenant;
import com.dormease.service.TenantService;
import com.dormease.util.DateUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Mediates tenant registry, contract renewal, and move-out validation.
 */
public class TenantController {
    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    public List<Tenant> getTenants(String query, String filter) {
        return tenantService.searchTenants(query, filter);
    }

    public List<Tenant> getActiveTenants() {
        return tenantService.getActiveTenants();
    }

    public Tenant getTenantById(String tenantId) {
        return tenantService.getTenantById(tenantId);
    }

    public Tenant registerTenant(String fullName, String contact, String emergencyContact,
                                 String roomId, String bedLabel, String moveInText,
                                 String endDateText, String depositText) {
        LocalDate moveIn = DateUtil.parseRequired(moveInText, "Move-in date");
        LocalDate endDate = DateUtil.parseRequired(endDateText, "Contract end date");
        double deposit = parseDouble(depositText, "Security deposit");
        return tenantService.registerTenant(fullName, contact, emergencyContact, roomId, bedLabel, moveIn, endDate, deposit);
    }

    public Tenant updateTenant(String tenantId, String fullName, String contact, String emergencyContact,
                               String roomId, String bedLabel, String moveInText,
                               String endDateText, String depositText) {
        LocalDate moveIn = DateUtil.parseRequired(moveInText, "Move-in date");
        LocalDate endDate = DateUtil.parseRequired(endDateText, "Contract end date");
        double deposit = parseDouble(depositText, "Security deposit");
        return tenantService.updateTenant(tenantId, fullName, contact, emergencyContact, roomId, bedLabel, moveIn, endDate, deposit);
    }

    public Tenant renewContract(String tenantId, String newEndDateText) {
        LocalDate newEnd = DateUtil.parseRequired(newEndDateText, "New end date");
        return tenantService.renewContract(tenantId, newEnd);
    }

    public Tenant moveOutTenant(String tenantId) {
        return tenantService.moveOutTenant(tenantId);
    }

    private double parseDouble(String raw, String field) {
        try {
            return Double.parseDouble(raw.trim().replace(",", ""));
        } catch (Exception e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }
}
