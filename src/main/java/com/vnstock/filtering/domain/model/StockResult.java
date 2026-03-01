package com.vnstock.filtering.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StockResult implements Comparable<StockResult> {
    private final String symbol;
    private final StockData stockData;
    private final StrategyType strategyType;
    private final LocalDate matchDate;
    private final BigDecimal totalVolume3Days;
    
    public enum StrategyType {
        BOTTOM_REVERSAL,
        HIGH_BREAKOUT
    }
    
    public StockResult(String symbol, StockData stockData, StrategyType strategyType, LocalDate matchDate) {
        this.symbol = symbol;
        this.stockData = stockData;
        this.strategyType = strategyType;
        this.matchDate = matchDate;
        this.totalVolume3Days = calculateTotalVolume3Days();
    }
    
    private BigDecimal calculateTotalVolume3Days() {
        int size = stockData.history().size();
        if (size < 3) return BigDecimal.ZERO;
        
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = size - 3; i < size; i++) {
            sum = sum.add(BigDecimal.valueOf(stockData.history().get(i).volume()));
        }
        return sum;
    }
    
    @Override
    public int compareTo(StockResult other) {
        return other.totalVolume3Days.compareTo(this.totalVolume3Days);
    }
    
    public String getSymbol() { return symbol; }
    public StockData getStockData() { return stockData; }
    public StrategyType getStrategyType() { return strategyType; }
    public LocalDate getMatchDate() { return matchDate; }
    public BigDecimal getTotalVolume3Days() { return totalVolume3Days; }
}
