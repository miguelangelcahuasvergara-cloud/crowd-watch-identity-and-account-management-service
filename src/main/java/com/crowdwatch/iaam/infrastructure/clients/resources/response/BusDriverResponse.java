package com.crowdwatch.iaam.infrastructure.clients.resources.response;

import java.util.Map;

import lombok.Builder;

@Builder
public record BusDriverResponse(
    String code,
    String firstName,
    String lastName,
    String licenseNumber
) {
    public static BusDriverResponse mapFromMapToBusDriverResponse(
        Map<String, Object> data
    ) {
        return BusDriverResponse
            .builder()
            .code((String) data.get("code"))
            .firstName((String) data.get("firstName"))
            .lastName((String) data.get("lastName"))
            .licenseNumber((String) data.get("licenseNumber"))
            .build();
    }
}
