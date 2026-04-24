package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.List;

/**
 * JAX-RS Resource for managing Sensor Readings.
 * Separated as its own resource class for cleaner architecture.
 *
 * Endpoints:
 *   GET    /sensors/{sensorId}/readings  - Get all readings for a sensor
 *   POST   /sensors/{sensorId}/readings  - Add a new reading for a sensor
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final DataStore dataStore = DataStore.getInstance();

    /**
     * GET /sensors/{sensorId}/readings
     * Returns the full reading history for a specific sensor.
     */
    @GET
    public Response getReadings(@PathParam("sensorId") String sensorId) {
        if (!dataStore.sensorExists(sensorId)) {
            throw new LinkedResourceNotFoundException(
                    "Sensor with id '" + sensorId + "' was not found.");
        }

        List<SensorReading> readings = dataStore.getReadingsForSensor(sensorId);
        return Response.ok(readings).build();
    }

    /**
     * POST /sensors/{sensorId}/readings
     * Adds a new reading for a sensor.
     * The sensor must exist and be "Active" to accept readings.
     * Timestamp defaults to current epoch seconds if not provided.
     */
    @POST
    public Response addReading(@PathParam("sensorId") String sensorId,
                               SensorReading reading,
                               @Context UriInfo uriInfo) {
        Sensor sensor = dataStore.getSensorById(sensorId);
        if (sensor == null) {
            throw new LinkedResourceNotFoundException(
                    "Sensor with id '" + sensorId + "' was not found.");
        }

        // Business rule: sensor must be Active to accept readings
        if (!"Active".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor '" + sensorId + "' is currently '" + sensor.getStatus()
                    + "'. Only Active sensors can accept new readings.");
        }

        if (reading == null) {
            throw new javax.ws.rs.BadRequestException("Request body is missing or malformed.");
        }

        SensorReading created = dataStore.createReading(sensorId, reading);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.getId())
                .build();

        return Response.created(location).entity(created).build();
    }
}
