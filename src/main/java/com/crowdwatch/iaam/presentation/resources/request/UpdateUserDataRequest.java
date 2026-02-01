package com.crowdwatch.iaam.presentation.resources.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record UpdateUserDataRequest(
    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String firstName,

    @NotEmpty(message = "cannot be empty or null")
    @NotBlank(message = "cannot be blank or null")
    String lastName,
    String username,
    String password
) {}
