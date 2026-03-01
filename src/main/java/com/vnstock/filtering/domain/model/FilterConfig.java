package com.vnstock.filtering.domain.model;

import java.util.List;

public record FilterConfig(
    FilterType filterType,
    List<String> symbols,
    String exchange,
    String group,
    String industry
) {
    public enum FilterType {
        ALL_SYMBOLS,
        SYMBOL_LIST,
        BY_EXCHANGE,
        BY_GROUP,
        BY_INDUSTRY
    }
    
    public static FilterConfig allSymbols() {
        return new FilterConfig(FilterType.ALL_SYMBOLS, null, null, null, null);
    }
    
    public static FilterConfig symbolList(List<String> symbols) {
        return new FilterConfig(FilterType.SYMBOL_LIST, symbols, null, null, null);
    }
    
    public static FilterConfig byExchange(String exchange) {
        return new FilterConfig(FilterType.BY_EXCHANGE, null, exchange, null, null);
    }
    
    public static FilterConfig byGroup(String group) {
        return new FilterConfig(FilterType.BY_GROUP, null, null, group, null);
    }
    
    public static FilterConfig byIndustry(String industry) {
        return new FilterConfig(FilterType.BY_INDUSTRY, null, null, null, industry);
    }
}
