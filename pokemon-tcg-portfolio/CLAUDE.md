# Pokémon TCG Portfolio — Directrices del proyecto

## Qué es
App web donde el usuario crea un **portfolio de cartas Pokémon TCG** y, por cada carta, ve las **últimas ventas** del mercado. Datos externos: **API TCG Collectors** (catálogo, ventas, precios).

## Stack (no cambiar sin acordarlo)
- **Backend**: Java 21, Spring Boot 3.x, Spring Web, Data JPA, Security, Bean Validation, Flyway, Caffeine (caché), PostgreSQL 16, Maven.
- **Frontend**: Angular (componentes standalone, signals, HttpClient tipado), RxJS.
- **Base de datos**: PostgreSQL (docker-compose en la raíz).

## Estructura
- `backend/` — Spring Boot (paquete base `com.pokeportfolio`)
- `frontend/` — Angular
- `docs/` — `ARCHITECTURE.md` y `api-contract.yaml` (**el único contrato entre frontend y backend**)
- `.claude/agents/` y `.claude/skills/` — agentes y recetas del proyecto

## Comandos
- Backend: `cd backend && mvn -q verify` (build + tests) · `mvn spring-boot:run` (arrancar)
- Frontend: `cd frontend && npm run build` · `ng test`
- Base de datos: `docker compose up -d` (postgres:5432, usuario/password `pokeportfolio`/`pokeportfolio`, bd `pokeportfolio`)

## Convenciones backend
- DTOs como **records** Java con Bean Validation; nunca exponer entidades JPA.
- Inyección por constructor; prohibido `@Autowired` en campo.
- Migraciones Flyway: `src/main/resources/db/migration/V{n}__descripcion.sql`. **Nunca** modificar una migración ya aplicada; crear una nueva.
- Errores mapeados con `@RestControllerAdvice` → `ErrorResponse` (ver `api-contract.yaml`).
- Tests: JUnit 5 + Mockito + MockMvc; al menos un test por endpoint nuevo (caso feliz + error).

## Convenciones frontend
- Una carpeta por feature en `src/app/features/<nombre>/`; componentes standalone; signals para estado.
- Tipos en `src/app/core/models/*.ts` espejando `docs/api-contract.yaml`. Prohibido `any`.
- JWT: interceptor añade `Authorization`; el token vive **en memoria**, nunca en localStorage.
- URLs desde `environment.ts`, nunca hardcodeadas.

## Seguridad (innegociable)
- **JWT stateless** (HS256, secreto por env `JWT_SECRET` de ≥32 bytes). Sin sesiones.
- **BCrypt** (fuente 12) para contraseñas; política mínimo 8 caracteres.
- **CORS**: solo el origen de Angular (`FRONTEND_ORIGIN`, default `http://localhost:4200`).
- **Rate limiting**: `/api/auth/**` (10 req/min por IP) y endpoints de mercado (30 req/min por usuario).
- **Clave de TCG Collectors solo** por env `TCG_COLLECTORS_API_KEY`; jamás en código, logs ni respuestas.
- Validar **toda** la entrada (`@Valid`); no confiar en el cliente.
- Sin PII ni contraseñas en logs.
- Default-deny: todo endpoint sin token → 401; recurso de otro usuario → 403.

## Integración TCG Collectors
- Todas las llamadas pasan por la interfaz `TcgCollectorsClient` (patrón adapter) — nada de código que llame a la API externa directamente.
- Caché Caffeine: ventas/precio TTL 5 min; búsqueda de catálogo TTL 1 hora.
- Timeouts: connect 3s, read 10s. Errores 429/5xx/timeout → `503` con mensaje claro, nunca un crash.
- **Verificar en la documentación oficial** los paths y parámetros actuales antes de codificar (no inventar esquemas).

## Definición de done
- `mvn -q verify` y `npm run build` en verde (o dejar constancia explícita de que el toolchain faltó y no se pudo verificar).
- Endpoints nuevos con tests.
- Cero secretos en código.
- Si cambió el contrato: `docs/api-contract.yaml` actualizado y avisado en el informe final.
