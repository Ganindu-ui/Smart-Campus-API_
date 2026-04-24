package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;

/**
 * Main entry point for the Smart Campus API application using Grizzly.
 */
public class Main {
    // Base URI the Grizzly HTTP server will listen on
    public static final String BASE_URI = "http://localhost:8080/";

    /**
     * Starts Grizzly HTTP server exposing JAX-RS resources defined in this application.
     * @return Grizzly HTTP server.
     */
    public static HttpServer startServer() {
        // create a resource config that scans for JAX-RS resources and providers
        // in com.smartcampus package
        final ResourceConfig rc = ResourceConfig.forApplicationClass(SmartCampusApplication.class)
            .packages("com.smartcampus");

        // create and start a new instance of grizzly http server
        // exposing the Jersey application at BASE_URI
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) throws IOException {
        System.out.println("============================================");
        System.out.println("   Smart Campus Sensor & Room Management API");
        System.out.println("   5COSC022W Client-Server Architectures");
        System.out.println("============================================");
        System.out.println();
        System.out.println("Starting Grizzly HTTP server...");
        
        final HttpServer server = startServer();
        
        System.out.println(String.format("Jersey app started with endpoints available at "
                + "%s%nHit Ctrl-C to stop it...", BASE_URI));
        
        System.in.read();
        server.shutdownNow();
    }
}
