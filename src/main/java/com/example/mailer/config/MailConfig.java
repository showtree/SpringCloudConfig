package com.example.mailer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class MailConfig {
    
    @Bean
    public Map<String, JavaMailSender> mailSenders(MailerProperties mailerProperties) {
        Map<String, JavaMailSender> senders = new ConcurrentHashMap<>();
        
        if (mailerProperties.getDomains() != null) {
            mailerProperties.getDomains().forEach((domain, config) -> {
                JavaMailSenderImpl sender = new JavaMailSenderImpl();
                sender.setHost(config.getHost());
                sender.setPort(config.getPort());
                sender.setUsername(config.getUsername());
                sender.setPassword(config.getPassword());
                sender.setProtocol(config.getProtocol());
                
                Properties props = new Properties();
                props.put("mail.smtp.auth", config.isAuth());
                props.put("mail.smtp.starttls.enable", config.isStarttls());
                props.put("mail.smtp.connectiontimeout", 5000);
                props.put("mail.smtp.timeout", 5000);
                props.put("mail.smtp.writetimeout", 5000);
                props.put("mail.smtp.ssl.trust", config.getHost());
                
                sender.setJavaMailProperties(props);
                senders.put(domain, sender);
            });
        }
        
        return senders;
    }
}