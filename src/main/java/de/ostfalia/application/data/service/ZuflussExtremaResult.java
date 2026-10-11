package de.ostfalia.application.data.service;



import java.math.BigDecimal;
import java.time.Instant;

    public record ZuflussExtremaResult(
            BigDecimal minimum,
            Instant minimumFirstTime,
            Instant minimumLastTime,
            BigDecimal maximum,
            Instant maximumFirstTime,
            Instant maximumLastTime
    ) {
    }


