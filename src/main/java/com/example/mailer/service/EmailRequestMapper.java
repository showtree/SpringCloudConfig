package com.example.mailer.service;

import com.example.mailer.dto.EmailRequest;
import com.example.mailer.model.EmailCampaign;
import com.example.mailer.model.EmailRecipient;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class EmailRequestMapper {
    
    public EmailCampaign toCampaign(EmailRequest request) {
        EmailCampaign campaign = new EmailCampaign();
        campaign.setName("Quick Send - " + request.getSubject());
        campaign.setSubject(request.getSubject());
        campaign.setTextContent(request.getTextContent());
        campaign.setHtmlContent(request.getHtmlContent());
        campaign.setFromDomain(request.getFromDomain());
        campaign.setFromEmail(request.getFromEmail());
        campaign.setFromName(request.getFromName());
        campaign.setReplyTo(request.getReplyTo());
        
        if (request.isScheduleLater() && request.getScheduledAt() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
            campaign.setScheduledAt(LocalDateTime.parse(request.getScheduledAt(), formatter));
            campaign.setStatus(EmailCampaign.CampaignStatus.SCHEDULED);
        } else {
            campaign.setStatus(EmailCampaign.CampaignStatus.DRAFT);
        }
        
        List<EmailRecipient> recipients = new ArrayList<>();
        for (String email : request.getRecipients()) {
            EmailRecipient recipient = new EmailRecipient();
            recipient.setEmailAddress(email);
            recipient.setStatus(EmailRecipient.RecipientStatus.PENDING);
            recipients.add(recipient);
        }
        
        campaign.setRecipients(recipients);
        campaign.setTotalRecipients(recipients.size());
        
        return campaign;
    }
}