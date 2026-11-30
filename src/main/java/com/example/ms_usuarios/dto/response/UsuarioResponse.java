package com.example.ms_usuarios.dto.response;

import com.example.ms_usuarios.model.Rol;

import java.time.Instant;

/** Representacion publica de un usuario (sin password). */
public record UsuarioResponse(Long id, String nombre, String email, Rol rol, Instant fechaCreacion) {
}
