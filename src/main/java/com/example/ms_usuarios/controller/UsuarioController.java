package com.example.ms_usuarios.controller;

import com.example.ms_usuarios.dto.request.CambioRolRequest;
import com.example.ms_usuarios.dto.request.UsuarioCreateRequest;
import com.example.ms_usuarios.dto.request.UsuarioUpdateRequest;
import com.example.ms_usuarios.dto.response.UsuarioResponse;
import com.example.ms_usuarios.security.AutorizacionUsuarios;
import com.example.ms_usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Recurso REST /api/usuarios.
 * El controlador solo: recibe y valida el DTO, aplica la regla de acceso (@PreAuthorize),
 * delega en el servicio y arma la respuesta HTTP (status, Location).
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar usuarios (paginado). Ej: ?page=0&size=10&sort=nombre,asc")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PagedModel<UsuarioResponse> listar(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return new PagedModel<>(usuarioService.listar(pageable));
    }

    @Operation(summary = "Datos del usuario autenticado")
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        Long uid = AutorizacionUsuarios.uid(authentication);
        if (uid == null) {
            throw new AccessDeniedException("El token no corresponde a un usuario");
        }
        return usuarioService.obtener(uid);
    }

    @Operation(summary = "Obtener un usuario (ADMIN, el propio usuario o un servicio)")
    @GetMapping("/{id}")
    @PreAuthorize("@autorizacion.esAdminOPropietario(#id, authentication)")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @Operation(summary = "Crear un usuario con rol (ADMIN)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCreateRequest request) {
        UsuarioResponse creado = usuarioService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @Operation(summary = "Actualizar datos (ADMIN o el propio usuario)")
    @PutMapping("/{id}")
    @PreAuthorize("@autorizacion.esAdminOPropietario(#id, authentication)")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @Operation(summary = "Cambiar el rol de un usuario (ADMIN)")
    @PatchMapping("/{id}/rol")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest request) {
        return usuarioService.cambiarRol(id, request.rol());
    }

    @Operation(summary = "Eliminar un usuario (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
    }
}
