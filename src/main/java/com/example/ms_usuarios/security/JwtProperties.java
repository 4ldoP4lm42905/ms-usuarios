package com.example.ms_usuarios.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuracion tipada del JWT (prefijo "jwt" en application.properties).
 * Si el secreto es demasiado corto la aplicacion no arranca (fail fast).
 */
@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        @NotBlank @Size(min = 32, message = "debe tener al menos 32 caracteres para HS256") String secret,
        @Min(1) long expirationMinutes,
        @NotBlank String issuer) {
}
