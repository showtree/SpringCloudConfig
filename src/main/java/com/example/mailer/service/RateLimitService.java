package com.example.mailer.service;

import com.example.mailer.config.MailerProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimitService {
    
    @Autowired
    private MailerProperties mailerProperties;
    
    private final ConcurrentHashMap<String, DomainRateLimit> rateLimits = new ConcurrentHashMap<>();
    
    public boolean canSendEmail(String domain, int emailCount) {
        DomainRateLimit limit = rateLimits.computeIfAbsent(domain, k -> new DomainRateLimit());
        
        return limit.checkAndUpdate(emailCount, mailerProperties.getRateLimit());
    }
    
    public void resetRateLimits() {
        rateLimits.clear();
    }
    
    private static class DomainRateLimit {
        private AtomicInteger minuteCount = new AtomicInteger(0);
        private AtomicInteger hourCount = new AtomicInteger(0);
        private AtomicInteger dayCount = new AtomicInteger(0);
        private LocalDateTime minuteReset = LocalDateTime.now();
        private LocalDateTime hourReset = LocalDateTime.now();
        private LocalDateTime dayReset = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        
        public boolean checkAndUpdate(int emailCount, MailerProperties.RateLimit rateLimit) {
            LocalDateTime now = LocalDateTime.now();
            
            if (ChronoUnit.MINUTES.between(minuteReset, now) >= 1) {
                minuteCount.set(0);
                minuteReset = now;
            }
            
            if (ChronoUnit.HOURS.between(hourReset, now) >= 1) {
                hourCount.set(0);
                hourReset = now;
            }
            
            if (ChronoUnit.DAYS.between(dayReset, now) >= 1) {
                dayCount.set(0);
                dayReset = now.withHour(0).withMinute(0).withSecond(0);
            }
            
            if (minuteCount.get() + emailCount > rateLimit.getEmailsPerMinute()) {
                return false;
            }
            
            if (hourCount.get() + emailCount > rateLimit.getEmailsPerHour()) {
                return false;
            }
            
            if (dayCount.get() + emailCount > rateLimit.getEmailsPerDay()) {
                return false;
            }
            
            minuteCount.addAndGet(emailCount);
            hourCount.addAndGet(emailCount);
            dayCount.addAndGet(emailCount);
            
            return true;
        }
    }
}