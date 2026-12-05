package com.omda.jobra.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank(message = "name is required")
        @Size(min = 5, max = 100, message = "The length of the name should be between 5 and 100 characters")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email should be a valid email address")
        String email,

        @NotBlank(message = "Mobile Number is required")
        @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be exactly 10 digits")
        String mobileNumber,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 50, message = "The length of the password should be between 8 and 50 characters")
        String password
) {
}
