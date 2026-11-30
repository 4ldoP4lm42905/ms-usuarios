# ms-usuarios

Microservicio de **usuarios y autenticación**. Emite los **JWT** que usa todo el sistema
(API Gateway, ms-compras y el Lambda Authorizer los validan con el mismo secreto HS256).

| | |
|---|---|
| Puerto | `8081` |
| Base de datos | MySQL `bd_usuarios` (una BD por microservicio) |
| Registro | Eureka (`ms-usuarios`) |
| Imagen | `<DOCKERHUB_USERNAME>/ms-usuarios` |

## Endpoints (contrato REST)

Documentación interactiva: **`http://localhost:8081/swagger-ui.html`** (botón *Authorize* para pegar el JWT).

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| POST | `/api/auth/register` | público | `201 Created` + `Location: /api/usuarios/{id}` · 400 · 409 |
| POST | `/api/auth/login` | público | `200` `{ token, tipo, expiraEnSegundos, usuario }` · 401 |
| GET | `/api/usuarios/me` | JWT | `200` datos del usuario autenticado |
| GET | `/api/usuarios?page=0&size=20&sort=nombre,asc` | ADMIN | `200` página `{ content, page }` |
| GET | `/api/usuarios/{id}` | ADMIN, el propio usuario o SERVICE | `200` · 403 · 404 |
| POST | `/api/usuarios` | ADMIN | `201` + `Location` · 400 · 409 |
| PUT | `/api/usuarios/{id}` | ADMIN o el propio usuario | `200` · 400 · 404 · 409 |
| PATCH | `/api/usuarios/{id}/rol` | ADMIN | `200` |
| DELETE | `/api/usuarios/{id}` | ADMIN | `204 No Content` · 404 |
| GET | `/actuator/health` | público | healthcheck Docker/Swarm |

Errores en formato estándar **RFC 9457 (`application/problem+json`)**:

```json
{ "type": "about:blank", "title": "Datos invalidos", "status": 400,
  "detail": "La solicitud tiene campos invalidos", "instance": "/api/auth/register",
  "errores": { "email": "formato invalido", "password": "debe tener entre 6 y 72 caracteres" } }
```

Al arrancar se crea el usuario `admin@duoc.cl` con rol ADMIN (password por `ADMIN_PASSWORD`, por defecto `admin123`).
La arquitectura interna está explicada en [ARQUITECTURA.md](ARQUITECTURA.md).

### Contenido del JWT

```json
{ "iss": "ms-usuarios", "sub": "ana@duoc.cl", "uid": 2, "nombre": "Ana", "roles": ["USER"], "iat": 0, "exp": 0 }
```

## Variables de entorno

| Variable | Defecto | Descripción |
|---|---|---|
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | localhost / root / vacío | Conexión MySQL |
| `JWT_SECRET` | valor de desarrollo | Clave HS256 (mín. 32 caracteres). **Igual en todos los servicios** |
| `JWT_EXPIRATION_MINUTES` | `60` | Vigencia del token |
| `EUREKA_ENABLED` / `EUREKA_URL` | `true` / `http://localhost:8761/eureka` | Service discovery |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@duoc.cl` / `admin123` | Usuario administrador inicial |

En Docker Swarm los valores sensibles llegan como **Docker secrets** en `/run/secrets/<NOMBRE>`
y Spring los lee con `spring.config.import=configtree:/run/secrets/`.

## Ejecutar en local con Docker

```bash
docker compose up -d --build          # levanta MySQL + ms-usuarios en la red usuarios-net
curl -s -X POST localhost:8081/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@duoc.cl","password":"admin123"}'
```

## Tests

```bash
./mvnw verify      # usa H2 en memoria, no necesita MySQL
```

## Dockerfile (buenas prácticas aplicadas)

- Multi-stage: Maven solo en la etapa de build; la imagen final solo tiene el JRE (Alpine).
- Caché de dependencias (`pom.xml` se copia antes que `src`, más cache mount de BuildKit).
- Jar separado en capas (`jarmode=tools extract --layers`) → al cambiar el código solo cambia la última capa.
- Usuario sin privilegios (`spring`), `HEALTHCHECK` contra `/actuator/health`, límites de memoria con `MaxRAMPercentage`.
- `.dockerignore` deja fuera `target/`, `.git`, IDE y secretos.

## CI/CD

`.github/workflows/ci-cd.yml`: **build + test → imagen Docker (push a Docker Hub + escaneo Trivy) → rolling update en Docker Swarm (EC2) → smoke test**.
Secrets: `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `EC2_HOST`, `EC2_USER`, `EC2_SSH_KEY`, `ADMIN_PASSWORD`.
