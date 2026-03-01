package com.vnstock.filtering.controller;

import com.vnstock.filtering.domain.model.FilterConfig;
import com.vnstock.filtering.service.EmailService;
import com.vnstock.filtering.service.StockFilteringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filter")
public class FilteringController {
    
    private static final Logger logger = LoggerFactory.getLogger(FilteringController.class);
    
    private final StockFilteringService filteringService;
    private final EmailService emailService;
    
    public FilteringController(StockFilteringService filteringService, EmailService emailService) {
        this.filteringService = filteringService;
        this.emailService = emailService;
    }
    
    @PostMapping("/all")
    public ResponseEntity<FilteringResponse> filterAll() {
        logger.info("Manual filtering triggered for all symbols");
        var result = filteringService.filterStocks(FilterConfig.allSymbols());
        
        return ResponseEntity.ok(new FilteringResponse(
            "success",
            result.bottomReversalStocks().size(),
            result.highBreakoutStocks().size()
        ));
    }
    
    @PostMapping("/symbols")
    public ResponseEntity<FilteringResponse> filterSymbols(@RequestBody List<String> symbols) {
        logger.info("Manual filtering triggered for symbols: {}", symbols);
        var result = filteringService.filterStocks(FilterConfig.symbolList(symbols));
        
        return ResponseEntity.ok(new FilteringResponse(
            "success",
            result.bottomReversalStocks().size(),
            result.highBreakoutStocks().size()
        ));
    }
    
    @PostMapping("/exchange/{exchange}")
    public ResponseEntity<FilteringResponse> filterByExchange(@PathVariable String exchange) {
        logger.info("Manual filtering triggered for exchange: {}", exchange);
        var result = filteringService.filterStocks(FilterConfig.byExchange(exchange));
        
        return ResponseEntity.ok(new FilteringResponse(
            "success",
            result.bottomReversalStocks().size(),
            result.highBreakoutStocks().size()
        ));
    }
    
    @PostMapping("/group/{group}")
    public ResponseEntity<FilteringResponse> filterByGroup(@PathVariable String group) {
        logger.info("Manual filtering triggered for group: {}", group);
        var result = filteringService.filterStocks(FilterConfig.byGroup(group));
        
        return ResponseEntity.ok(new FilteringResponse(
            "success",
            result.bottomReversalStocks().size(),
            result.highBreakoutStocks().size()
        ));
    }
    
    @PostMapping("/run-and-email")
    public ResponseEntity<FilteringResponse> runAndEmail() {
        logger.info("Manual filtering with email triggered");
        var result = filteringService.filterStocks(FilterConfig.allSymbols());
        
        emailService.sendFilteringResults(
            result.bottomReversalStocks(),
            result.highBreakoutStocks()
        );
        
        return ResponseEntity.ok(new FilteringResponse(
            "success",
            result.bottomReversalStocks().size(),
            result.highBreakoutStocks().size()
        ));
    }
    
    public record FilteringResponse(String status, int bottomReversalCount, int highBreakoutCount) {}
}
