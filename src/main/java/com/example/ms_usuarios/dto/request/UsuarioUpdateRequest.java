package com.example.ms_usuarios.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Actualizacion completa (PUT) de los datos del usuario. password es opcional. */
public record UsuarioUpdateRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "es obligatorio") @Email(message = "formato invalido") String email,
        @Size(min = 6, max = 72, message = "debe tener entre 6 y 72 caracteres") String password) {
}
