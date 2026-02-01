package com.crowdwatch.iaam.infrastructure.config.exception_handlers;

import java.util.List;

import com.crowdwatch.iaam.presentation.resources.Result;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

@Provider
@Slf4j
public class ValidationExceptionHandler implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        log.info("A constraint validation exception was thrown");
        List<String> errors = exception.getConstraintViolations()
            .stream()
            .map(violation -> String
                .format("%s: %s", violation.getPropertyPath(), violation.getMessage())
            )
            .toList();
        Result<?> result = Result.builder()
            .httpStatus(Status.BAD_REQUEST)
            .errors(errors)
            .build();
        return Response
                .status(Status.BAD_REQUEST)
                .entity(result)
                .build();
    }
    
}
