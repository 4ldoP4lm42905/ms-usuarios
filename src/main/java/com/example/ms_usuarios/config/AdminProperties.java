package com.example.ms_usuarios.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Usuario administrador inicial (prefijo "app.admin"). */
@Validated
@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(@NotBlank @Email String email, @NotBlank String password) {
}
