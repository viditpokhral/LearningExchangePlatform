package com.backend.language_exchange_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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

@Service
public class ReportService {
    
    @Autowired
    private ReportRepository reportRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchRepository matchRepository;
    
    @Transactional
    public ReportDTO.ReportResponse createReport(String reporterUsername, ReportDTO.CreateReportRequest request) {
        User reporter = userRepository.findByUsername(reporterUsername)
            .orElseThrow(() -> new RuntimeException("Reporter user not found"));
        
        User reportedUser = userRepository.findById(request.getReportedUserId())
            .orElseThrow(() -> new RuntimeException("Reported user not found"));
        
        Match match = null;
        if (request.getMatchId() != null) {
            match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new RuntimeException("Match not found"));
        }
        
        Report report = new Report();
        report.setReporter(reporter);
        report.setReportedUser(reportedUser);
        report.setMatch(match);
        report.setReason(Report.ReportReason.valueOf(request.getReason().toUpperCase()));
        report.setDescription(request.getDescription());
        report.setStatus(Report.ReportStatus.PENDING);
        
        reportRepository.save(report);
        
        // Increment report count for reported user
        reportedUser.setReportCount(reportedUser.getReportCount() + 1);
        
        // If user has too many reports, deactivate their account
        if (reportedUser.getReportCount() >= 5) {
            reportedUser.setIsActive(false);
        }
        
        userRepository.save(reportedUser);
        
        return buildReportResponse(report);
    }
    
    public List<ReportDTO.ReportResponse> getReportsByUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Report> reports = reportRepository.findByReporterId(user.getId());
        
        return reports.stream()
            .map(this::buildReportResponse)
            .collect(Collectors.toList());
    }
    
    public List<ReportDTO.ReportResponse> getPendingReports() {
        List<Report> reports = reportRepository.findByStatus(Report.ReportStatus.PENDING);
        
        return reports.stream()
            .map(this::buildReportResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public ReportDTO.ReportResponse updateReportStatus(Long reportId, String status) {
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new RuntimeException("Report not found"));
        
        report.setStatus(Report.ReportStatus.valueOf(status.toUpperCase()));
        
        if (report.getStatus() == Report.ReportStatus.RESOLVED || 
            report.getStatus() == Report.ReportStatus.DISMISSED) {
            report.setResolvedAt(LocalDateTime.now());
        }
        
        reportRepository.save(report);
        
        return buildReportResponse(report);
    }
    
    private ReportDTO.ReportResponse buildReportResponse(Report report) {
        ReportDTO.ReportResponse response = new ReportDTO.ReportResponse();
        response.setId(report.getId());
        response.setReporterId(report.getReporter().getId());
        response.setReporterUsername(report.getReporter().getUsername());
        response.setReportedUserId(report.getReportedUser().getId());
        response.setReportedUsername(report.getReportedUser().getUsername());
        response.setMatchId(report.getMatch() != null ? report.getMatch().getId() : null);
        response.setReason(report.getReason().toString());
        response.setDescription(report.getDescription());
        response.setStatus(report.getStatus().toString());
        response.setCreatedAt(report.getCreatedAt());
        response.setResolvedAt(report.getResolvedAt());
        return response;
    }
}
