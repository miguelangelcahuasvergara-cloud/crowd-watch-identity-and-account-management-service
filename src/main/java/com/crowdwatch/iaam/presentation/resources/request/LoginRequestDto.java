package com.crowdwatch.iaam.presentation.resources.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(
    @NotBlank(message = "cannot be blank or null")
    @NotEmpty(message = "cannot be empty or null")
    @Email(message = "must be a valid email")
    String emailAddress,
    
    @NotBlank(message = "cannot be blank or null")
    @NotEmpty(message = "cannot be empty or null")
    @Size(min = 6, max = 12, message = "must have betweeen 6 and 12 characters")
    String password
) {}
