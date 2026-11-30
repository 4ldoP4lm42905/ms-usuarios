package com.example.ms_usuarios.config;

import com.example.ms_usuarios.model.Rol;
import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Crea el usuario ADMIN al iniciar si todavia no existe. */
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties admin;

    public AdminSeeder(UsuarioRepository repository, PasswordEncoder passwordEncoder, AdminProperties admin) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.admin = admin;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!repository.existsByEmailIgnoreCase(admin.email())) {
            repository.save(new Usuario("Administrador", admin.email(), passwordEncoder.encode(admin.password()), Rol.ADMIN));
            log.info("Usuario administrador creado: {}", admin.email());
        }
    }
}
