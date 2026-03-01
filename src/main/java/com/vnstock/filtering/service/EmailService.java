package com.vnstock.filtering.service;

import com.vnstock.filtering.config.AppConfig;
import com.vnstock.filtering.domain.model.StockResult;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;

@Service
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final AppConfig appConfig;
    
    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine, AppConfig appConfig) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.appConfig = appConfig;
    }
    
    @Async
    public void sendFilteringResults(List<StockResult> bottomReversalStocks,
                                      List<StockResult> highBreakoutStocks) {
        // Skip email if not configured (for testing)
        if (appConfig.getEmailRecipient() == null || appConfig.getEmailRecipient().isEmpty() ||
            appConfig.getEmailRecipient().contains("example.com")) {
            logger.warn("Email skipped: No valid recipient configured. Filtering completed with {} bottom reversal and {} high breakout stocks",
                bottomReversalStocks.size(), highBreakoutStocks.size());
            return;
        }
        
        try {
            Context context = new Context();
            context.setVariable("scanDate", java.time.LocalDate.now());
            context.setVariable("bottomReversalStocks", bottomReversalStocks);
            context.setVariable("highBreakoutStocks", highBreakoutStocks);
            context.setVariable("baseUrl", "http://localhost:8080");
            
            String htmlContent = templateEngine.process("email/filtering-results", context);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(appConfig.getEmailFrom());
            helper.setTo(appConfig.getEmailRecipient());
            helper.setSubject("Stock Filtering Results - " + java.time.LocalDate.now());
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            logger.info("Email sent successfully to {}", appConfig.getEmailRecipient());
        } catch (MessagingException e) {
            logger.error("Failed to send email. Filtering completed with {} bottom reversal and {} high breakout stocks",
                bottomReversalStocks.size(), highBreakoutStocks.size(), e);
        }
    }
}
