package com.example.mailer.service;

import com.example.mailer.model.EmailRecipient;
import com.example.mailer.repository.EmailRecipientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetryService {
    
    @Autowired
    private EmailRecipientRepository recipientRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Scheduled(fixedDelay = 300000) // Run every 5 minutes
    public void retryFailedEmails() {
        List<EmailRecipient> failedRecipients = recipientRepository.findFailedRecipientsForRetry();
        
        for (EmailRecipient recipient : failedRecipients) {
            try {
                // Retry logic would go here
                // This is a simplified version
                recipient.setRetryCount(recipient.getRetryCount() + 1);
                recipient.setUpdatedAt(java.time.LocalDateTime.now());
                recipientRepository.save(recipient);
                
            } catch (Exception e) {
                // Log error and continue with next recipient
            }
        }
    }
}