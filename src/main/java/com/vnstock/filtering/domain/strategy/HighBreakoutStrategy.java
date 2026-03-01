package com.vnstock.filtering.domain.strategy;

import com.vnstock.filtering.domain.model.OHLCV;
import com.vnstock.filtering.domain.model.StockData;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class HighBreakoutStrategy implements StockFilterStrategy {
    
    @Override
    public boolean matches(StockData stockData) {
        if (!stockData.hasMinimumDays(252)) {
            return false;
        }
        
        OHLCV today = stockData.getToday();
        OHLCV yesterday = stockData.getYesterday();
        
        BigDecimal range = today.high().subtract(today.low());
        if (range.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }
        BigDecimal positionInRange = today.close().subtract(today.low());
        BigDecimal percentage = positionInRange.multiply(BigDecimal.valueOf(100))
            .divide(range, 4, RoundingMode.HALF_UP);
        if (percentage.compareTo(BigDecimal.valueOf(90)) < 0) {
            return false;
        }
        
        BigDecimal week52High = calculate52WeekHigh(stockData);
        if (today.close().compareTo(week52High) < 0) {
            return false;
        }
        
        var ma = stockData.movingAverages();
        if (today.close().compareTo(ma.ma10()) <= 0 || 
            today.close().compareTo(ma.ma20()) <= 0) {
            return false;
        }
        
        OHLCV dayBeforeYesterday = stockData.getDayBeforeYesterday();
        if (today.volume() <= yesterday.volume() || 
            today.volume() <= dayBeforeYesterday.volume()) {
            return false;
        }
        
        if (yesterday.close().compareTo(yesterday.open()) >= 0) {
            return false;
        }
        
        return ma.isStackedUpward();
    }
    
    private BigDecimal calculate52WeekHigh(StockData stockData) {
        int startIndex = Math.max(0, stockData.history().size() - 252);
        BigDecimal max = stockData.history().get(startIndex).high();
        
        for (int i = startIndex + 1; i < stockData.history().size() - 1; i++) {
            BigDecimal high = stockData.history().get(i).high();
            if (high.compareTo(max) > 0) {
                max = high;
            }
        }
        
        return max;
    }
    
    @Override
    public String getStrategyName() {
        return "52-Week High Breakout";
    }
}
