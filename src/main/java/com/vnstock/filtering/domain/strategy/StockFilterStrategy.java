package com.vnstock.filtering.domain.strategy;

import com.vnstock.filtering.domain.model.StockData;

public interface StockFilterStrategy {
    boolean matches(StockData stockData);
    String getStrategyName();
}
