# CrediYa · Microservicio AUTENTICACION

Microservicio reactivo (**Spring WebFlux**) con **arquitectura hexagonal**. Implementa:

| HU | Endpoint | Quién lo usa |
|----|----------|--------------|
| HU-1 Registrar usuarios | `POST /api/v1/usuarios` | ADMIN, ASESOR (el asesor solo crea CLIENTES) |
| HU-3 Autenticación | `POST /api/v1/login` | Público: correo + clave → token JWT |
| Apoyo a HU-4 | `GET /api/v1/usuarios?correos=a@x.com&correos=b@x.com` | ADMIN, ASESOR (lo llama SOLICITUDES) |

## Tecnologías
Java 21 · Spring Boot 3.3 · WebFlux (Reactor: `Mono` / `Flux`) · Spring Security · JWT (jjwt) · Spring Data R2DBC (ORM reactivo) · PostgreSQL · springdoc OpenAPI (Swagger) · JUnit 5 + Mockito + StepVerifier · JaCoCo · Docker.

## Arquitectura hexagonal
```
src/main/java/co/com/crediya/autenticacion
├── domain                      ← NÚCLEO: no depende de Spring ni de la BD
│   ├── model                   Usuario, Rol, Token, UsuarioValidador (reglas de negocio)
│   ├── exception               ValidacionException, RecursoDuplicadoException, ...
│   └── port
│       ├── in                  Casos de uso (lo que el sistema OFRECE)
│       └── out                 Lo que el dominio NECESITA (BD, cifrado, tokens)
├── application/usecase         Implementación de los casos de uso
└── infrastructure              ← ADAPTADORES (detalles técnicos intercambiables)
    ├── adapter/in/web          Controladores REST, DTOs, manejador global de errores
    ├── adapter/out/persistence PostgreSQL con R2DBC
    ├── adapter/out/security    BCrypt y JWT
    ├── security                Filtro JWT
    └── config                  Seguridad, Swagger, logs de traza, inyección de casos de uso
```
El dominio define **puertos** (interfaces) y la infraestructura los implementa con **adaptadores**. Si mañana cambiamos PostgreSQL por DynamoDB, solo cambia el adaptador.

## Reglas implementadas
- Obligatorios: `nombres`, `apellidos`, `correo_electronico`, `salario_base` (además `documento_identidad` y `clave`, necesarios para HU-2 y HU-3).
- `salario_base` numérico entre **0 y 15.000.000**; correo con formato válido; teléfono de 7 a 15 dígitos; fecha de nacimiento no futura.
- Correo y documento **únicos**: si ya existen, la respuesta es `409 Conflict`.
- Guardado **transaccional** con `TransactionalOperator`, el equivalente reactivo de `@Transactional`: validar y guardar es atómico.
- Claves cifradas con **BCrypt**. Nunca se devuelven en las respuestas.
- Login con intentos **ilimitados** (no hay bloqueo). Token JWT con `rol`, `documento` y vencimiento.
- **Logs de traza:** cada petición lleva un `X-Trace-Id` y se registran método, ruta, estado y tiempo.
- **Ninguna excepción llega cruda al usuario:** `ManejadorGlobalExcepciones` devuelve un JSON uniforme (`400`, `401`, `403`, `409`, `500`).
- Al arrancar se crea un **ADMIN inicial** si no existe (`ADMIN_EMAIL` / `ADMIN_PASSWORD`).

## Ejecutar
```bash
./gradlew test                       # pruebas + reporte en build/reports/jacoco/test/html/index.html
docker compose up -d --build         # desde la carpeta raíz CrediYa (levanta todo)
```
- Swagger: http://localhost:8090/swagger-ui.html
- Health:  http://localhost:8090/actuator/health

## Variables de entorno
| Variable | Por defecto |
|----------|-------------|
| `DB_URL` | `r2dbc:postgresql://localhost:5432/autenticacion` |
| `DB_USERNAME` / `DB_PASSWORD` | `postgres` / `postgres` |
| `JWT_SECRET` | llave Base64 de desarrollo (cámbiela en producción) |
| `JWT_EXPIRATION_MINUTES` | `60` |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@crediya.com` / `Admin123*` |

## Calidad
- Cobertura JaCoCo ≈ **99 %** de líneas.
- Analizado con **SonarLint** (plugin del IDE) siguiendo buenas prácticas: constantes, métodos cortos y nombres claros.
- CI con GitHub Actions: `.github/workflows/ci.yml`.
