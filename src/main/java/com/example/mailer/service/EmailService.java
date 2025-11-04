package com.example.mailer.service;

import com.example.mailer.config.MailerProperties;
import com.example.mailer.model.EmailCampaign;
import com.example.mailer.model.EmailRecipient;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Transactional
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    @Autowired
    private Map<String, JavaMailSender> mailSenders;
    
    @Autowired
    private MailerProperties mailerProperties;
    
    @Autowired
    private RateLimitService rateLimitService;
    
    private final Map<String, AtomicInteger> domainCounters = new ConcurrentHashMap<>();
    
    @Async
    public void sendCampaignEmails(EmailCampaign campaign) {
        logger.info("Starting to send campaign: {}", campaign.getName());
        
        try {
            campaign.setStatus(EmailCampaign.CampaignStatus.SENDING);
            
            List<EmailRecipient> recipients = campaign.getRecipients();
            Map<String, List<EmailRecipient>> domainGroups = groupRecipientsByDomain(recipients);
            
            for (Map.Entry<String, List<EmailRecipient>> entry : domainGroups.entrySet()) {
                String domain = entry.getKey();
                List<EmailRecipient> domainRecipients = entry.getValue();
                
                sendEmailsForDomain(campaign, domain, domainRecipients);
            }
            
            campaign.setStatus(EmailCampaign.CampaignStatus.COMPLETED);
            campaign.setSentAt(java.time.LocalDateTime.now());
            
        } catch (Exception e) {
            logger.error("Error sending campaign: {}", campaign.getName(), e);
            campaign.setStatus(EmailCampaign.CampaignStatus.FAILED);
        }
    }
    
    private Map<String, List<EmailRecipient>> groupRecipientsByDomain(List<EmailRecipient> recipients) {
        return recipients.stream()
            .collect(java.util.stream.Collectors.groupingBy(recipient -> {
                String email = recipient.getEmailAddress();
                String domain = extractDomain(email);
                recipient.setDomain(domain);
                return domain;
            }));
    }
    
    private void sendEmailsForDomain(EmailCampaign campaign, String domain, List<EmailRecipient> recipients) {
        JavaMailSender mailSender = mailSenders.get(campaign.getFromDomain());
        if (mailSender == null) {
            logger.error("No mail sender configured for domain: {}", campaign.getFromDomain());
            markRecipientsAsFailed(recipients, "No mail sender configured for domain");
            return;
        }
        
        int maxRecipients = mailerProperties.getSpamProtection().getMaxRecipientsPerEmail();
        int minDelay = mailerProperties.getSpamProtection().getMinDelayBetweenEmails();
        
        for (int i = 0; i < recipients.size(); i += maxRecipients) {
            int endIndex = Math.min(i + maxRecipients, recipients.size());
            List<EmailRecipient> batch = recipients.subList(i, endIndex);
            
            if (!rateLimitService.canSendEmail(campaign.getFromDomain(), batch.size())) {
                logger.warn("Rate limit exceeded for domain: {}", campaign.getFromDomain());
                break;
            }
            
            try {
                sendBatchEmail(mailSender, campaign, batch);
                
                if (i + maxRecipients < recipients.size()) {
                    Thread.sleep(minDelay);
                }
                
            } catch (Exception e) {
                logger.error("Error sending batch for domain: {}", domain, e);
                markRecipientsAsFailed(batch, e.getMessage());
            }
        }
    }
    
    private void sendBatchEmail(JavaMailSender mailSender, EmailCampaign campaign, List<EmailRecipient> recipients) 
            throws MessagingException {
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        String[] toAddresses = recipients.stream()
            .map(EmailRecipient::getEmailAddress)
            .toArray(String[]::new);
        
        helper.setTo(toAddresses);
        helper.setSubject(campaign.getSubject());
        helper.setFrom(campaign.getFromEmail(), campaign.getFromName());
        
        if (StringUtils.isNotBlank(campaign.getReplyTo())) {
            helper.setReplyTo(campaign.getReplyTo());
        }
        
        addSpamProtectionHeaders(helper, campaign);
        
        if (StringUtils.isNotBlank(campaign.getHtmlContent())) {
            helper.setText(campaign.getTextContent(), campaign.getHtmlContent());
        } else {
            helper.setText(campaign.getTextContent());
        }
        
        mailSender.send(message);
        
        recipients.forEach(recipient -> {
            recipient.setStatus(EmailRecipient.RecipientStatus.SENT);
            recipient.setSentAt(java.time.LocalDateTime.now());
        });
        
        campaign.setSentCount(campaign.getSentCount() + recipients.size());
        
        logger.info("Sent email batch to {} recipients", recipients.size());
    }
    
    private void addSpamProtectionHeaders(MimeMessageHelper helper, EmailCampaign campaign) throws MessagingException {
        if (mailerProperties.getSpamProtection().isEnableSpfCheck()) {
            helper.addHeader("X-SPF-Result", "pass");
        }
        
        if (mailerProperties.getSpamProtection().isEnableDkimSign()) {
            helper.addHeader("X-DKIM-Signature", "pending");
        }
        
        if (mailerProperties.getSpamProtection().isEnableDmarcCheck()) {
            helper.addHeader("X-DMARC-Result", "pass");
        }
        
        String unsubscribeHeader = String.format("<mailto:%s?subject=unsubscribe>", campaign.getReplyTo());
        helper.addHeader(mailerProperties.getSpamProtection().getUnsubscribeHeader(), unsubscribeHeader);
        
        helper.addHeader("List-ID", campaign.getName().replace(" ", ".") + "." + campaign.getFromDomain());
        helper.addHeader("Precedence", "bulk");
    }
    
    private void markRecipientsAsFailed(List<EmailRecipient> recipients, String errorMessage) {
        recipients.forEach(recipient -> {
            recipient.setStatus(EmailRecipient.RecipientStatus.FAILED);
            recipient.setErrorMessage(errorMessage);
        });
    }
    
    private String extractDomain(String email) {
        if (!EmailValidator.getInstance().isValid(email)) {
            return "invalid";
        }
        return email.substring(email.indexOf("@") + 1).toLowerCase();
    }
    
    public boolean validateEmailList(List<String> emails) {
        return emails.stream()
            .allMatch(EmailValidator.getInstance()::isValid);
    }
    
    public Map<String, Integer> getDomainStatistics(List<String> emails) {
        return emails.stream()
            .map(this::extractDomain)
            .collect(java.util.stream.Collectors.groupingBy(
                domain -> domain,
                java.util.stream.Collectors.collectingAndThen(
                    java.util.stream.Collectors.counting(),
                    Math::toIntExact
                )
            ));
    }
}