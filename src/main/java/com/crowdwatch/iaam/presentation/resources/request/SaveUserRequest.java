package com.crowdwatch.iaam.presentation.resources.request;

import com.crowdwatch.iaam.domain.model.enums.Role;
import com.crowdwatch.iaam.infrastructure.config.validators.annotations.StringMatchesEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SaveUserRequest(
    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String firstName,

    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String lastName,

    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String username,

    @NotEmpty(message = "cannot be empty or null")
    @Email(message = "must be a valid email address")
    String emailAddress,

    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String password,

    @StringMatchesEnum(
        enumClass = Role.class,
        message = "role does not match Role enum values"
    )
    String role,

    @NotNull(message = "cannot be null")
    boolean mustActivateRealTimeLocation,

    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String organizationCode
) {}
