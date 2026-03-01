package com.vnstock.filtering.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OHLCV(
    LocalDate date,
    BigDecimal open,
    BigDecimal high,
    BigDecimal low,
    BigDecimal close,
    Long volume
) {}
