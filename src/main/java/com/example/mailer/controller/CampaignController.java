package com.example.mailer.controller;

import com.example.mailer.model.EmailCampaign;
import com.example.mailer.model.EmailRecipient;
import com.example.mailer.service.CampaignService;
import com.example.mailer.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/campaigns")
@CrossOrigin(origins = "*")
public class CampaignController {
    
    @Autowired
    private CampaignService campaignService;
    
    @Autowired
    private EmailService emailService;
    
    @PostMapping
    public ResponseEntity<EmailCampaign> createCampaign(@Valid @RequestBody EmailCampaign campaign) {
        EmailCampaign created = campaignService.createCampaign(campaign);
        return ResponseEntity.ok(created);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EmailCampaign> getCampaign(@PathVariable Long id) {
        return campaignService.getCampaign(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<Page<EmailCampaign>> getAllCampaigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EmailCampaign> campaigns = campaignService.getAllCampaigns(pageable);
        return ResponseEntity.ok(campaigns);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<EmailCampaign> updateCampaign(@PathVariable Long id, 
                                                       @Valid @RequestBody EmailCampaign campaign) {
        campaign.setId(id);
        EmailCampaign updated = campaignService.updateCampaign(campaign);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/send")
    public ResponseEntity<Void> sendCampaign(@PathVariable Long id) {
        campaignService.sendCampaign(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/pause")
    public ResponseEntity<Void> pauseCampaign(@PathVariable Long id) {
        campaignService.pauseCampaign(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/resume")
    public ResponseEntity<Void> resumeCampaign(@PathVariable Long id) {
        campaignService.resumeCampaign(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}/recipients")
    public ResponseEntity<List<EmailRecipient>> getCampaignRecipients(@PathVariable Long id) {
        List<EmailRecipient> recipients = campaignService.getCampaignRecipients(id);
        return ResponseEntity.ok(recipients);
    }
    
    @PostMapping("/{id}/recipients")
    public ResponseEntity<EmailCampaign> addRecipients(@PathVariable Long id, 
                                                       @Valid @RequestBody List<EmailRecipient> recipients) {
        EmailCampaign campaign = campaignService.addRecipientsToCampaign(id, recipients);
        return ResponseEntity.ok(campaign);
    }
    
    @PostMapping("/validate-emails")
    public ResponseEntity<Map<String, Object>> validateEmails(@RequestBody List<String> emails) {
        boolean isValid = emailService.validateEmailList(emails);
        Map<String, Integer> domainStats = emailService.getDomainStatistics(emails);
        
        return ResponseEntity.ok(Map.of(
            "valid", isValid,
            "domainStatistics", domainStats,
            "totalEmails", emails.size()
        ));
    }
}