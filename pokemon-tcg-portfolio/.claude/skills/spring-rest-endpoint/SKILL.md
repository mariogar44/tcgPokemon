---
name: spring-rest-endpoint
description: Receta para añadir un endpoint REST en el backend Spring Boot de pokemon-tcg-portfolio (controlador, DTO record con validación, servicio, repositorio, seguridad, caché y tests MockMvc) respetando las convenciones de CLAUDE.md y el contrato docs/api-contract.yaml. Úsala cuando se pida "crea el endpoint", "expón /api/...", "añade la ruta" o "implementa este endpoint del contrato".
---

# Añadir un endpoint REST (backend Spring Boot)

## Antes de escribir código
1. Abre `docs/api-contract.yaml` y localiza el endpoint. **El contrato manda**: ruta, método,
   códigos, forma del JSON y errores. Si el endpoint no está en el contrato, primero se añade allí.
2. Comprueba si ya existe el recurso (entidad, repositorio, servicio). No dupliques lógica.
3. Si necesitas columnas nuevas, la migración es un fichero **nuevo**:
   `src/main/resources/db/migration/V{n}__descripcion.sql`. Nunca edites una ya aplicada.
4. Si el endpoint toca datos de TCG Collectors, pasa por `TcgCollectorsClient`. Nunca llames a la
   API externa desde el controlador o el servicio.

## Orden de capas
`Controller` → `Service` → `Repository`. El controlador no contiene reglas de negocio ni acceso a
datos. Dependencias por constructor (prohibido `@Autowired` en campo).

## 1. DTOs como records

```java
// Paquete: com.pokeportfolio.<feature>.api (o .dto)
public record CreatePortfolioRequest(
        @NotBlank @Size(max = 80) String name,
        @NotEmpty List<@NotBlank String> cardIds) {
}

public record PortfolioResponse(
        Long id,
        String name,
        Instant createdAt) {
}
```

- Un DTO de entrada y otro de salida. **Nunca** devuelvas la entidad JPA.
- Validación con Bean Validation en el record; el controlador solo lleva `@Valid`.
- Sin `any`-style: campos tipados, sin `Map<String, Object>` salvo que el contrato lo exija.

## 2. Servicio

```java
@Service
public class PortfolioService {

    private final PortfolioRepository repository;

    public PortfolioService(PortfolioRepository repository) { // inyección por constructor
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PortfolioResponse findById(Long id, Long userId) {
        Portfolio entity = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("portfolio", id));
        return toResponse(entity);
    }
}
```

- Regla de propiedad: si el recurso no es del usuario autenticado → **403**; si no existe → **404**.
  No filtres esto en el controlador.
- `@Transactional(readOnly = true)` en lecturas.
- Errores de negocio: excepciones propias (`ResourceNotFoundException`,
  `ExternalServiceUnavailableException`) lanzadas desde el servicio.

## 3. Controlador

```java
@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {

    private final PortfolioService service;

    public PortfolioController(PortfolioService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public PortfolioResponse findById(@PathVariable Long id, @AuthenticationPrincipal JwtUser user) {
        return service.findById(id, user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PortfolioResponse create(@Valid @RequestBody CreatePortfolioRequest request,
                                    @AuthenticationPrincipal JwtUser user) {
        return service.create(request, user.id());
    }
}
```

- Rutas bajo `/api/...`, sustantivos en plural, sin verbos.
- Códigos: `200` lectura, `201` creación, `204` borrado, `400` validación, `401` sin token,
  `403` recurso ajeno, `404` inexistente, `409` conflicto, `503` fallo de proveedor externo.
- Sin `try/catch` en el controlador: los errores los mapea el `@RestControllerAdvice`.

## 4. Seguridad (default-deny)
- Todo endpoint nuevo queda protegido por defecto. Si añades una ruta pública (p. ej. `/api/auth/login`),
  ábrela **explícitamente** en `SecurityConfig` y solo esa.
- Rate limiting: `/api/auth/**` 10 req/min por IP; endpoints de mercado 30 req/min por usuario.
- Nunca loguees el token, la contraseña ni la clave de TCG Collectors.

## 5. Caché (solo datos de mercado)
- Ventas/precio: Caffeine TTL 5 min. Búsqueda de catálogo: TTL 1 hora.
- La caché va en el servicio o en el adapter, nunca en el controlador.
- Timeouts del cliente externo: connect 3s, read 10s. `429`/`5xx`/timeout → `503` con mensaje claro.

## 6. Errores
`ErrorResponse` se construye solo en el `@RestControllerAdvice` y su forma debe coincidir con
`api-contract.yaml`. No inventes campos nuevos de error sin actualizar el contrato.

## 7. Tests (obligatorios: caso feliz + error)

```java
@WebMvcTest(PortfolioController.class)
class PortfolioControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean PortfolioService service;

    @Test
    void devuelve_200_con_portfolio() throws Exception {
        given(service.findById(1L, 7L)).willReturn(new PortfolioResponse(1L, "Mi colección", Instant.now()));

        mockMvc.perform(get("/api/portfolios/1").with(jwt().jwt(j -> j.subject("7"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mi colección"));
    }

    @Test
    void devuelve_404_si_no_existe() throws Exception {
        given(service.findById(99L, 7L)).willThrow(new ResourceNotFoundException("portfolio", 99L));

        mockMvc.perform(get("/api/portfolios/99").with(jwt().jwt(j -> j.subject("7"))))
                .andExpect(status().isNotFound());
    }
}
```

- Un test por endpoint: caso feliz + al menos un error (validación, 401/403/404).
- Servicio con reglas propias → test unitario con Mockito.
- JUnit 5 + Mockito + MockMvc. Sin tests que llamen a la API real de TCG Collectors.

## Definición de done
- [ ] Endpoint implementado en las tres capas, sin lógica en el controlador.
- [ ] DTOs son records con validación; no se expone ninguna entidad JPA.
- [ ] Migración nueva si hubo cambio de esquema (y ninguna migración antigua tocada).
- [ ] Seguridad por defecto; rutas públicas abiertas explícitamente y justificadas.
- [ ] Errores mapeados a `ErrorResponse` con los códigos del contrato.
- [ ] Tests de caso feliz y error añadidos.
- [ ] `docs/api-contract.yaml` actualizado si cambió la forma del JSON, y avisado en el informe.
- [ ] `cd backend && mvn -q verify` en verde (o constancia explícita de que el toolchain faltó).

## Anti-patrones prohibidos
- `@Autowired` en campo.
- Devolver `Entity` desde el controlador.
- Llamar a TCG Collectors fuera de `TcgCollectorsClient`.
- Clave de API o secreto en código, logs o respuesta.
- Editar una migración Flyway ya aplicada.
- Endpoint sin test.
- Cambiar el JSON sin tocar `api-contract.yaml`.
