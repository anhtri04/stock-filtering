package com.vnstock.filtering.domain.model;

import java.util.List;

public record StockData(
    String symbol,
    List<OHLCV> history,
    MovingAverages movingAverages
) {
    public OHLCV getToday() {
        return history.get(history.size() - 1);
    }
    
    public OHLCV getYesterday() {
        return history.get(history.size() - 2);
    }
    
    public OHLCV getDayBeforeYesterday() {
        return history.get(history.size() - 3);
    }
    
    public boolean hasMinimumDays(int days) {
        return history.size() >= days;
    }
}
