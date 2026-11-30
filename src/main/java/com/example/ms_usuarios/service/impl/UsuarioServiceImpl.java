package com.example.ms_usuarios.service.impl;

import com.example.ms_usuarios.dto.request.UsuarioCreateRequest;
import com.example.ms_usuarios.dto.request.UsuarioUpdateRequest;
import com.example.ms_usuarios.dto.response.UsuarioResponse;
import com.example.ms_usuarios.exception.ConflictoException;
import com.example.ms_usuarios.exception.RecursoNoEncontradoException;
import com.example.ms_usuarios.mapper.UsuarioMapper;
import com.example.ms_usuarios.model.Rol;
import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.repository.UsuarioRepository;
import com.example.ms_usuarios.service.UsuarioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper mapper;

    public UsuarioServiceImpl(UsuarioRepository repository, PasswordEncoder passwordEncoder, UsuarioMapper mapper) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    public Page<UsuarioResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    @Override
    public UsuarioResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictoException("Ya existe un usuario con el email " + request.email());
        }
        Usuario usuario = new Usuario(request.nombre(), request.email().toLowerCase(),
                passwordEncoder.encode(request.password()), request.rol());
        return mapper.toResponse(repository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscar(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictoException("El email " + request.email() + " ya esta en uso");
        }
        usuario.setNombre(request.nombre());
        usuario.setEmail(request.email().toLowerCase());
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return mapper.toResponse(usuario);   // entidad gestionada: se guarda al cerrar la transaccion
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarRol(Long id, Rol rol) {
        Usuario usuario = buscar(id);
        usuario.setRol(rol);
        return mapper.toResponse(usuario);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
}
