package com.backend.language_exchange_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.Report;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    
    List<Report> findByReporterId(Long reporterId);
    
    List<Report> findByReportedUserId(Long reportedUserId);
    
    List<Report> findByStatus(Report.ReportStatus status);
    
    @Query("SELECT COUNT(r) FROM Report r WHERE r.reportedUser.id = :userId AND r.status != 'DISMISSED'")
    Integer countValidReportsByUserId(@Param("userId") Long userId);
}