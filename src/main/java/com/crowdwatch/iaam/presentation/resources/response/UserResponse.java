package com.crowdwatch.iaam.presentation.resources.response;

import com.crowdwatch.iaam.domain.model.entities.User;

import lombok.Builder;

@Builder(toBuilder = true)
public record UserResponse(
    String code,
    String firstName,
    String lastName,
    String username,
    String emailAddress,
    String role,
    boolean mustActivateRealTimeLocation,
    String licenseNumber
) {

    public static UserResponse createFromUser(User user) {
        return UserResponse
            .builder()
            .code(user.getCode())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .username(user.getUsername())
            .emailAddress(user.getEmailAddress())
            .role(user.getRole().toString())
            .mustActivateRealTimeLocation(user.isMustActivateRealTimeLocation())
            .build();
    }
}
