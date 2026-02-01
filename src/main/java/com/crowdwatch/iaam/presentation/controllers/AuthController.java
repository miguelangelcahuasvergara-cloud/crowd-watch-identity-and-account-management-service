package com.crowdwatch.iaam.presentation.controllers;

import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.infrastructure.mappers.UserMapper;
import com.crowdwatch.iaam.presentation.resources.Result;
import com.crowdwatch.iaam.presentation.resources.request.LoginRequestDto;
import com.crowdwatch.iaam.presentation.resources.request.SaveUserRequest;
import com.crowdwatch.iaam.services.AuthService;
import com.crowdwatch.iaam.services.UsersService;

import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/crowd-watch/identity-and-access-management-service/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthController {
    @Inject
    AuthService authService;

    @Inject
    UsersService usersService;

    @POST
    @Path("/register")
    @PermitAll
    public Response registerUser(@Valid SaveUserRequest request) {
        User newUser = UserMapper.mapFromSaveRequestToUser(request);
        Result<User> userResult = usersService.saveUser(newUser, request.organizationCode());
        return Response
            .status(userResult.getHttpStatus())
            .entity(userResult.map(UserMapper::mapFromUserToUserResponse))
            .build();
    }

    @POST
    @Path("/login")
    @PermitAll
    public Response login(@Valid LoginRequestDto request) {
        Result<String> result = authService.login(request.emailAddress(), request.password());
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }
}
