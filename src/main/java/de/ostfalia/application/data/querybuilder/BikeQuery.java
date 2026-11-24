package de.ostfalia.application.data.querybuilder;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import de.ostfalia.application.data.records.BikeRecord;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Reads raw pulses samples without window aggregation. */
public class BikeQuery {
    private static final String BUCKET = "Ergometer";
    private static final Set<String> DEVICES = Set.of("Bike L", "Bike M", "Bike R");

    private final InfluxDBClient influxDBClient;

    /** Reuses the InfluxDB client already created through InfluxDBConnector. */
    public BikeQuery() {
        this(de.ostfalia.application.data.querybuilder.TalsperreQuery.influxDBClient);
    }

    public BikeQuery(InfluxDBClient influxDBClient) {
        this.influxDBClient = Objects.requireNonNull(influxDBClient, "influxDBClient");
    }

    /**
     * Reads pulses for one physical bike in the half-open interval [start, stop).
     * No aggregateWindow is used because the values are summed by the distance formula.
     */
    public List<BikeRecord> create(String device, Instant start, Instant stop) {
        validateDevice(device);
        validateInterval(start, stop);

        String flux = """
                from(bucket: "%s")
                  |> range(start: %s, stop: %s)
                  |> filter(fn: (r) => r["_measurement"] == "bike_data")
                  |> filter(fn: (r) => r["_field"] == "pulses")
                  |> filter(fn: (r) => r["device"] == "%s")
                  |> yield(name: "raw")
                """.formatted(BUCKET, start, stop, device);

        QueryApi queryApi = influxDBClient.getQueryApi();
        return queryApi.query(flux, BikeRecord.class);
    }

    public static void validateDevice(String device) {
        Objects.requireNonNull(device, "device");
        if (!DEVICES.contains(device)) {
            throw new IllegalArgumentException("Unknown training bike: " + device);
        }
    }

    private static void validateInterval(Instant start, Instant stop) {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(stop, "stop");
        if (!start.isBefore(stop)) {
            throw new IllegalArgumentException("start must be before stop");
        }
    }
}
