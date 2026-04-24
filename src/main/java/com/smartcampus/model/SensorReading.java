package com.smartcampus.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single sensor reading / data point.
 * Each reading is associated with a sensor and records the value at a specific time.
 */
public class SensorReading {

    @JsonProperty("id")
    private String id;

    @JsonProperty("sensorId")
    private String sensorId;

    @JsonProperty("timestamp")
    private long timestamp;

    @JsonProperty("value")
    private double value;

    // Default no-arg constructor required by Jackson
    public SensorReading() {
    }

    public SensorReading(String id, String sensorId, long timestamp, double value) {
        this.id = id;
        this.sensorId = sensorId;
        this.timestamp = timestamp;
        this.value = value;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "SensorReading{id='" + id + "', sensorId='" + sensorId
                + "', timestamp=" + timestamp + ", value=" + value + "}";
    }
}
