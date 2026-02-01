package com.crowdwatch.iaam.infrastructure.config.exception_handlers;

import com.crowdwatch.iaam.presentation.resources.Result;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

@Provider
@Slf4j
public class GlobalExecutionHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        log.error("An unexpected error occured: ", exception);
        return Response
            .status(Status.INTERNAL_SERVER_ERROR)
            .entity(
                Result
                    .builder()
                    .httpStatus(Status.INTERNAL_SERVER_ERROR)
                    .message(exception.getMessage())
                    .build()
            )
            .build();
    }
    
}
