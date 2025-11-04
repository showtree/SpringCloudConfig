package com.example.mailer.repository;

import com.example.mailer.model.EmailCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailCampaignRepository extends JpaRepository<EmailCampaign, Long> {
    
    List<EmailCampaign> findByStatus(EmailCampaign.CampaignStatus status);
    
    Page<EmailCampaign> findByStatus(EmailCampaign.CampaignStatus status, Pageable pageable);
    
    @Query("SELECT c FROM EmailCampaign c WHERE c.scheduledAt BETWEEN :start AND :end")
    List<EmailCampaign> findScheduledCampaignsBetween(@Param("start") LocalDateTime start, 
                                                      @Param("end") LocalDateTime end);
    
    @Query("SELECT COUNT(c) FROM EmailCampaign c WHERE c.status = :status AND c.createdAt >= :since")
    long countByStatusSince(@Param("status") EmailCampaign.CampaignStatus status, 
                            @Param("since") LocalDateTime since);
}