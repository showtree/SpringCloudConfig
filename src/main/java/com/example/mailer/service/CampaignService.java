package com.example.mailer.service;

import com.example.mailer.model.EmailCampaign;
import com.example.mailer.model.EmailRecipient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CampaignService {
    
    @Autowired
    private EmailCampaignRepository campaignRepository;
    
    @Autowired
    private EmailRecipientRepository recipientRepository;
    
    @Autowired
    private EmailService emailService;
    
    public EmailCampaign createCampaign(EmailCampaign campaign) {
        campaign.setCreatedAt(java.time.LocalDateTime.now());
        campaign.setUpdatedAt(java.time.LocalDateTime.now());
        
        if (campaign.getRecipients() != null) {
            campaign.setTotalRecipients(campaign.getRecipients().size());
            campaign.getRecipients().forEach(recipient -> {
                recipient.setCampaign(campaign);
                recipient.setCreatedAt(java.time.LocalDateTime.now());
                recipient.setUpdatedAt(java.time.LocalDateTime.now());
            });
        }
        
        return campaignRepository.save(campaign);
    }
    
    public Optional<EmailCampaign> getCampaign(Long id) {
        return campaignRepository.findById(id);
    }
    
    public Page<EmailCampaign> getAllCampaigns(Pageable pageable) {
        return campaignRepository.findAll(pageable);
    }
    
    public EmailCampaign updateCampaign(EmailCampaign campaign) {
        campaign.setUpdatedAt(java.time.LocalDateTime.now());
        return campaignRepository.save(campaign);
    }
    
    public void deleteCampaign(Long id) {
        campaignRepository.deleteById(id);
    }
    
    public void sendCampaign(Long id) {
        Optional<EmailCampaign> campaignOpt = campaignRepository.findById(id);
        if (campaignOpt.isPresent()) {
            EmailCampaign campaign = campaignOpt.get();
            
            if (campaign.getStatus() == EmailCampaign.CampaignStatus.DRAFT || 
                campaign.getStatus() == EmailCampaign.CampaignStatus.PAUSED) {
                
                emailService.sendCampaignEmails(campaign);
            } else {
                throw new IllegalStateException("Campaign cannot be sent in current status: " + campaign.getStatus());
            }
        } else {
            throw new IllegalArgumentException("Campaign not found with id: " + id);
        }
    }
    
    public void pauseCampaign(Long id) {
        Optional<EmailCampaign> campaignOpt = campaignRepository.findById(id);
        if (campaignOpt.isPresent()) {
            EmailCampaign campaign = campaignOpt.get();
            if (campaign.getStatus() == EmailCampaign.CampaignStatus.SENDING) {
                campaign.setStatus(EmailCampaign.CampaignStatus.PAUSED);
                campaignRepository.save(campaign);
            }
        }
    }
    
    public void resumeCampaign(Long id) {
        Optional<EmailCampaign> campaignOpt = campaignRepository.findById(id);
        if (campaignOpt.isPresent()) {
            EmailCampaign campaign = campaignOpt.get();
            if (campaign.getStatus() == EmailCampaign.CampaignStatus.PAUSED) {
                campaign.setStatus(EmailCampaign.CampaignStatus.SENDING);
                campaignRepository.save(campaign);
                emailService.sendCampaignEmails(campaign);
            }
        }
    }
    
    public List<EmailRecipient> getCampaignRecipients(Long campaignId) {
        return recipientRepository.findByCampaignId(campaignId);
    }
    
    public EmailCampaign addRecipientsToCampaign(Long campaignId, List<EmailRecipient> recipients) {
        Optional<EmailCampaign> campaignOpt = campaignRepository.findById(campaignId);
        if (campaignOpt.isPresent()) {
            EmailCampaign campaign = campaignOpt.get();
            
            recipients.forEach(recipient -> {
                recipient.setCampaign(campaign);
                recipient.setCreatedAt(java.time.LocalDateTime.now());
                recipient.setUpdatedAt(java.time.LocalDateTime.now());
            });
            
            campaign.getRecipients().addAll(recipients);
            campaign.setTotalRecipients(campaign.getRecipients().size());
            campaign.setUpdatedAt(java.time.LocalDateTime.now());
            
            return campaignRepository.save(campaign);
        } else {
            throw new IllegalArgumentException("Campaign not found with id: " + campaignId);
        }
    }
}