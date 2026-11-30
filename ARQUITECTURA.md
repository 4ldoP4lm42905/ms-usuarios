# Arquitectura interna de ms-usuarios

Arquitectura en capas: cada paquete tiene **una sola responsabilidad** y las dependencias van solo hacia abajo.

```
HTTP ──► controller ──► service (interfaz) ──► service.impl ──► repository ──► MySQL
            │  ▲               ▲                    │
            │  └── dto.request / dto.response ◄── mapper ◄── model (entidad JPA)
            │
 security (filtro JWT, @PreAuthorize)     exception (ProblemDetail RFC 9457)     config (@ConfigurationProperties)
```

| Paquete | Responsabilidad | Qué NO hace |
|---|---|---|
| `controller` | Traducir HTTP: recibir y validar el DTO (`@Valid`), aplicar la regla de acceso (`@PreAuthorize`), devolver el status correcto (201 + `Location`, 204...) | No tiene lógica de negocio ni accede al repositorio |
| `service` / `service.impl` | Casos de uso y reglas de negocio (email único, hash de password, cambio de rol). `@Transactional` | No conoce HTTP (no devuelve `ResponseEntity`) |
| `AuthService` vs `UsuarioService` | Autenticación (registro/login) separada del CRUD | |
| `repository` | Acceso a datos con Spring Data JPA (consultas derivadas `findByEmailIgnoreCase`...) | |
| `model` | Entidad JPA `Usuario` + enum `Rol` | Nunca se serializa directamente en la API |
| `dto.request` / `dto.response` | Contrato de la API como `record`s inmutables con Bean Validation | La respuesta nunca incluye `password` |
| `mapper` | Conversión entidad → DTO en un solo lugar | |
| `security` | `SecurityConfig` (qué es público), `JwtService` (emitir tokens), `AutorizacionUsuarios` (regla "admin o propietario" reutilizable en `@PreAuthorize`) | |
| `exception` | Excepciones de dominio (`RecursoNoEncontradoException` → 404, `ConflictoException` → 409, `CredencialesInvalidasException` → 401) y `GlobalExceptionHandler` | |
| `config` | Configuración tipada (`JwtProperties`, `AdminProperties` validadas al arrancar), OpenAPI, usuario admin inicial | |

## Herramientas de Spring Boot aprovechadas

- **Spring Security Resource Server** (`oauth2ResourceServer().jwt()`) en vez de un filtro JWT escrito a mano.
- **Method security** `@PreAuthorize` con un bean propio en SpEL (`@autorizacion.esAdminOPropietario(#id, authentication)`).
- **`@ConfigurationProperties` + `@Validated`**: si `JWT_SECRET` tiene menos de 32 caracteres la app no arranca (fail fast).
- **Spring Data**: `Pageable` / `PagedModel` para paginación y ordenamiento (`?page=0&size=10&sort=nombre,asc`), consultas derivadas.
- **`ProblemDetail`** + `ResponseEntityExceptionHandler`: formato de error estándar también para errores del propio Spring MVC.
- **Bean Validation** en los DTO con mensajes por campo.
- **`@Transactional(readOnly = true)`** a nivel de clase y escritura solo donde corresponde; *dirty checking* de JPA en las actualizaciones.
- Inyección **por constructor** (sin `@Autowired` en atributos), `ServletUriComponentsBuilder` para el header `Location`.
- **springdoc-openapi**: Swagger UI generado desde el código.
- **Actuator** (healthchecks), **configtree** (Docker secrets), **Eureka client**.

## Convenciones REST

- Recursos en plural y sin verbos: `/api/usuarios`, `/api/usuarios/{id}`; sub-recurso para acciones parciales: `PATCH /api/usuarios/{id}/rol`.
- `POST` → 201 + `Location`; `PUT` → 200 con el recurso; `DELETE` → 204; inexistente → 404; duplicado → 409; validación → 400; sin token → 401; sin permiso → 403.
- `PUT` reemplaza los datos editables; `PATCH` cambia un único aspecto.
