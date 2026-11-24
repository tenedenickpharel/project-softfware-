package de.ostfalia.application.data.service;

import de.ostfalia.application.data.records.BikeRecord;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Result of considering the next one-minute interval for a ride. */
public record BikeMinuteResult(
        Status status,
        String device,
        Instant start,
        Instant stop,
        List<BikeRecord> measurements) {

    public BikeMinuteResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(device, "device");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(stop, "stop");
        measurements = List.copyOf(measurements);
    }

    public boolean shouldUpdateRide() {
        return status == Status.READY;
    }

    public enum Status {
        READY,
        WAITING_FOR_NEXT_MINUTE,
        NO_TRAINING_DATA
    }
}
