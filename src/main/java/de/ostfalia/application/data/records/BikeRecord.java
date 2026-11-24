package de.ostfalia.application.data.records;

import com.influxdb.annotations.Column;
import com.influxdb.annotations.Measurement;

import java.time.Instant;

/** A raw one-second pulses measurement from an indoor training bike. */
@Measurement(name = "bike_data")
public class BikeRecord {
    @Column(name = "value")
    private Long pulses;

    @Column(timestamp = true)
    private Instant time;

    @Column(name = "device")
    private String device;

    public BikeRecord() {
    }

    public BikeRecord(String device, Instant time, Long pulses) {
        this.device = device;
        this.time = time;
        this.pulses = pulses;
    }

    public Long getPulses() {
        return pulses;
    }

    public void setPulses(Long pulses) {
        this.pulses = pulses;
    }

    public Instant getTime() {
        return time;
    }

    public void setTime(Instant time) {
        this.time = time;
    }

    public String getDevice() {
        return device;
    }

    public void setDevice(String device) {
        this.device = device;
    }
}
