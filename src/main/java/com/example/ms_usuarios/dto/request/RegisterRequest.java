package com.example.ms_usuarios.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Registro publico: siempre crea un usuario con rol USER. */
public record RegisterRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "es obligatorio") @Email(message = "formato invalido") String email,
        @NotBlank(message = "es obligatoria") @Size(min = 6, max = 72, message = "debe tener entre 6 y 72 caracteres") String password) {
}
