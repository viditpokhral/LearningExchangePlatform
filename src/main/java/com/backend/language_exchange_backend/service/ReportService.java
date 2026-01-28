package com.backend.language_exchange_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.language_exchange_backend.dto.ReportDTO;
import com.backend.language_exchange_backend.entity.Match;
import com.backend.language_exchange_backend.entity.Report;
import com.backend.language_exchange_backend.entity.User;
import com.backend.language_exchange_backend.repository.MatchRepository;
import com.backend.language_exchange_backend.repository.ReportRepository;
import com.backend.language_exchange_backend.repository.UserRepository;

/**
 * Service for report operations
 */
@Service
public class ReportService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private static final int MAX_REPORTS_BEFORE_BAN = 5;
    
    @Autowired
    private ReportRepository reportRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchRepository matchRepository;
    
    /**
     * Create a new report
     */
    @Transactional
    public ReportDTO.ReportResponse createReport(String reporterUsername, ReportDTO.CreateReportRequest request) {
        User reporter = userRepository.findByUsername(reporterUsername)
            .orElseThrow(() -> new RuntimeException("Reporter user not found"));
        
        User reportedUser = userRepository.findById(request.getReportedUserId())
            .orElseThrow(() -> new RuntimeException("Reported user not found"));
        
        // Prevent self-reporting
        if (reporter.getId().equals(reportedUser.getId())) {
            throw new RuntimeException("Cannot report yourself");
        }
        
        Match match = null;
        if (request.getMatchId() != null) {
            match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new RuntimeException("Match not found"));
        }
        
        // Create report
        Report report = new Report();
        report.setReporter(reporter);
        report.setReportedUser(reportedUser);
        report.setMatch(match);
        
        try {
            report.setReason(Report.ReportReason.valueOf(request.getReason().toUpperCase()));
        } catch (IllegalArgumentException e) {
            report.setReason(Report.ReportReason.OTHER);
        }
        
        report.setDescription(request.getDescription());
        report.setStatus(Report.ReportStatus.PENDING);
        
        reportRepository.save(report);
        
        logger.info("Report created: User {} reported user {}", 
                   reporterUsername, reportedUser.getUsername());
        
        // Update report count for reported user
        reportedUser.setReportCount(reportedUser.getReportCount() + 1);
        
        // Auto-ban if threshold reached
        if (reportedUser.getReportCount() >= MAX_REPORTS_BEFORE_BAN) {
            reportedUser.setIsActive(false);
            reportedUser.setStatus(User.UserStatus.OFFLINE);
            logger.warn("User {} has been automatically deactivated due to {} reports", 
                       reportedUser.getUsername(), reportedUser.getReportCount());
        }
        
        userRepository.save(reportedUser);
        
        return buildReportResponse(report);
    }
    
    /**
     * Get reports made by a user
     */
    public List<ReportDTO.ReportResponse> getReportsByUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Report> reports = reportRepository.findByReporterId(user.getId());
        
        return reports.stream()
            .map(this::buildReportResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Get all pending reports (admin function)
     */
    public List<ReportDTO.ReportResponse> getPendingReports() {
        List<Report> reports = reportRepository.findAllPendingReports();
        
        return reports.stream()
            .map(this::buildReportResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Update report status (admin function)
     */
    @Transactional
    public ReportDTO.ReportResponse updateReportStatus(Long reportId, String status, String adminNotes) {
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new RuntimeException("Report not found"));
        
        try {
            report.setStatus(Report.ReportStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid report status: " + status);
        }
        
        if (report.getStatus() == Report.ReportStatus.RESOLVED || 
            report.getStatus() == Report.ReportStatus.DISMISSED) {
            report.setResolvedAt(LocalDateTime.now());
        }
        
        if (adminNotes != null) {
            report.setAdminNotes(adminNotes);
        }
        
        reportRepository.save(report);
        
        logger.info("Report {} status updated to {}", reportId, status);
        
        return buildReportResponse(report);
    }
    
    /**
     * Build report response DTO
     */
    private ReportDTO.ReportResponse buildReportResponse(Report report) {
        return new ReportDTO.ReportResponse(
            report.getId(),
            report.getReporter().getId(),
            report.getReporter().getUsername(),
            report.getReportedUser().getId(),
            report.getReportedUser().getUsername(),
            report.getMatch() != null ? report.getMatch().getId() : null,
            report.getReason().toString(),
            report.getDescription(),
            report.getStatus().toString(),
            report.getCreatedAt(),
            report.getResolvedAt(),
            report.getAdminNotes()
        );
    }
}