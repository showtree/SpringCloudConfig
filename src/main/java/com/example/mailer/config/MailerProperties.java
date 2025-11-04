package com.example.mailer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "mailer")
@Validated
public class MailerProperties {
    
    @Valid
    private Map<String, DomainConfig> domains;
    
    @Valid
    private SpamProtection spamProtection = new SpamProtection();
    
    @Valid
    private RateLimit rateLimit = new RateLimit();
    
    public static class DomainConfig {
        @NotEmpty
        private String host;
        
        @NotEmpty
        private String username;
        
        @NotEmpty
        private String password;
        
        private int port = 587;
        
        private String protocol = "smtp";
        
        private boolean auth = true;
        
        private boolean starttls = true;
        
        private String fromName;
        
        private String replyTo;
        
        private String spfRecord;
        
        private String dkimSelector;
        
        private String dkimPrivateKey;
        
        private String dmarcRecord;
        
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        
        public String getProtocol() { return protocol; }
        public void setProtocol(String protocol) { this.protocol = protocol; }
        
        public boolean isAuth() { return auth; }
        public void setAuth(boolean auth) { this.auth = auth; }
        
        public boolean isStarttls() { return starttls; }
        public void setStarttls(boolean starttls) { this.starttls = starttls; }
        
        public String getFromName() { return fromName; }
        public void setFromName(String fromName) { this.fromName = fromName; }
        
        public String getReplyTo() { return replyTo; }
        public void setReplyTo(String replyTo) { this.replyTo = replyTo; }
        
        public String getSpfRecord() { return spfRecord; }
        public void setSpfRecord(String spfRecord) { this.spfRecord = spfRecord; }
        
        public String getDkimSelector() { return dkimSelector; }
        public void setDkimSelector(String dkimSelector) { this.dkimSelector = dkimSelector; }
        
        public String getDkimPrivateKey() { return dkimPrivateKey; }
        public void setDkimPrivateKey(String dkimPrivateKey) { this.dkimPrivateKey = dkimPrivateKey; }
        
        public String getDmarcRecord() { return dmarcRecord; }
        public void setDmarcRecord(String dmarcRecord) { this.dmarcRecord = dmarcRecord; }
    }
    
    public static class SpamProtection {
        private boolean enableSpfCheck = true;
        private boolean enableDkimSign = true;
        private boolean enableDmarcCheck = true;
        private int maxRecipientsPerEmail = 50;
        private int minDelayBetweenEmails = 1000; // milliseconds
        private String unsubscribeHeader = "List-Unsubscribe";
        
        public boolean isEnableSpfCheck() { return enableSpfCheck; }
        public void setEnableSpfCheck(boolean enableSpfCheck) { this.enableSpfCheck = enableSpfCheck; }
        
        public boolean isEnableDkimSign() { return enableDkimSign; }
        public void setEnableDkimSign(boolean enableDkimSign) { this.enableDkimSign = enableDkimSign; }
        
        public boolean isEnableDmarcCheck() { return enableDmarcCheck; }
        public void setEnableDmarcCheck(boolean enableDmarcCheck) { this.enableDmarcCheck = enableDmarcCheck; }
        
        public int getMaxRecipientsPerEmail() { return maxRecipientsPerEmail; }
        public void setMaxRecipientsPerEmail(int maxRecipientsPerEmail) { this.maxRecipientsPerEmail = maxRecipientsPerEmail; }
        
        public int getMinDelayBetweenEmails() { return minDelayBetweenEmails; }
        public void setMinDelayBetweenEmails(int minDelayBetweenEmails) { this.minDelayBetweenEmails = minDelayBetweenEmails; }
        
        public String getUnsubscribeHeader() { return unsubscribeHeader; }
        public void setUnsubscribeHeader(String unsubscribeHeader) { this.unsubscribeHeader = unsubscribeHeader; }
    }
    
    public static class RateLimit {
        private int emailsPerMinute = 60;
        private int emailsPerHour = 1000;
        private int emailsPerDay = 10000;
        
        public int getEmailsPerMinute() { return emailsPerMinute; }
        public void setEmailsPerMinute(int emailsPerMinute) { this.emailsPerMinute = emailsPerMinute; }
        
        public int getEmailsPerHour() { return emailsPerHour; }
        public void setEmailsPerHour(int emailsPerHour) { this.emailsPerHour = emailsPerHour; }
        
        public int getEmailsPerDay() { return emailsPerDay; }
        public void setEmailsPerDay(int emailsPerDay) { this.emailsPerDay = emailsPerDay; }
    }
    
    public Map<String, DomainConfig> getDomains() { return domains; }
    public void setDomains(Map<String, DomainConfig> domains) { this.domains = domains; }
    
    public SpamProtection getSpamProtection() { return spamProtection; }
    public void setSpamProtection(SpamProtection spamProtection) { this.spamProtection = spamProtection; }
    
    public RateLimit getRateLimit() { return rateLimit; }
    public void setRateLimit(RateLimit rateLimit) { this.rateLimit = rateLimit; }
}