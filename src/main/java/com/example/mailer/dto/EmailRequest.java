package com.example.mailer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class EmailRequest {
    
    @NotBlank
    private String subject;
    
    @NotBlank
    private String textContent;
    
    private String htmlContent;
    
    @NotBlank
    private String fromDomain;
    
    @Email
    private String fromEmail;
    
    private String fromName;
    
    private String replyTo;
    
    @NotNull
    private List<String> recipients;
    
    private boolean scheduleLater = false;
    
    private String scheduledAt; // ISO datetime string
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getTextContent() { return textContent; }
    public void setTextContent(String textContent) { this.textContent = textContent; }
    
    public String getHtmlContent() { return htmlContent; }
    public void setHtmlContent(String htmlContent) { this.htmlContent = htmlContent; }
    
    public String getFromDomain() { return fromDomain; }
    public void setFromDomain(String fromDomain) { this.fromDomain = fromDomain; }
    
    public String getFromEmail() { return fromEmail; }
    public void setFromEmail(String fromEmail) { this.fromEmail = fromEmail; }
    
    public String getFromName() { return fromName; }
    public void setFromName(String fromName) { this.fromName = fromName; }
    
    public String getReplyTo() { return replyTo; }
    public void setReplyTo(String replyTo) { this.replyTo = replyTo; }
    
    public List<String> getRecipients() { return recipients; }
    public void setRecipients(List<String> recipients) { this.recipients = recipients; }
    
    public boolean isScheduleLater() { return scheduleLater; }
    public void setScheduleLater(boolean scheduleLater) { this.scheduleLater = scheduleLater; }
    
    public String getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(String scheduledAt) { this.scheduledAt = scheduledAt; }
}