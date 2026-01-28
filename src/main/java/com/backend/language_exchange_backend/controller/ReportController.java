package com.backend.language_exchange_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.backend.language_exchange_backend.dto.ReportDTO;
import com.backend.language_exchange_backend.service.ReportService;

import jakarta.validation.Valid;

/**
 * REST Controller for report operations
 */
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    /**
     * Create a new report
     * POST /api/reports
     */
    @PostMapping
    public ResponseEntity<?> createReport(
            @Valid @RequestBody ReportDTO.CreateReportRequest request,
            Authentication authentication) {
        try {
            ReportDTO.ReportResponse response = 
                reportService.createReport(authentication.getName(), request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Get reports made by current user
     * GET /api/reports/my-reports
     */
    @GetMapping("/my-reports")
    public ResponseEntity<?> getMyReports(Authentication authentication) {
        try {
            List<ReportDTO.ReportResponse> reports = 
                reportService.getReportsByUser(authentication.getName());
            return ResponseEntity.ok(reports);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Get all pending reports (admin endpoint)
     * GET /api/reports/pending
     */
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingReports() {
        try {
            List<ReportDTO.ReportResponse> reports = reportService.getPendingReports();
            return ResponseEntity.ok(reports);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Update report status (admin endpoint)
     * PUT /api/reports/{reportId}/status
     */
    @PutMapping("/{reportId}/status")
    public ResponseEntity<?> updateReportStatus(
            @PathVariable Long reportId,
            @RequestParam String status,
            @RequestParam(required = false) String adminNotes) {
        try {
            ReportDTO.ReportResponse response = 
                reportService.updateReportStatus(reportId, status, adminNotes);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}