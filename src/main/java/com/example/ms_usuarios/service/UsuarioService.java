package com.example.ms_usuarios.service;

import com.example.ms_usuarios.dto.request.UsuarioCreateRequest;
import com.example.ms_usuarios.dto.request.UsuarioUpdateRequest;
import com.example.ms_usuarios.dto.response.UsuarioResponse;
import com.example.ms_usuarios.model.Rol;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Casos de uso de gestion de usuarios. */
public interface UsuarioService {

    Page<UsuarioResponse> listar(Pageable pageable);

    UsuarioResponse obtener(Long id);

    UsuarioResponse crear(UsuarioCreateRequest request);

    UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request);

    UsuarioResponse cambiarRol(Long id, Rol rol);

    void eliminar(Long id);
}
