package com.example.mailer.scheduler;

import com.example.mailer.model.EmailCampaign;
import com.example.mailer.repository.EmailCampaignRepository;
import com.example.mailer.service.CampaignService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class CampaignScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(CampaignScheduler.class);
    
    @Autowired
    private EmailCampaignRepository campaignRepository;
    
    @Autowired
    private CampaignService campaignService;
    
    @Scheduled(fixedDelay = 60000) // Run every minute
    public void processScheduledCampaigns() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextMinute = now.plusMinutes(1);
        
        List<EmailCampaign> scheduledCampaigns = campaignRepository.findScheduledCampaignsBetween(now, nextMinute);
        
        for (EmailCampaign campaign : scheduledCampaigns) {
            try {
                logger.info("Processing scheduled campaign: {}", campaign.getName());
                campaignService.sendCampaign(campaign.getId());
            } catch (Exception e) {
                logger.error("Error processing scheduled campaign: {}", campaign.getName(), e);
            }
        }
    }
    
    @Scheduled(cron = "0 0 0 * * ?") // Run at midnight every day
    public void resetDailyCounters() {
        logger.info("Resetting daily counters and cleaning up old data");
        // Additional cleanup operations can be added here
    }
}