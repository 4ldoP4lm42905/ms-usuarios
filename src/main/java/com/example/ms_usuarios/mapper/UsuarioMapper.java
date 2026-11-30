package com.example.ms_usuarios.mapper;

import com.example.ms_usuarios.dto.response.UsuarioResponse;
import com.example.ms_usuarios.model.Usuario;
import org.springframework.stereotype.Component;

/** Conversion entidad <-> DTO en un solo lugar. */
@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaCreacion());
    }
}
