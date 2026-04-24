package com.smartcampus.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * JAX-RS filter that logs incoming requests and outgoing responses.
 * Also adds CORS headers to support cross-origin API testing.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Logs incoming request details (method, URI, timestamp).
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String method = requestContext.getMethod();
        String path = requestContext.getUriInfo().getAbsolutePath().toString();

        LOGGER.info(String.format("[%s] --> %s %s", timestamp, method, path));
    }

    /**
     * Logs outgoing response status and adds CORS headers.
     */
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String method = requestContext.getMethod();
        int status = responseContext.getStatus();

        LOGGER.info(String.format("[%s] <-- %s %d", timestamp, method, status));

        // CORS headers for cross-origin requests
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");
        responseContext.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        responseContext.getHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
}
