package com.crowdwatch.iaam.presentation.controllers;

import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.infrastructure.mappers.UserMapper;
import com.crowdwatch.iaam.presentation.resources.Result;
import com.crowdwatch.iaam.presentation.resources.request.UpdateUserDataRequest;
import com.crowdwatch.iaam.presentation.resources.response.UserResponse;
import com.crowdwatch.iaam.services.UsersService;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Path("/crowd-watch/identity-and-access-management-service/organizations")
@Slf4j
public class OrganizationUsersController {
    @Inject
    UsersService usersService;

    @GET
    @Path("/{organizationCode}/users")
    @RolesAllowed(value = { "Transport Manager", "Admin" })
    @Produces(MediaType.APPLICATION_JSON)
    public Response listBusDriversAndOperators(
       @PathParam("organizationCode") String organizationCode
    ) {
        Result<List<UserResponse>> result = usersService.getBusDriversAndOperatorsByOrganization(
            organizationCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }

    @GET
    @Path("/{organizationCode}/validate")
    @Produces(MediaType.APPLICATION_JSON)
    @PermitAll
    public boolean validateOrganizationCode(
        @PathParam("organizationCode") String organizationCode
    ) {
        return usersService.validateOrganizationCode(organizationCode);
    }

    @GET
    @Path("/users/{userCode}/validate")
    @Produces(MediaType.APPLICATION_JSON)
    @PermitAll
    public boolean validateUserCode(
        @PathParam("userCode") String userCode,
        @QueryParam("userRole") String userRole
    ) {
        return usersService.validateUserCodeAndRole(userCode, userRole);
    }

    @GET
    @Path("/{organizationCode}/center-control-operators")
    @RolesAllowed(value = { "Transport Manager", "Admin", "Control center operator", "Bus driver"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response listAllOperators(
        @PathParam("organizationCode") String organizationCode
    ) {
        Result<List<User>> result = usersService.getOperatorsByOrganization(
            organizationCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(UserMapper::mapListFromUserToUserResponse))
            .build();
    }

    @PATCH
    @Path("/users/{userCode}")
    @RolesAllowed(value = { "Transport Manager", "Admin", "Control center operator"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateUser(
        @Valid UpdateUserDataRequest request,
        @PathParam("userCode") String userCode
    ) {
        Result<User> result = usersService.updateUser(
            UserMapper.mapFromUpdateDataRequestToUser(request),
            userCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(UserMapper::mapFromUserToUserResponse))
            .build();
    }

    @DELETE
    @Path("/users/{userCode}")
    @RolesAllowed(value = { "Transport Manager", "Admin", "Control center operator"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteUser(
        @PathParam("userCode") String userCode
    ) {
        Result<String> result = usersService.deleteUserByCode(userCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }
}
