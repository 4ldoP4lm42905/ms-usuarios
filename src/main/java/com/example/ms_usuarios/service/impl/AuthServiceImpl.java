package com.example.ms_usuarios.service.impl;

import com.example.ms_usuarios.dto.request.LoginRequest;
import com.example.ms_usuarios.dto.request.RegisterRequest;
import com.example.ms_usuarios.dto.response.AuthResponse;
import com.example.ms_usuarios.dto.response.UsuarioResponse;
import com.example.ms_usuarios.exception.ConflictoException;
import com.example.ms_usuarios.exception.CredencialesInvalidasException;
import com.example.ms_usuarios.mapper.UsuarioMapper;
import com.example.ms_usuarios.model.Rol;
import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.repository.UsuarioRepository;
import com.example.ms_usuarios.security.JwtService;
import com.example.ms_usuarios.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper mapper;

    public AuthServiceImpl(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                           JwtService jwtService, UsuarioMapper mapper) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictoException("Ya existe un usuario con el email " + request.email());
        }
        Usuario usuario = new Usuario(request.nombre(), request.email().toLowerCase(),
                passwordEncoder.encode(request.password()), Rol.USER);
        return mapper.toResponse(repository.save(usuario));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = repository.findByEmailIgnoreCase(request.email())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(CredencialesInvalidasException::new);
        return new AuthResponse(jwtService.generarToken(usuario), "Bearer",
                jwtService.getExpiracionSegundos(), mapper.toResponse(usuario));
    }
}
