package com.backend.language_exchange_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.language_exchange_backend.entity.Report;

/**
 * Repository for Report entity operations
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    
    /**
     * Find reports made by a user
     */
    List<Report> findByReporterId(Long reporterId);
    
    /**
     * Find reports against a user
     */
    List<Report> findByReportedUserId(Long reportedUserId);
    
    /**
     * Find reports by status
     */
    List<Report> findByStatus(Report.ReportStatus status);
    
    /**
     * Count valid (not dismissed) reports against a user
     */
    @Query("SELECT COUNT(r) FROM Report r WHERE r.reportedUser.id = :userId " +
           "AND r.status != 'DISMISSED'")
    Integer countValidReportsByUserId(@Param("userId") Long userId);
    
    /**
     * Find all pending reports ordered by creation date
     */
    @Query("SELECT r FROM Report r WHERE r.status = 'PENDING' ORDER BY r.createdAt ASC")
    List<Report> findAllPendingReports();
}