package com.example.ms_usuarios.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "es obligatorio") @Email(message = "formato invalido") String email,
        @NotBlank(message = "es obligatoria") String password) {
}
