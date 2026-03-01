package com.vnstock.filtering.service;

import com.vnstock.filtering.config.AppConfig;
import com.vnstock.filtering.domain.model.*;
import com.vnstock.filtering.domain.strategy.*;
import com.vnstock.filtering.infrastructure.vnstock.VnstockDataProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class StockFilteringService {
    
    private static final Logger logger = LoggerFactory.getLogger(StockFilteringService.class);
    
    private final VnstockDataProvider dataProvider;
    private final BottomReversalStrategy bottomReversalStrategy;
    private final HighBreakoutStrategy highBreakoutStrategy;
    private final AppConfig appConfig;
    
    public StockFilteringService(
            VnstockDataProvider dataProvider,
            BottomReversalStrategy bottomReversalStrategy,
            HighBreakoutStrategy highBreakoutStrategy,
            AppConfig appConfig) {
        this.dataProvider = dataProvider;
        this.bottomReversalStrategy = bottomReversalStrategy;
        this.highBreakoutStrategy = highBreakoutStrategy;
        this.appConfig = appConfig;
    }
    
    public FilteringResult filterStocks(FilterConfig config) {
        logger.info("Starting stock filtering with config: {}", config);
        
        List<String> symbols = getSymbolsToProcess(config);
        logger.info("Processing {} symbols in batches of {}", symbols.size(), appConfig.getBatchSize());
        
        ConcurrentSkipListSet<StockResult> bottomReversalResults = new ConcurrentSkipListSet<>();
        ConcurrentSkipListSet<StockResult> highBreakoutResults = new ConcurrentSkipListSet<>();
        
        int batchSize = appConfig.getBatchSize();
        List<List<String>> batches = partition(symbols, batchSize);
        
        ExecutorService executor = Executors.newFixedThreadPool(
            Math.min(batches.size(), Runtime.getRuntime().availableProcessors())
        );
        
        List<Future<?>> futures = new ArrayList<>();
        
        for (List<String> batch : batches) {
            Future<?> future = executor.submit(() -> {
                processBatch(batch, bottomReversalResults, highBreakoutResults);
            });
            futures.add(future);
        }
        
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                logger.error("Batch processing error", e);
            }
        }
        
        executor.shutdown();
        
        logger.info("Filtering complete. Bottom Reversal: {}, High Breakout: {}", 
            bottomReversalResults.size(), highBreakoutResults.size());
        
        return new FilteringResult(
            new ArrayList<>(bottomReversalResults),
            new ArrayList<>(highBreakoutResults),
            LocalDate.now()
        );
    }
    
    private void processBatch(List<String> symbols,
                             ConcurrentSkipListSet<StockResult> bottomReversalResults,
                             ConcurrentSkipListSet<StockResult> highBreakoutResults) {
        LocalDate today = LocalDate.now();
        
        for (String symbol : symbols) {
            try {
                StockData stockData = dataProvider.fetchStockData(symbol, 260);
                
                if (stockData == null) {
                    continue;
                }
                
                if (bottomReversalStrategy.matches(stockData)) {
                    StockResult result = new StockResult(
                        symbol, stockData, StockResult.StrategyType.BOTTOM_REVERSAL, today
                    );
                    bottomReversalResults.add(result);
                }
                
                if (highBreakoutStrategy.matches(stockData)) {
                    StockResult result = new StockResult(
                        symbol, stockData, StockResult.StrategyType.HIGH_BREAKOUT, today
                    );
                    highBreakoutResults.add(result);
                }
                
            } catch (Exception e) {
                logger.error("Error processing symbol: {}", symbol, e);
            }
        }
    }
    
    private List<String> getSymbolsToProcess(FilterConfig config) {
        return switch (config.filterType()) {
            case ALL_SYMBOLS -> dataProvider.getAllSymbols();
            case SYMBOL_LIST -> config.symbols();
            case BY_EXCHANGE -> dataProvider.getSymbolsByExchange(config.exchange());
            case BY_GROUP -> dataProvider.getSymbolsByGroup(config.group());
            case BY_INDUSTRY -> dataProvider.getSymbolsByIndustry(config.industry());
        };
    }
    
    private List<List<String>> partition(List<String> list, int size) {
        List<List<String>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            partitions.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return partitions;
    }
    
    public record FilteringResult(
        List<StockResult> bottomReversalStocks,
        List<StockResult> highBreakoutStocks,
        LocalDate scanDate
    ) {}
}
