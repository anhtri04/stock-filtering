package com.vnstock.filtering.infrastructure.vnstock;

import com.vnstock.filtering.domain.model.OHLCV;
import com.vnstock.filtering.domain.model.StockData;
import com.vnstock.filtering.domain.model.MovingAverages;
import com.vnstock.kbs.VnstockKbsClient;
import com.vnstock.kbs.model.HistoricalPrice;
import com.vnstock.kbs.model.StockSymbol;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class VnstockDataProvider {
    
    private final VnstockKbsClient client;
    
    public VnstockDataProvider(VnstockKbsClient client) {
        this.client = client;
    }
    
    public List<String> getAllSymbols() {
        List<StockSymbol> symbols = client.listing().getAllSymbols();
        return symbols.stream()
            .map(StockSymbol::symbol)
            .toList();
    }
    
    public List<String> getSymbolsByExchange(String exchange) {
        return client.listing().getSymbolsByExchange(exchange);
    }
    
    public List<String> getSymbolsByGroup(String group) {
        return client.listing().getSymbolsByGroup(group);
    }
    
    public List<String> getSymbolsByIndustry(String industry) {
        return client.listing().getAllSymbols().stream()
            .filter(s -> industry.equalsIgnoreCase(s.industry()))
            .map(StockSymbol::symbol)
            .toList();
    }
    
    public StockData fetchStockData(String symbol, int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days + 250);
        
        try {
            List<HistoricalPrice> history = client.quote(symbol)
                .getHistory(start, end, "1d");
            
            if (history.size() < days) {
                return null;
            }
            
            List<OHLCV> ohlcvList = history.stream()
                .map(h -> new OHLCV(
                    h.time(),
                    BigDecimal.valueOf(h.open()),
                    BigDecimal.valueOf(h.high()),
                    BigDecimal.valueOf(h.low()),
                    BigDecimal.valueOf(h.close()),
                    h.volume()
                ))
                .toList();
            
            MovingAverages mas = calculateMovingAverages(ohlcvList);
            
            return new StockData(symbol, ohlcvList, mas);
        } catch (Exception e) {
            return null;
        }
    }
    
    private MovingAverages calculateMovingAverages(List<OHLCV> history) {
        BigDecimal ma10 = calculateMA(history, 10);
        BigDecimal ma20 = calculateMA(history, 20);
        BigDecimal ma50 = calculateMA(history, 50);
        BigDecimal ma200 = calculateMA(history, 200);
        
        return new MovingAverages(ma10, ma20, ma50, ma200);
    }
    
    private BigDecimal calculateMA(List<OHLCV> history, int period) {
        if (history.size() < period) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = history.size() - period; i < history.size(); i++) {
            sum = sum.add(history.get(i).close());
        }
        
        return sum.divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
    }
}
