package com.crowdwatch.iaam.infrastructure.clients.resources.request;

import com.crowdwatch.iaam.domain.model.entities.User;

import lombok.Builder;

@Builder
public record BusDriverRequest(
    String code,
    String firstName,
    String lastName,
    String licenseNumber
) {
    public static BusDriverRequest createFromUser(User user) {
        return BusDriverRequest
            .builder()
            .code(user.getCode())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .licenseNumber(null)
            .build();
    }
}
