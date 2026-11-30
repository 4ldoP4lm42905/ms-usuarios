package com.example.ms_usuarios.controller;

import com.example.ms_usuarios.dto.request.LoginRequest;
import com.example.ms_usuarios.dto.request.RegisterRequest;
import com.example.ms_usuarios.dto.response.AuthResponse;
import com.example.ms_usuarios.dto.response.UsuarioResponse;
import com.example.ms_usuarios.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** Endpoints publicos de autenticacion. Solo delega en AuthService. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacion")
@SecurityRequirements   // sin JWT
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Registrar un usuario (rol USER)")
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        UsuarioResponse creado = authService.registrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/usuarios/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @Operation(summary = "Iniciar sesion y obtener un JWT")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
