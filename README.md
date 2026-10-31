# E-commerce Backend

API REST para una tienda de ropa: catálogo de productos con variantes (color y talla), gestión de usuarios con JWT, direcciones, pedidos con reserva de stock y panel de administración.

Construida con **Spring Boot 4.1.1**, **Java 17**, **Spring Security 7**, **Spring Data JPA** y **PostgreSQL**.

---

## Tabla de contenidos

- [Características](#características)
- [Stack](#stack)
- [Requisitos](#requisitos)
- [Instalación](#instalación)
- [Variables de entorno](#variables-de-entorno)
- [Ejecución](#ejecución)
- [Documentación de la API](#documentación-de-la-api)
- [Autenticación](#autenticación)
- [Endpoints](#endpoints)
- [Ejemplos de uso](#ejemplos-de-uso)
- [Ciclo de vida de un pedido](#ciclo-de-vida-de-un-pedido)
- [Datos iniciales](#datos-iniciales)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Pruebas](#pruebas)
- [Notas y limitaciones](#notas-y-limitaciones)

---

## Características

- CRUD de categorías, subcategorías, productos, variantes, colores, tallas, banners e imágenes.
- Registro e inicio de sesión con JWT (sesiones sin estado).
- Roles `ADMIN` y `USER`; el primer usuario registrado es administrador.
- Direcciones por usuario y pedidos con snapshot de cliente, entrega y precios.
- Reserva de stock al crear el pedido y descuento real al pasar a `EN_PREPARACION`.
- Expiración automática de pedidos pendientes.
- Enlace de WhatsApp generado con el resumen del pedido.
- Documentación interactiva con Swagger UI.
- Respuestas de error JSON uniformes.

## Stack

| Componente | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.1.1 |
| Spring Security | 7 (vía Boot) |
| Spring Data JPA / Hibernate | vía Boot |
| PostgreSQL | driver oficial |
| JJWT | 0.11.5 |
| springdoc-openapi | 3.1.0 |
| Lombok | vía Boot |
| Maven Wrapper | 3.10.0 |

## Requisitos

- **JDK 17 o superior** (`java -version`).
- **PostgreSQL** en ejecución.
- No hace falta instalar Maven: el proyecto incluye el wrapper (`mvnw` / `mvnw.cmd`).

## Instalación

1. Crear la base de datos (el nombre debe ir entre comillas por el guion):

   ```sql
   CREATE DATABASE "e-commerce";
   ```

2. Crear el archivo `.env` en la raíz del proyecto (ver [Variables de entorno](#variables-de-entorno)).

3. Compilar y ejecutar:

   ```bash
   # Windows
   .\mvnw.cmd spring-boot:run

   # Linux / macOS
   ./mvnw spring-boot:run
   ```

4. La API queda disponible en `http://localhost:8080`.

> **Importante:** `spring.jpa.hibernate.ddl-auto=create` hace que **cada arranque elimine y recree todas las tablas**, y luego se vuelve a ejecutar `data.sql`. Los usuarios, direcciones y pedidos existentes se pierden. No ejecutes la aplicación contra una base con datos que quieras conservar.

## Variables de entorno

El archivo `.env` de la raíz es obligatorio y está ignorado por Git. Se carga mediante `DotenvInitializer`, registrado como `EnvironmentPostProcessor` en `src/main/resources/META-INF/spring.factories`.

```dotenv
DB_HOST=localhost
DB_PORT=5432
DB_NAME=e-commerce
DB_USERNAME=postgres
DB_PASSWORD=postgres
SECRET_KEY=<clave-de-al-menos-32-bytes-en-base64>
PHONE_NUMBER=51999999999
```

| Variable | Obligatoria | Valor por defecto | Descripción |
|---|---|---|---|
| `DB_HOST` | No | `localhost` | Host de PostgreSQL |
| `DB_PORT` | No | `5432` | Puerto de PostgreSQL |
| `DB_NAME` | No | `ecommerce` | Nombre de la base de datos |
| `DB_USERNAME` | No | `postgres` | Usuario de la base de datos |
| `DB_PASSWORD` | No | `postgres` | Contraseña de la base de datos |
| `SECRET_KEY` | **Sí** | — | Clave usada para firmar los JWT (Base64) |
| `PHONE_NUMBER` | **Sí** | — | Número de WhatsApp para los enlaces de pedido |

También puedes definir estas variables directamente en el entorno del sistema; Spring las resuelve con `${...}`.

## Ejecución

```bash
# Desarrollo
.\mvnw.cmd spring-boot:run

# Empaquetar y ejecutar el JAR
.\mvnw.cmd clean package
java -jar target/ecommerce-backend-0.0.1-SNAPSHOT.jar

# Ejecutar pruebas
.\mvnw.cmd test

# Una sola prueba
.\mvnw.cmd test -Dtest=EcommerceBackendApplicationTests
```

En Linux/macOS usa `./mvnw` en lugar de `.\mvnw.cmd`.

## Documentación de la API

Con la aplicación en marcha:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Health check (Actuator): <http://localhost:8080/actuator/health>

## Autenticación

1. `POST /api/auth/register` crea el usuario y devuelve un token.
2. `POST /api/auth/login` autentica y devuelve un token.
3. Envía el token en cada petición protegida:

   ```http
   Authorization: Bearer <token>
   ```

El token dura **24 horas** (`jwt.expiration=86400000`). La API es *stateless*: no hay cookies ni sesiones.

- El **primer usuario registrado** obtiene el rol `ADMIN`; los siguientes obtienen `USER`.
- El email se normaliza a minúsculas y sin espacios.
- La contraseña debe tener entre 6 y 100 caracteres.
- El teléfono debe tener 9 dígitos y empezar por `9` (`^9[0-9]{8}$`).

## Endpoints

Base: `http://localhost:8080`

### Autenticación

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/auth/register` | Público |
| `POST` | `/api/auth/login` | Público |
| `GET` | `/api/auth/me` | Autenticado |

### Catálogo

Las lecturas (`GET`) son públicas. Las escrituras requieren rol `ADMIN`.

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/products` | Listar productos |
| `GET` | `/api/products/{id}` | Obtener producto |
| `POST` | `/api/products` | Crear producto |
| `PUT` | `/api/products/{id}` | Actualizar producto |
| `DELETE` | `/api/products/{id}` | Eliminar producto |
| `GET` | `/api/products/{productId}/variants` | Listar variantes |
| `GET` | `/api/products/{productId}/variants/{variantId}` | Obtener variante |
| `POST` | `/api/products/{productId}/variants` | Crear variante |
| `PUT` | `/api/products/{productId}/variants/{variantId}` | Actualizar variante |
| `DELETE` | `/api/products/{productId}/variants/{variantId}` | Eliminar variante |
| `GET` | `/api/categories` | Listar categorías |
| `GET` | `/api/categories/{id}` | Obtener categoría |
| `POST` | `/api/categories` | Crear categoría |
| `PUT` | `/api/categories/{id}` | Actualizar categoría |
| `DELETE` | `/api/categories/{id}` | Eliminar categoría |
| `GET` | `/api/categories/{categoryId}/subcategories` | Listar subcategorías |
| `POST` | `/api/categories/{categoryId}/subcategories` | Crear subcategoría |
| `PUT` | `/api/categories/{categoryId}/subcategories/{subCategoryId}` | Actualizar subcategoría |
| `DELETE` | `/api/categories/{categoryId}/subcategories/{subCategoryId}` | Eliminar subcategoría |
| `GET` | `/api/colors` · `/api/colors/{id}` | Listar / obtener colores |
| `POST` · `PUT` · `DELETE` | `/api/colors` · `/api/colors/{id}` | Administrar colores |
| `GET` | `/api/sizes` · `/api/sizes/{id}` | Listar / obtener tallas |
| `POST` · `PUT` · `DELETE` | `/api/sizes` · `/api/sizes/{id}` | Administrar tallas |
| `GET` | `/api/banners` · `/api/banners/{id}` | Listar / obtener banners |
| `POST` · `PUT` | `/api/banners` · `/api/banners/{id}` | Crear / actualizar banner (`multipart/form-data`, campo `file`) |
| `PATCH` | `/api/banners/{id}/active?active=true` | Activar / desactivar banner |
| `DELETE` | `/api/banners/{id}` | Eliminar banner |
| `GET` | `/api/images` · `/api/images/{id}` | Listar / obtener imágenes |
| `POST` · `PUT` | `/api/images` · `/api/images/{id}` | Crear / actualizar imagen (`multipart/form-data`, campos `file` y `productId`) |
| `DELETE` | `/api/images/{id}` | Eliminar imagen |

### Usuarios y direcciones

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/users` | `ADMIN` |
| `GET` | `/api/users/{id}` | `ADMIN` |
| `PUT` | `/api/users/{id}` | `ADMIN` |
| `DELETE` | `/api/users/{id}` | `ADMIN` |
| `GET` | `/api/users/{userId}/addresses` | Autenticado |
| `GET` | `/api/users/{userId}/addresses/{id}` | Autenticado |
| `POST` | `/api/users/{userId}/addresses` | Autenticado |
| `PUT` | `/api/users/{userId}/addresses/{id}` | Autenticado |
| `DELETE` | `/api/users/{userId}/addresses/{id}` | Autenticado |

No existe `POST /api/users`: los usuarios se crean con `/api/auth/register`.

### Pedidos

| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/orders` | Autenticado |
| `GET` | `/api/orders/my` | Autenticado |
| `GET` | `/api/orders/my/{orderId}` | Autenticado |
| `GET` | `/api/admin/orders?status=PENDIENTE,EN_PREPARACION` | `ADMIN` |
| `GET` | `/api/admin/orders/{orderId}` | `ADMIN` |
| `PUT` | `/api/admin/orders/{orderId}/status` | `ADMIN` |

`GET /api/admin/orders` sin parámetros devuelve los pedidos activos (`PENDIENTE` y `EN_PREPARACION`).

Cualquier ruta no registrada explícitamente en `SecurityConfig` es rechazada (`anyRequest().denyAll()`): **401** sin token y **403** con token.

## Ejemplos de uso

### Registro

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "name": "Ana",
  "lastName": "Pérez",
  "email": "ana@example.com",
  "password": "secreto123",
  "phone": "987654321"
}
```

Respuesta `201 Created`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "name": "Ana",
    "lastName": "Pérez",
    "email": "ana@example.com",
    "phone": "987654321",
    "role": "ADMIN"
  }
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "ana@example.com",
  "password": "secreto123"
}
```

### Crear una dirección

```http
POST /api/users/1/addresses
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "province": "Lima",
  "department": "Lima",
  "district": "Miraflores",
  "streetAddress": "Av. Larco 123"
}
```

### Crear un pedido

```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "addressId": 1,
  "orderItems": [
    { "variantId": 1, "quantity": 2 },
    { "variantId": 5, "quantity": 1 }
  ]
}
```

El backend calcula el total, guarda los snapshots y reserva el stock. La respuesta incluye `orderNumber`, `status`, `expiresAt`, los items y `whatsappUrl`.

### Cambiar el estado de un pedido (admin)

```http
PUT /api/admin/orders/1/status
Authorization: Bearer <admin-token>
Content-Type: application/json
```

```json
{ "status": "EN_PREPARACION" }
```

## Ciclo de vida de un pedido

```
PENDIENTE ──> EN_PREPARACION ──> TERMINADO
    │                │
    ├──> CANCELADO <─┘
    └──> EXPIRADO
```

| Transición | Efecto sobre el stock |
|---|---|
| `PENDIENTE -> EN_PREPARACION` | Consume la reserva y descuenta el stock real |
| `PENDIENTE -> CANCELADO` / `EXPIRADO` | Libera la reserva |
| `EN_PREPARACION -> CANCELADO` | Restaura el stock real |

- Al crear un pedido solo se incrementa `reservedStock`; el stock real no se toca.
- La disponibilidad es `stock - reservedStock`.
- `OrderExpirationJob` se ejecuta cada hora y expira los pedidos `PENDIENTE` transcurridas **6 horas** (`expiracion_horas`), liberando sus reservas.
- `ProductVariant` usa `@Version` para control de concurrencia optimista.

## Datos iniciales

`src/main/resources/data.sql` se ejecuta en cada arranque y carga:

- 4 categorías y 12 subcategorías.
- 8 colores.
- 12 tallas (alfabéticas y numéricas).
- 12 productos de ejemplo.
- 30 variantes con stock inicial.
- Ajuste de las secuencias identity (`setval`) tras insertar IDs explícitos.

**No** se crean usuarios: regístrate con `/api/auth/register` para obtener la primera cuenta `ADMIN`.

## Estructura del proyecto

```
src/main/java/com/imilla/ecommerce/ecommerce_backend/
├── auth/            # Login, registro y respuesta JWT
├── config/          # Seguridad, CORS y manejadores de error de seguridad
├── controller/      # Endpoints REST
├── dto/
│   ├── request/     # DTOs de entrada (records con validación)
│   └── response/    # DTOs de salida
├── entity/          # Entidades JPA
├── exception/       # Excepciones y GlobalExceptionHandler
├── jwt/             # Servicio y filtro JWT
├── repository/      # Repositorios Spring Data
├── service/         # Lógica de negocio
├── DotenvInitializer.java
└── EcommerceBackendApplication.java
```

Recursos:

- `src/main/resources/application.properties` — configuración.
- `src/main/resources/data.sql` — catálogo inicial.
- `src/main/resources/META-INF/spring.factories` — registro del cargador de `.env`.

## Pruebas

```bash
.\mvnw.cmd test
```

Solo existe `EcommerceBackendApplicationTests#contextLoads`, que levanta el contexto completo. No usa H2 ni Testcontainers, por lo que **necesita PostgreSQL accesible y el `.env`**, y **recrea el esquema** al ejecutarse. No lo corras contra una base con datos reales.

## Notas y limitaciones

- **Sin migraciones**: no hay Flyway ni Liquibase; el esquema se genera con Hibernate en modo `create` y los datos se pierden en cada arranque. Si necesitas persistencia, cambia a `update`/`validate` y añade migraciones.
- **CORS fijo**: solo se permite el origen `http://localhost:4200` (frontend Angular). Ajusta `CorsConfig` para otros orígenes.
- **Imágenes en Base64**: se guardan en la base de datos, no en disco ni en un CDN. Solo se aceptan JPG y PNG.
- **Inconsistencia de content-type**: al crear imágenes se valida `image/jpg`, pero los navegadores envían `image/jpeg`; al actualizar sí se acepta `image/jpeg`. Un JPEG real puede ser rechazado al crear.
- **`OrderStockService` está vacío**: toda la lógica de stock vive en `OrderService`.
- **Sin CI, linter ni formateador** configurados; la compilación es la única verificación automática.
- **Idioma**: comentarios, Javadoc y mensajes de error están en español.
