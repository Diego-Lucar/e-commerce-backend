# AGENTS.md

Spring Boot 4.1.1 REST backend for a clothing e-commerce store. Java 17, Maven wrapper, PostgreSQL, JWT auth. Layered packages under `com.imilla.ecommerce.ecommerce_backend`.

## Commands

- Maven is **not** on PATH; always use the wrapper: `.\mvnw.cmd ...` (Windows) or `./mvnw ...`.
- Build: `.\mvnw.cmd clean package` (pom targets Java 17; any JDK 17+ works).
- Run: `.\mvnw.cmd spring-boot:run` — requires `.env` and a reachable PostgreSQL.
- All tests: `.\mvnw.cmd test`; single test: `.\mvnw.cmd test -Dtest=EcommerceBackendApplicationTests`.
- No lint, formatter, CI, or static-analysis config exists; compilation is the only gate.
- The only test is `contextLoads` (no H2/Testcontainers/mocks), so it boots the full context and needs a live DB — it cannot run offline.

## Data safety — read before running anything

- `spring.jpa.hibernate.ddl-auto=create` plus `spring.sql.init.mode=always`: **every startup drops and recreates all tables**, then reruns `data.sql`. Existing users, addresses and orders are destroyed. Never run the app/tests against a DB whose data matters.
- `data.sql` seeds only the catalog (categories, subcategories, colors, sizes, products, variants) and resets identity sequences. It seeds no users.
- First account registered via `POST /api/auth/register` becomes `ADMIN`; all later ones become `USER` (`AuthService` checks `userRepository.count() == 0`). Register before testing admin endpoints.
- Table names are irregular/Spanish and referenced by `data.sql`: `talla` (Size), `colors`, `products`, `product_variant`, `sub_category`, `category`, `orders`, `order_items`, `image`, `banners`. Renaming an entity/table requires updating `data.sql` and its `setval(...)` calls.

## Config / environment

- Root `.env` is gitignored but required: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `SECRET_KEY`, `PHONE_NUMBER`. `SECRET_KEY` and `PHONE_NUMBER` have no defaults in `application.properties`, so startup fails without them.
- `.env` is loaded by `DotenvInitializer`, registered as an `EnvironmentPostProcessor` in `src/main/resources/META-INF/spring.factories` — not by a Spring config import.
- CORS only allows `http://localhost:4200` (Angular frontend).
- Swagger UI at `/swagger-ui.html`, OpenAPI at `/v3/api-docs`.

## Architecture notes

- Flow is `controller -> service -> repository`; request/response DTOs are records in `dto/request` and `dto/response`. `auth` is a separate feature package (controller, service, response) rather than living in `controller`/`service`.
- Security is stateless JWT (`JwtAuthenticationFilter` + `SecurityConfig`). The final rule is `denyAll()`, so **every new endpoint must be explicitly listed** in `SecurityConfig`; otherwise it returns 403.
- `AuthenticationManager` is declared manually because Spring Boot 4 / Security 7 no longer auto-publish it, and `AuthService` injects it.
- Order states: `PENDIENTE -> EN_PREPARACION | CANCELADO | TERMINADO`, `EN_PREPARACION -> TERMINADO | CANCELADO`; `TERMINADO`, `EXPIRADO`, `CANCELADO` are terminal. Creating an order only increments `reservedStock`; real stock is deducted on `EN_PREPARACION`. `ProductVariant.@Version` handles concurrent reservations.
- `OrderExpirationJob` runs hourly (`@EnableScheduling` on the main class) and expires pending orders after `expiracion_horas = 6`. Javadoc mentions 48 hours — the constant is authoritative.
- `OrderStockService` is an empty stub; stock rules live in `OrderService`.

## Conventions

- Code comments, Javadoc, exception messages and API error text are in Spanish — match that when editing.
- Controllers return `ResponseEntity` with explicit status codes; validate request bodies with `@Valid`; errors are normalized by `GlobalExceptionHandler` (400/401/404/409).
- Never expose entities from controllers — map to response DTOs. Keep JPA relations `LAZY`.
- Repo-local Java skills live in `.agents/skills/` (`java-springboot`, `java-coding-standards`, `java-docs`); load them for larger Java changes.
