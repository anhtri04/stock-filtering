package com.vnstock.filtering.scheduler;

import com.vnstock.filtering.domain.model.FilterConfig;
import com.vnstock.filtering.service.EmailService;
import com.vnstock.filtering.service.StockFilteringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

@Component
public class DailyFilteringJob {
    
    private static final Logger logger = LoggerFactory.getLogger(DailyFilteringJob.class);
    
    private final StockFilteringService filteringService;
    private final EmailService emailService;
    
    public DailyFilteringJob(StockFilteringService filteringService, EmailService emailService) {
        this.filteringService = filteringService;
        this.emailService = emailService;
    }
    
    @Scheduled(cron = "0 0 16 * * MON-FRI")
    public void runDailyFiltering() {
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            logger.info("Skipping scheduled run on weekend: {}", dayOfWeek);
            return;
        }
        
        logger.info("Starting daily scheduled filtering at {}", now);
        
        try {
            var result = filteringService.filterStocks(FilterConfig.allSymbols());
            
            emailService.sendFilteringResults(
                result.bottomReversalStocks(),
                result.highBreakoutStocks()
            );
            
            logger.info("Daily filtering completed successfully");
        } catch (Exception e) {
            logger.error("Daily filtering failed", e);
        }
    }
}
