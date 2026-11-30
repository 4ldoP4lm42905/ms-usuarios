package com.example.ms_usuarios.service;

import com.example.ms_usuarios.dto.request.UsuarioUpdateRequest;
import com.example.ms_usuarios.exception.ConflictoException;
import com.example.ms_usuarios.exception.RecursoNoEncontradoException;
import com.example.ms_usuarios.mapper.UsuarioMapper;
import com.example.ms_usuarios.model.Rol;
import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.repository.UsuarioRepository;
import com.example.ms_usuarios.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/** Prueba unitaria de la capa de servicio (sin Spring, con Mockito). */
class UsuarioServiceImplTest {

    private UsuarioRepository repository;
    private PasswordEncoder encoder;
    private UsuarioServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(UsuarioRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UsuarioServiceImpl(repository, encoder, new UsuarioMapper());
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repository.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(5L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizarConEmailDeOtroUsuarioLanza409() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Usuario("A", "a@a.cl", "hash", Rol.USER)));
        when(repository.existsByEmailIgnoreCaseAndIdNot("b@b.cl", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.actualizar(1L, new UsuarioUpdateRequest("A", "b@b.cl", null)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void actualizarSinPasswordNoLaCambia() {
        Usuario u = new Usuario("A", "a@a.cl", "hash-original", Rol.USER);
        when(repository.findById(1L)).thenReturn(Optional.of(u));
        service.actualizar(1L, new UsuarioUpdateRequest("Nuevo", "A@A.cl", null));
        assertThat(u.getNombre()).isEqualTo("Nuevo");
        assertThat(u.getEmail()).isEqualTo("a@a.cl");
        assertThat(u.getPassword()).isEqualTo("hash-original");
        verifyNoInteractions(encoder);
    }
}
