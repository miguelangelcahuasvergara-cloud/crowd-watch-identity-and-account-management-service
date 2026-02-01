package com.crowdwatch.iaam.services;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.infrastructure.clients.BusAndRouteManagementClient;
import com.crowdwatch.iaam.infrastructure.clients.resources.ResultClientResponse;
import com.crowdwatch.iaam.infrastructure.clients.resources.response.GetBusDriverResponse;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class JwtService {
    @Inject
    @RestClient
    BusAndRouteManagementClient busAndRouteManagementClient;

    public String generateJwtToken(User user) {
        Set<String> roles = Set.of(user.getRole().toString());
        return Jwt.issuer("crowd-watch")
            .subject(user.getEmailAddress())
            .groups(roles)
            .claim("code", user.getCode())
            .claim("username", user.getUsername())
            .claim("firstName", user.getFirstName())
            .claim("lastName", user.getLastName())
            .claim("mustActivateRealTimeLocation", user.isMustActivateRealTimeLocation())
            .claim("organizationCode", user.getOrganization().getCode())
            .claim("organizationName", user.getOrganization().getCompanyName())
            .expiresIn(Duration.ofHours(24))
            .sign();
    }
    
    @SuppressWarnings("unchecked")
    public String generateJwtTokenForBusDriver(User user) {
        Response clientResponse = busAndRouteManagementClient
            .getBusDriverByCodeForAuth(user.getCode());
        clientResponse.bufferEntity();
        ResultClientResponse<Map<String, Object>> result = clientResponse
            .readEntity(ResultClientResponse.class);
        if(result.getHttpStatus().equals(Status.BAD_REQUEST)) {
            throw new RuntimeException(result.getMessage());
        }
        var busDriverResponse = GetBusDriverResponse.fromMap(result.getData());
        log.info("Bus driver response: {}", busDriverResponse);
        Set<String> roles = Set.of(user.getRole().toString());
        return Jwt.issuer("crowd-watch")
            .subject(user.getEmailAddress())
            .groups(roles)
            .claim("code", user.getCode())
            .claim("username", user.getUsername())
            .claim("firstName", user.getFirstName())
            .claim("lastName", user.getLastName())
            .claim("mustActivateRealTimeLocation", user.isMustActivateRealTimeLocation())
            .claim("organizationCode", user.getOrganization().getCode())
            .claim("organizationName", user.getOrganization().getCompanyName())
            .claim("busCode", busDriverResponse.busCode())
            .claim("routeCode", busDriverResponse.routeCode())
            .claim("busCapacity", busDriverResponse.capacity())
            .claim("centerControlOperatorCode", busDriverResponse.centerControlOperatorCode())
            .expiresIn(Duration.ofHours(24))
            .sign();
    }
}
