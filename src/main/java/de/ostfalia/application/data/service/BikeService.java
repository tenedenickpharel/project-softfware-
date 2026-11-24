package de.ostfalia.application.data.service;

import de.ostfalia.application.data.querybuilder.BikeQuery;
import de.ostfalia.application.data.records.BikeRecord;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Provides raw training samples and one-minute windows for a virtual ride. */
public class BikeService {
    private static final long SECONDS_PER_MINUTE = 60;

    private final BikeQuery bikeQuery;
    private final Clock clock;

    public BikeService() {
        this(new BikeQuery(), Clock.systemUTC());
    }

    public BikeService(BikeQuery bikeQuery) {
        this(bikeQuery, Clock.systemUTC());
    }

    public BikeService(BikeQuery bikeQuery, Clock clock) {
        this.bikeQuery = Objects.requireNonNull(bikeQuery, "bikeQuery");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Reads the raw samples exactly as returned from InfluxDB. */
    public List<BikeRecord> readMeasurements(String device, Instant start, Instant stop) {
        return bikeQuery.create(device, start, stop);
    }

    /**
     * Returns 60 one-second records. Missing timestamps and null pulse values are
     * represented as zero, as allowed by the Serie 2 specification.
     */
    public List<BikeRecord> readMinute(String device, Instant requestedStart) {
        Objects.requireNonNull(requestedStart, "requestedStart");
        Instant start = requestedStart.truncatedTo(ChronoUnit.SECONDS);
        Instant stop = start.plusSeconds(SECONDS_PER_MINUTE);
        List<BikeRecord> source = readMeasurements(device, start, stop);

        Map<Instant, Long> pulsesBySecond = new HashMap<>();
        for (BikeRecord reading : source) {
            if (reading == null || reading.getTime() == null) {
                continue;
            }
            Instant second = reading.getTime().truncatedTo(ChronoUnit.SECONDS);
            if (second.isBefore(start) || !second.isBefore(stop)) {
                continue;
            }
            long pulses = reading.getPulses() == null ? 0L : reading.getPulses();
            pulsesBySecond.merge(second, pulses, Long::sum);
        }

        List<BikeRecord> completeMinute = new ArrayList<>((int) SECONDS_PER_MINUTE);
        for (long offset = 0; offset < SECONDS_PER_MINUTE; offset++) {
            Instant second = start.plusSeconds(offset);
            completeMinute.add(new BikeRecord(device, second, pulsesBySecond.getOrDefault(second, 0L)));
        }
        return List.copyOf(completeMinute);
    }

    /**
     * Reads the next minute. For a ride started with "now", no database request
     * is made until a full minute has elapsed since the previous interval ended.
     * For a fixed start time, an all-zero next minute is ignored.
     */
    public BikeMinuteResult readNextMinute(
            String device,
            Instant nextIntervalStart,
            Instant previousIntervalEnd,
            boolean startWasNow) {
        BikeQuery.validateDevice(device);
        Objects.requireNonNull(nextIntervalStart, "nextIntervalStart");
        Instant start = nextIntervalStart.truncatedTo(ChronoUnit.SECONDS);
        Instant stop = start.plusSeconds(SECONDS_PER_MINUTE);

        if (startWasNow) {
            Objects.requireNonNull(previousIntervalEnd, "previousIntervalEnd");
            Instant nextMinuteAvailableAt = previousIntervalEnd.plus(Duration.ofSeconds(SECONDS_PER_MINUTE));
            if (clock.instant().isBefore(nextMinuteAvailableAt)) {
                return new BikeMinuteResult(
                        BikeMinuteResult.Status.WAITING_FOR_NEXT_MINUTE,
                        device,
                        start,
                        stop,
                        List.of());
            }
        }

        List<BikeRecord> minute = readMinute(device, start);
        boolean allZero = minute.stream().allMatch(record -> record.getPulses() == null || record.getPulses() == 0L);
        if (!startWasNow && allZero) {
            return new BikeMinuteResult(
                    BikeMinuteResult.Status.NO_TRAINING_DATA,
                    device,
                    start,
                    stop,
                    minute);
        }
        return new BikeMinuteResult(BikeMinuteResult.Status.READY, device, start, stop, minute);
    }
}
