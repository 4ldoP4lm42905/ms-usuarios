package com.example.ms_usuarios.dto.request;

import com.example.ms_usuarios.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Alta de usuario por un ADMIN (puede elegir el rol). */
public record UsuarioCreateRequest(
        @NotBlank(message = "es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "es obligatorio") @Email(message = "formato invalido") String email,
        @NotBlank(message = "es obligatoria") @Size(min = 6, max = 72) String password,
        @NotNull(message = "es obligatorio") Rol rol) {
}
