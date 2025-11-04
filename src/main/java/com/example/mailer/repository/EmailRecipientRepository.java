package com.example.mailer.repository;

import com.example.mailer.model.EmailRecipient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailRecipientRepository extends JpaRepository<EmailRecipient, Long> {
    
    List<EmailRecipient> findByCampaignId(Long campaignId);
    
    List<EmailRecipient> findByCampaignIdAndStatus(Long campaignId, EmailRecipient.RecipientStatus status);
    
    List<EmailRecipient> findByDomain(String domain);
    
    @Query("SELECT COUNT(r) FROM EmailRecipient r WHERE r.campaign.id = :campaignId AND r.status = :status")
    long countByCampaignIdAndStatus(@Param("campaignId") Long campaignId, 
                                   @Param("status") EmailRecipient.RecipientStatus status);
    
    @Query("SELECT r.domain, COUNT(r) FROM EmailRecipient r WHERE r.campaign.id = :campaignId GROUP BY r.domain")
    List<Object[]> getDomainStatisticsForCampaign(@Param("campaignId") Long campaignId);
    
    @Query("SELECT r FROM EmailRecipient r WHERE r.status = 'FAILED' AND r.retryCount < 3")
    List<EmailRecipient> findFailedRecipientsForRetry();
}