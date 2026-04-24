package com.smartcampus.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a physical room on the smart campus.
 * Each room can contain multiple sensors.
 */
public class Room {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("capacity")
    private int capacity;

    @JsonProperty("location")
    private String location;

    @JsonProperty("sensorIds")
    private List<String> sensorIds;

    // Default no-arg constructor required by Jackson
    public Room() {
        this.sensorIds = new ArrayList<>();
    }

    public Room(String id, String name, int capacity, String location) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.location = location;
        this.sensorIds = new ArrayList<>();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<String> getSensorIds() {
        return sensorIds;
    }

    public void setSensorIds(List<String> sensorIds) {
        this.sensorIds = sensorIds;
    }

    /**
     * Adds a sensor ID to this room's sensor list.
     * @param sensorId the ID of the sensor to add
     */
    public void addSensorId(String sensorId) {
        if (!this.sensorIds.contains(sensorId)) {
            this.sensorIds.add(sensorId);
        }
    }

    /**
     * Removes a sensor ID from this room's sensor list.
     * @param sensorId the ID of the sensor to remove
     */
    public void removeSensorId(String sensorId) {
        this.sensorIds.remove(sensorId);
    }

    @Override
    public String toString() {
        return "Room{id='" + id + "', name='" + name + "', capacity=" + capacity
                + ", location='" + location + "', sensorIds=" + sensorIds + "}";
    }
}
