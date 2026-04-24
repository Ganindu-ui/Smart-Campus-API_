package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.List;

/**
 * JAX-RS Resource for managing Sensors.
 *
 * Endpoints:
 *   GET    /sensors           - List all sensors (optional ?type= filter)
 *   POST   /sensors           - Create a new sensor
 *   GET    /sensors/{id}      - Get a specific sensor
 *   PUT    /sensors/{id}      - Update a sensor
 *   DELETE /sensors/{id}      - Delete a sensor and its readings
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore dataStore = DataStore.getInstance();

    /**
     * GET /sensors
     * Returns all sensors. Optionally filter by type using ?type=Temperature.
     */
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensors;
        if (type != null && !type.trim().isEmpty()) {
            sensors = dataStore.getSensorsByType(type);
        } else {
            sensors = dataStore.getAllSensors();
        }
        return Response.ok(sensors).build();
    }

    /**
     * POST /sensors
     * Creates a new sensor. Required fields: type, status.
     * If roomId is provided, the room must exist.
     */
    @POST
    public Response createSensor(Sensor sensor, @Context UriInfo uriInfo) {
        if (sensor == null || sensor.getType() == null || sensor.getType().trim().isEmpty()) {
            throw new javax.ws.rs.BadRequestException("Field 'type' is required (e.g., Temperature, Humidity, CO2).");
        }
        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            throw new javax.ws.rs.BadRequestException("Field 'status' is required (e.g., Active, Inactive).");
        }

        // Validate room exists if roomId is provided
        if (sensor.getRoomId() != null && !sensor.getRoomId().trim().isEmpty()) {
            if (!dataStore.roomExists(sensor.getRoomId())) {
                throw new LinkedResourceNotFoundException(
                        "Room with id '" + sensor.getRoomId() + "' was not found. Cannot assign sensor to a non-existent room.");
            }
        }

        Sensor created = dataStore.createSensor(sensor);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.getId())
                .build();

        return Response.created(location).entity(created).build();
    }

    /**
     * GET /sensors/{id}
     * Returns details for a specific sensor.
     */
    @GET
    @Path("/{id}")
    public Response getSensorById(@PathParam("id") String id) {
        Sensor sensor = dataStore.getSensorById(id);
        if (sensor == null) {
            throw new LinkedResourceNotFoundException("Sensor with id '" + id + "' was not found.");
        }
        return Response.ok(sensor).build();
    }

    /**
     * PUT /sensors/{id}
     * Updates an existing sensor. Validates room exists if roomId changes.
     */
    @PUT
    @Path("/{id}")
    public Response updateSensor(@PathParam("id") String id, Sensor sensor) {
        if (!dataStore.sensorExists(id)) {
            throw new LinkedResourceNotFoundException("Sensor with id '" + id + "' was not found.");
        }
        if (sensor == null || sensor.getType() == null || sensor.getType().trim().isEmpty()) {
            throw new javax.ws.rs.BadRequestException("Field 'type' is required.");
        }
        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            throw new javax.ws.rs.BadRequestException("Field 'status' is required.");
        }

        // Validate new room exists if roomId provided
        if (sensor.getRoomId() != null && !sensor.getRoomId().trim().isEmpty()) {
            if (!dataStore.roomExists(sensor.getRoomId())) {
                throw new LinkedResourceNotFoundException(
                        "Room with id '" + sensor.getRoomId() + "' was not found.");
            }
        }

        Sensor updated = dataStore.updateSensor(id, sensor);
        return Response.ok(updated).build();
    }

    /**
     * DELETE /sensors/{id}
     * Deletes a sensor and all its readings.
     */
    @DELETE
    @Path("/{id}")
    public Response deleteSensor(@PathParam("id") String id) {
        if (!dataStore.sensorExists(id)) {
            throw new LinkedResourceNotFoundException("Sensor with id '" + id + "' was not found.");
        }

        dataStore.deleteReadingsForSensor(id);
        dataStore.deleteSensor(id);

        return Response.noContent().build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource() {
        return new SensorReadingResource();
    }
}
