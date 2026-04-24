package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JAX-RS Resource providing the API discovery endpoint.
 *
 * GET / returns metadata about the API and links to top-level resources.
 * Follows HATEOAS principles to make the API self-discoverable.
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    /**
     * GET /
     * Returns API metadata and links to top-level resources.
     */
    @GET
    public Response discover(@Context UriInfo uriInfo) {
        String baseUri = uriInfo.getBaseUri().toString();

        // Remove trailing slash for cleaner links
        if (baseUri.endsWith("/")) {
            baseUri = baseUri.substring(0, baseUri.length() - 1);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("api", "Smart Campus Management API");
        response.put("version", "1.0");
        response.put("description",
                "A RESTful API for managing university campus rooms, sensors, and sensor readings. "
                + "5COSC022W Client-Server Architectures Coursework 2025/26.");
        response.put("status", "running");
        response.put("adminContact", "ganindupabasara01@gmail.com");

        // HATEOAS-style links to top-level resources
        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", baseUri + "/");
        links.put("rooms", baseUri + "/rooms");
        links.put("sensors", baseUri + "/sensors");
        links.put("sensorsByType", baseUri + "/sensors?type={type}");
        response.put("links", links);

        // Endpoint catalogue
        Map<String, Object> endpoints = new LinkedHashMap<>();

        Map<String, String> roomEndpoints = new LinkedHashMap<>();
        roomEndpoints.put("GET /rooms", "List all rooms");
        roomEndpoints.put("POST /rooms", "Create a new room");
        roomEndpoints.put("GET /rooms/{id}", "Get room by ID");
        roomEndpoints.put("PUT /rooms/{id}", "Update a room");
        roomEndpoints.put("DELETE /rooms/{id}", "Delete a room (fails if sensors are linked)");
        roomEndpoints.put("GET /rooms/{id}/sensors", "List all sensors in a room");
        endpoints.put("rooms", roomEndpoints);

        Map<String, String> sensorEndpoints = new LinkedHashMap<>();
        sensorEndpoints.put("GET /sensors", "List all sensors (optional ?type= filter)");
        sensorEndpoints.put("POST /sensors", "Create a new sensor");
        sensorEndpoints.put("GET /sensors/{id}", "Get sensor by ID");
        sensorEndpoints.put("PUT /sensors/{id}", "Update a sensor");
        sensorEndpoints.put("DELETE /sensors/{id}", "Delete a sensor and its readings");
        sensorEndpoints.put("GET /sensors/{id}/readings", "Get reading history for a sensor");
        sensorEndpoints.put("POST /sensors/{id}/readings", "Add a new reading for a sensor");
        endpoints.put("sensors", sensorEndpoints);

        response.put("endpoints", endpoints);

        return Response.ok(response).build();
    }
}
