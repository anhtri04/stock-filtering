package com.vnstock.filtering.domain.strategy;

import com.vnstock.filtering.domain.model.OHLCV;
import com.vnstock.filtering.domain.model.StockData;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class BottomReversalStrategy implements StockFilterStrategy {
    
    @Override
    public boolean matches(StockData stockData) {
        if (!stockData.hasMinimumDays(3)) {
            return false;
        }
        
        OHLCV today = stockData.getToday();
        OHLCV yesterday = stockData.getYesterday();
        
        if (today.close().compareTo(today.open()) <= 0) {
            return false;
        }
        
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
        
        if (yesterday.close().compareTo(ma.ma10()) >= 0 ||
            yesterday.close().compareTo(ma.ma20()) >= 0 ||
            yesterday.close().compareTo(ma.ma50()) >= 0 ||
            yesterday.close().compareTo(ma.ma200()) >= 0) {
            return false;
        }
        
        return ma.isStackedDownward();
    }
    
    @Override
    public String getStrategyName() {
        return "Bottom Reversal (V-Shape)";
    }
}
