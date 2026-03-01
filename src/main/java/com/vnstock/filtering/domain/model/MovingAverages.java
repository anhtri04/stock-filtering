package com.vnstock.filtering.domain.model;

import java.math.BigDecimal;

public record MovingAverages(
    BigDecimal ma10,
    BigDecimal ma20,
    BigDecimal ma50,
    BigDecimal ma200
) {
    public boolean isStackedDownward() {
        return ma10.compareTo(ma20) <= 0 && 
               ma20.compareTo(ma50) <= 0 && 
               ma50.compareTo(ma200) <= 0;
    }
    
    public boolean isStackedUpward() {
        return ma10.compareTo(ma20) >= 0 && 
               ma20.compareTo(ma50) >= 0 && 
               ma50.compareTo(ma200) >= 0;
    }
}
