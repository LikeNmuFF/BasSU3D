package com.dormease.controller;

import com.dormease.service.ReportService;

import java.nio.file.Path;

/**
 * Provides live KPI summaries and Admin CSV report exports.
 */
public class DashboardController {
    private final ReportService reportService;

    public DashboardController(ReportService reportService) {
        this.reportService = reportService;
    }

    public ReportService.DashboardSummary getSummary() {
        return reportService.buildSummary();
    }

    public void exportBillingCsv(Path targetFile) {
        reportService.exportBillingCsv(targetFile);
    }
}
