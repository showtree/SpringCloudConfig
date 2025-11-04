package com.example.mailer.controller;

import com.example.mailer.dto.EmailRequest;
import com.example.mailer.model.EmailCampaign;
import com.example.mailer.service.CampaignService;
import com.example.mailer.service.EmailRequestMapper;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
@CrossOrigin(origins = "*")
public class EmailController {
    
    @Autowired
    private CampaignService campaignService;
    
    @Autowired
    private EmailRequestMapper mapper;
    
    @PostMapping("/send")
    public ResponseEntity<EmailCampaign> sendEmail(@Valid @RequestBody EmailRequest request) {
        EmailCampaign campaign = mapper.toCampaign(request);
        EmailCampaign savedCampaign = campaignService.createCampaign(campaign);
        
        if (!request.isScheduleLater()) {
            campaignService.sendCampaign(savedCampaign.getId());
        }
        
        return ResponseEntity.ok(savedCampaign);
    }
}