package com.crowdwatch.iaam.infrastructure.clients;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.crowdwatch.iaam.infrastructure.clients.resources.request.BusDriverRequest;
import com.crowdwatch.iaam.infrastructure.config.factories.CustomClientHeadersFactory;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/crowd-watch/barm/routes")
@RegisterRestClient
@RegisterClientHeaders(CustomClientHeadersFactory.class)
public interface BusAndRouteManagementClient {
    @POST
    @Path("/buses/bus-drivers")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response registerBusDriver(
        @Valid BusDriverRequest request,
        @QueryParam("organizationCode") String organizationCode
    );

    @GET
    @Path("/buses/bus-drivers/auth/{busDriverCode}")
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBusDriverByCodeForAuth(
        @PathParam("busDriverCode") String busDriverCode
    );

    @DELETE
    @Path("/buses/bus-drivers/{busDriverCode}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response deleteBusDriverByCode(
        @PathParam("busDriverCode") String busDriverCode
    );

    @GET
    @Path("/buses/bus-drivers")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusDriversByOrganizationCode(
        @QueryParam("organizationCode") String organizationCode
    );
}