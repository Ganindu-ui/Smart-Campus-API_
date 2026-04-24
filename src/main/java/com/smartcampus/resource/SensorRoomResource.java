package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;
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
 * JAX-RS Resource for managing Rooms.
 *
 * Endpoints:
 *   GET    /rooms              - List all rooms
 *   POST   /rooms              - Create a new room
 *   GET    /rooms/{id}         - Get a specific room
 *   PUT    /rooms/{id}         - Update a room
 *   DELETE /rooms/{id}         - Delete a room (and all its sensors)
 *   GET    /rooms/{id}/sensors - List all sensors in a room
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorRoomResource {

    private final DataStore dataStore = DataStore.getInstance();

    /**
     * GET /rooms
     * Returns a list of all rooms.
     */
    @GET
    public Response getAllRooms() {
        List<Room> rooms = dataStore.getAllRooms();
        return Response.ok(rooms).build();
    }

    /**
     * POST /rooms
     * Creates a new room. Required fields: name, capacity.
     */
    @POST
    public Response createRoom(Room room, @Context UriInfo uriInfo) {
        if (room == null || room.getName() == null || room.getName().trim().isEmpty()) {
            throw new javax.ws.rs.BadRequestException("Field 'name' is required and cannot be empty.");
        }
        if (room.getCapacity() <= 0) {
            throw new javax.ws.rs.BadRequestException("Field 'capacity' must be a positive integer.");
        }

        Room created = dataStore.createRoom(room);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.getId())
                .build();

        return Response.created(location).entity(created).build();
    }

    /**
     * GET /rooms/{id}
     * Returns details for a specific room.
     */
    @GET
    @Path("/{id}")
    public Response getRoomById(@PathParam("id") String id) {
        Room room = dataStore.getRoomById(id);
        if (room == null) {
            throw new LinkedResourceNotFoundException("Room with id '" + id + "' was not found.");
        }
        return Response.ok(room).build();
    }

    /**
     * PUT /rooms/{id}
     * Updates an existing room.
     */
    @PUT
    @Path("/{id}")
    public Response updateRoom(@PathParam("id") String id, Room room) {
        if (!dataStore.roomExists(id)) {
            throw new LinkedResourceNotFoundException("Room with id '" + id + "' was not found.");
        }
        if (room == null || room.getName() == null || room.getName().trim().isEmpty()) {
            throw new javax.ws.rs.BadRequestException("Field 'name' is required and cannot be empty.");
        }
        if (room.getCapacity() <= 0) {
            throw new javax.ws.rs.BadRequestException("Field 'capacity' must be a positive integer.");
        }

        Room updated = dataStore.updateRoom(id, room);
        return Response.ok(updated).build();
    }

    /**
     * DELETE /rooms/{id}
     * Deletes a room. Automatically deletes all associated sensors (cascading delete).
     */
    @DELETE
    @Path("/{id}")
    public Response deleteRoom(@PathParam("id") String id) {
        Room room = dataStore.getRoomById(id);
        if (room == null) {
            throw new LinkedResourceNotFoundException("Room with id '" + id + "' was not found.");
        }

        // Business rule modified: automatically delete sensors inside the room
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            for (String sensorId : new java.util.ArrayList<>(room.getSensorIds())) {
                dataStore.deleteReadingsForSensor(sensorId);
                dataStore.deleteSensor(sensorId);
            }
        }

        dataStore.deleteRoom(id);
        return Response.noContent().build();
    }

    /**
     * GET /rooms/{id}/sensors
     * Sub-resource: returns all sensors assigned to this room.
     */
    @GET
    @Path("/{id}/sensors")
    public Response getSensorsInRoom(@PathParam("id") String id) {
        if (!dataStore.roomExists(id)) {
            throw new LinkedResourceNotFoundException("Room with id '" + id + "' was not found.");
        }

        List<Sensor> sensors = dataStore.getSensorsByRoomId(id);
        return Response.ok(sensors).build();
    }
}
