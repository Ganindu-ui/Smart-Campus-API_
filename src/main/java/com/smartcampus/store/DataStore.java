package com.smartcampus.store;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Centralised in-memory data store for the Smart Campus API.
 * Manages all Room, Sensor, and SensorReading data using
 * thread-safe collections (ConcurrentHashMap, CopyOnWriteArrayList).
 *
 * Implemented as a singleton so all resources share the same data.
 */
public class DataStore {

    // Singleton instance
    private static DataStore instance;

    // Thread-safe stores
    private final ConcurrentHashMap<String, Room> rooms;
    private final ConcurrentHashMap<String, Sensor> sensors;
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<SensorReading>> sensorReadings;

    // Auto-incrementing ID counters
    private final AtomicInteger roomIdCounter;
    private final AtomicInteger sensorIdCounter;
    private final AtomicInteger readingIdCounter;

    private DataStore() {
        this.rooms = new ConcurrentHashMap<>();
        this.sensors = new ConcurrentHashMap<>();
        this.sensorReadings = new ConcurrentHashMap<>();

        this.roomIdCounter = new AtomicInteger(104);
        this.sensorIdCounter = new AtomicInteger(5);
        this.readingIdCounter = new AtomicInteger(8);

        seedData();
    }

    /**
     * Returns the singleton instance of DataStore.
     * @return the DataStore instance
     */
    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // =========================================================================
    // SEED DATA
    // =========================================================================

    /**
     * Seeds initial demo data so the API has data to work with immediately.
     */
    private void seedData() {
        // --- Rooms ---
        Room r1 = new Room("R101", "Main Lecture Hall", 200, "Block A, Ground Floor");
        Room r2 = new Room("R102", "Computer Lab 1", 40, "Block B, First Floor");
        Room r3 = new Room("R103", "Library Study Area", 60, "Library, Level 2");
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);

        // --- Sensors ---
        Sensor s1 = new Sensor("S001", "Temperature", "Active", 22.5, "R101");
        Sensor s2 = new Sensor("S002", "Humidity", "Active", 55.0, "R101");
        Sensor s3 = new Sensor("S003", "CO2", "Active", 412.0, "R102");
        Sensor s4 = new Sensor("S004", "Temperature", "Inactive", 0.0, "R103");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);
        sensors.put(s4.getId(), s4);

        // Link sensors to rooms
        r1.addSensorId("S001");
        r1.addSensorId("S002");
        r2.addSensorId("S003");
        r3.addSensorId("S004");

        // --- Sensor Readings ---
        long baseTime = System.currentTimeMillis() / 1000L;

        addReadingInternal("S001", new SensorReading("READ001", "S001", baseTime - 3600, 21.0));
        addReadingInternal("S001", new SensorReading("READ002", "S001", baseTime - 1800, 22.0));
        addReadingInternal("S001", new SensorReading("READ003", "S001", baseTime, 22.5));
        addReadingInternal("S002", new SensorReading("READ004", "S002", baseTime - 3600, 52.0));
        addReadingInternal("S002", new SensorReading("READ005", "S002", baseTime, 55.0));
        addReadingInternal("S003", new SensorReading("READ006", "S003", baseTime - 1800, 400.0));
        addReadingInternal("S003", new SensorReading("READ007", "S003", baseTime, 412.0));
    }

    /** Internal helper for seeding readings. */
    private void addReadingInternal(String sensorId, SensorReading reading) {
        sensorReadings.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>()).add(reading);
    }

    // =========================================================================
    // ROOM OPERATIONS
    // =========================================================================

    /** Returns all rooms. */
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    /** Returns a room by ID, or null if not found. */
    public Room getRoomById(String id) {
        return rooms.get(id);
    }

    /** Checks if a room exists. */
    public boolean roomExists(String id) {
        return rooms.containsKey(id);
    }

    /** Creates a new room with an auto-generated ID. */
    public Room createRoom(Room room) {
        String newId = "R" + roomIdCounter.getAndIncrement();
        room.setId(newId);
        rooms.put(newId, room);
        return room;
    }

    /** Updates an existing room. Returns null if not found. */
    public Room updateRoom(String id, Room room) {
        if (!rooms.containsKey(id)) {
            return null;
        }
        room.setId(id);
        rooms.put(id, room);
        return room;
    }

    /** Deletes a room. Returns true if deleted. */
    public boolean deleteRoom(String id) {
        return rooms.remove(id) != null;
    }

    /** Adds a sensor ID to a room's sensor list. */
    public void addSensorToRoom(String roomId, String sensorId) {
        Room room = rooms.get(roomId);
        if (room != null) {
            room.addSensorId(sensorId);
        }
    }

    /** Removes a sensor ID from a room's sensor list. */
    public void removeSensorFromRoom(String roomId, String sensorId) {
        Room room = rooms.get(roomId);
        if (room != null) {
            room.removeSensorId(sensorId);
        }
    }

    // =========================================================================
    // SENSOR OPERATIONS
    // =========================================================================

    /** Returns all sensors. */
    public List<Sensor> getAllSensors() {
        return new ArrayList<>(sensors.values());
    }

    /** Returns a sensor by ID, or null if not found. */
    public Sensor getSensorById(String id) {
        return sensors.get(id);
    }

    /** Checks if a sensor exists. */
    public boolean sensorExists(String id) {
        return sensors.containsKey(id);
    }

    /** Returns all sensors filtered by type (case-insensitive). */
    public List<Sensor> getSensorsByType(String type) {
        return sensors.values().stream()
                .filter(s -> s.getType() != null && s.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    /** Returns all sensors assigned to a specific room. */
    public List<Sensor> getSensorsByRoomId(String roomId) {
        return sensors.values().stream()
                .filter(s -> roomId.equals(s.getRoomId()))
                .collect(Collectors.toList());
    }

    /** Creates a new sensor with an auto-generated ID. Links to room if roomId set. */
    public Sensor createSensor(Sensor sensor) {
        String newId = "S" + String.format("%03d", sensorIdCounter.getAndIncrement());
        sensor.setId(newId);
        sensors.put(newId, sensor);

        if (sensor.getRoomId() != null && !sensor.getRoomId().isEmpty()) {
            addSensorToRoom(sensor.getRoomId(), newId);
        }
        return sensor;
    }

    /** Updates an existing sensor. Handles room reassignment. Returns null if not found. */
    public Sensor updateSensor(String id, Sensor sensor) {
        Sensor existing = sensors.get(id);
        if (existing == null) {
            return null;
        }

        String oldRoomId = existing.getRoomId();
        String newRoomId = sensor.getRoomId();

        // Handle room change
        if (oldRoomId != null && !oldRoomId.equals(newRoomId)) {
            removeSensorFromRoom(oldRoomId, id);
        }
        if (newRoomId != null && !newRoomId.equals(oldRoomId)) {
            addSensorToRoom(newRoomId, id);
        }

        sensor.setId(id);
        sensors.put(id, sensor);
        return sensor;
    }

    /** Deletes a sensor and removes it from its room. Returns true if deleted. */
    public boolean deleteSensor(String id) {
        Sensor sensor = sensors.remove(id);
        if (sensor != null) {
            if (sensor.getRoomId() != null) {
                removeSensorFromRoom(sensor.getRoomId(), id);
            }
            return true;
        }
        return false;
    }

    /** Updates the current value of a sensor. */
    public void updateSensorCurrentValue(String sensorId, double value) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor != null) {
            sensor.setCurrentValue(value);
        }
    }

    // =========================================================================
    // SENSOR READING OPERATIONS
    // =========================================================================

    /** Returns all readings for a specific sensor. */
    public List<SensorReading> getReadingsForSensor(String sensorId) {
        CopyOnWriteArrayList<SensorReading> readings = sensorReadings.get(sensorId);
        return readings != null ? new ArrayList<>(readings) : new ArrayList<>();
    }

    /** Creates a new reading for a sensor. Updates the sensor's currentValue. */
    public SensorReading createReading(String sensorId, SensorReading reading) {
        String newId = "READ" + String.format("%03d", readingIdCounter.getAndIncrement());
        reading.setId(newId);
        reading.setSensorId(sensorId);

        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis() / 1000L);
        }

        sensorReadings.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>()).add(reading);
        updateSensorCurrentValue(sensorId, reading.getValue());

        return reading;
    }

    /** Returns all readings across all sensors. */
    public List<SensorReading> getAllReadings() {
        return sensorReadings.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    /** Deletes all readings for a sensor. */
    public void deleteReadingsForSensor(String sensorId) {
        sensorReadings.remove(sensorId);
    }
}
