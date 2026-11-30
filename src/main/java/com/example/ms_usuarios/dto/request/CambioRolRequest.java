package com.example.ms_usuarios.dto.request;

import com.example.ms_usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;

public record CambioRolRequest(@NotNull(message = "es obligatorio") Rol rol) {
}
