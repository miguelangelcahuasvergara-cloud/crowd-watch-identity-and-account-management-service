package com.crowdwatch.iaam.infrastructure.clients.resources.response;

import java.math.BigDecimal;
import java.util.Map;

import lombok.Builder;

@Builder
public record GetBusDriverResponse(
    String code,
    String firstName,
    String lastName,
    String licenseNumber,
    Long capacity,
    String routeCode,
    String busCode,
    String centerControlOperatorCode
) {
    public static GetBusDriverResponse fromMap(Map<String, Object> map) {
        return GetBusDriverResponse.builder()
            .code((String) map.get("code"))
            .firstName((String) map.get("firstName"))
            .lastName((String) map.get("lastName"))
            .licenseNumber((String) map.get("licenseNumber"))
            .capacity(((BigDecimal) map.get("capacity")).longValue())
            .routeCode((String) map.get("routeCode"))
            .busCode((String) map.get("busCode"))
            .centerControlOperatorCode((String) map.get("centerControlOperatorCode"))
            .build();
    }
}
