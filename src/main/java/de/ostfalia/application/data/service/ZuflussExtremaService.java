
package de.ostfalia.application.data.service;

import de.ostfalia.application.data.records.TalsperreRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class ZuflussExtremaService {

    public static ZuflussExtremaResult calculate(
            List<TalsperreRecord> measurements) {

        if (measurements == null || measurements.isEmpty()) {
            return null;
        }

        BigDecimal minimum = null;
        BigDecimal maximum = null;

        Instant minimumFirstTime = null;
        Instant minimumLastTime = null;
        Instant maximumFirstTime = null;
        Instant maximumLastTime = null;

        for (TalsperreRecord record : measurements) {

            if (record == null
                    || record.getValue() == null
                    || record.getTime() == null) {
                continue;
            }

            BigDecimal value = record.getValue();
            Instant time = record.getTime();

            // Minimum berechnen
            if (minimum == null || value.compareTo(minimum) < 0) {
                minimum = value;
                minimumFirstTime = time;
                minimumLastTime = time;

            } else if (value.compareTo(minimum) == 0) {

                if (time.isBefore(minimumFirstTime)) {
                    minimumFirstTime = time;
                }

                if (time.isAfter(minimumLastTime)) {
                    minimumLastTime = time;
                }
            }

            // Maximum berechnen
            if (maximum == null || value.compareTo(maximum) > 0) {
                maximum = value;
                maximumFirstTime = time;
                maximumLastTime = time;

            } else if (value.compareTo(maximum) == 0) {

                if (time.isBefore(maximumFirstTime)) {
                    maximumFirstTime = time;
                }

                if (time.isAfter(maximumLastTime)) {
                    maximumLastTime = time;
                }
            }
        }

        // Keine gueltigen Messwerte vorhanden
        if (minimum == null) {
            return null;
        }

        return new ZuflussExtremaResult(
                minimum,
                minimumFirstTime,
                minimumLastTime,
                maximum,
                maximumFirstTime,
                maximumLastTime
        );
    }
}
