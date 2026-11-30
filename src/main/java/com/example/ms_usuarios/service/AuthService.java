package com.example.ms_usuarios.service;

import com.example.ms_usuarios.dto.request.LoginRequest;
import com.example.ms_usuarios.dto.request.RegisterRequest;
import com.example.ms_usuarios.dto.response.AuthResponse;
import com.example.ms_usuarios.dto.response.UsuarioResponse;

/** Casos de uso de autenticacion (separados del CRUD de usuarios). */
public interface AuthService {

    UsuarioResponse registrar(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
