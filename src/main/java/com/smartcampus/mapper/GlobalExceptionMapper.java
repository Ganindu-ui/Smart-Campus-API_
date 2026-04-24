package com.smartcampus.mapper;

import com.smartcampus.model.ErrorResponse;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Catch-all JAX-RS ExceptionMapper for any unhandled exceptions.
 * Converts unexpected errors into a structured JSON 500 response.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        int status = 500;
        String errorName = "Internal Server Error";
        String message = "An internal server error occurred.";

        if (exception instanceof javax.ws.rs.WebApplicationException) {
            javax.ws.rs.WebApplicationException webEx = (javax.ws.rs.WebApplicationException) exception;
            status = webEx.getResponse().getStatus();
            errorName = webEx.getResponse().getStatusInfo().getReasonPhrase();
            // Don't prefix with unexpected error if it's a standard web exception like 404
            message = exception.getMessage() != null ? exception.getMessage() : errorName;
        }

        ErrorResponse error = new ErrorResponse(status, errorName, message);

        return Response.status(status)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
