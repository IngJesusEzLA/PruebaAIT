# AITPrueba — Sistema de Gestión de Transporte

Aplicación distribuida desarrollada con **Spring Boot `3.5.0`** y **Spring Cloud `2025.0.0`** para registrar conductores y órdenes de transporte, consultar órdenes mediante filtros combinados y asignar conductores con sus documentos PDF e imágenes de evidencia.

## Arquitectura

El repositorio está organizado en los siguientes módulos:

| Módulo / Servicio | Puerto | Responsabilidad |
| --- | --- | --- |
| **`commons`** | — | Biblioteca compartida con DTOs, excepciones, manejadores de seguridad (`ProblemAuthentication`, `ProblemAccessDeniedHandler`), utilidades, cliente OpenFeign (`DriverClient`) y el enum `StatusOrder`. |
| **`eureka`** | `8761` | Servidor de registro y descubrimiento de servicios (Spring Cloud Netflix Eureka). |
| **`auth`** | `9000` | Servidor de autorización OAuth2 / emisor de tokens JWT y endpoint JWKS. |
| **`gateway`** | `8080` | API Gateway (Spring Cloud Gateway WebFlux) que enruta `/api/order/**` y `/api/driver/**` con balanceo vía Eureka. |
| **`driver`** | `8082` | Alta, listado de activos y consulta de conductores. |
| **`order`** | `8081` | Gestión de órdenes, búsqueda con filtros y asignaciones con adjuntos (mantenidas dentro de este servicio). |
| **`postgres`** | `5433` (host) / `5432` (contenedor) | Base de datos PostgreSQL `16` (`logistictransport_db`). |

La comunicación entre **`order`** y **`driver`** se realiza mediante **OpenFeign**. Cada servicio conserva sus propias entidades y repositorios; la asignación almacena el UUID remoto del conductor sin crear una llave foránea entre ambos servicios.

## Tecnologías y Requisitos

- **Java:** `17` o posterior
- **Maven:** `3.6.3` o posterior (en Docker se usa `3.9.9`)
- **Base de datos:** PostgreSQL `16` (`spring.jpa.hibernate.ddl-auto=validate`)
- **Contenedores:** Docker y Docker Compose (opcionales para ejecución local, recomendados para levantar toda la pila)
- **Frameworks y librerías:** Spring Boot `3.5.0`, Spring Cloud `2025.0.0`, Spring Data JPA, Spring Security / OAuth2 Resource Server (JWT), Jakarta Validation (`@Valid`), SpringDoc OpenAPI / Swagger (`2.8.13`), JUnit 5, Mockito y logging estructurado (`logstash`).

## Funcionalidades

### Órdenes
- Crear una orden con `origin` y `destination`. Se genera un UUID y comienza en estado `CREATED`.
- Consultar una orden por UUID.
- Buscar órdenes combinando filtros opcionales: estado, rango de fecha de creación, origen y destino.
- Cambiar el estado siguiendo las reglas de `StatusOrder` (compartidas desde `commons`).
- Validar origen y destino: ambos son obligatorios, tienen límite de longitud y no pueden ser iguales.

**Transiciones permitidas:**

| Estado actual | Estados siguientes |
| --- | --- |
| `CREATED` | `IN_TRANSIT`, `CANCELLED` |
| `IN_TRANSIT` | `DELIVERED`, `CANCELLED` |
| `DELIVERED` | Ninguno |
| `CANCELLED` | Ninguno |

Los filtros de `origin` y `destination` buscan texto contenido sin distinguir mayúsculas. Los límites de fecha se reciben en formato ISO-8601 (`from` es inclusivo y `to` exclusivo). Los valores de texto vacíos se omiten.

### Conductores
- Registrar un conductor con nombre y número de licencia; inicia activo (`active = true`).
- Listar conductores activos.
- Consultar un conductor por UUID.
- Impedir números de licencia duplicados.

### Asignaciones y Archivos
- Asignar un conductor **activo** a una orden en estado **`CREATED`**.
- Permitir una sola asignación por orden.
- Adjuntar un archivo **PDF** (hasta `10 MB`) y una imagen **PNG/JPG** (hasta `5 MB`).
- Validar extensión, tipo declarado y firma inicial (magic bytes) del archivo.
- Guardar los archivos como `BYTEA` en PostgreSQL. La consulta de asignación devuelve los UUIDs y nombres de archivo, no el contenido binario.

## Seguridad (JWT)

- **`auth`** emite tokens JWT y expone las llaves públicas en `/oauth2/jwks`.
- **`driver`** y **`order`** actúan como **OAuth2 Resource Servers** stateless (`SessionCreationPolicy.STATELESS`, CSRF deshabilitado).
- **Rutas públicas:** `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**`, `/error` y peticiones `OPTIONS`.
- **Autorización por rol** (claim `roles` en el JWT):
  - `GET /api/**` → requiere rol `USER` o `ADMIN`.
  - Resto de operaciones en `/api/**` (`POST`, `PUT`, `PATCH`, `DELETE`) → requiere rol `ADMIN`.
  - Cualquier otra ruta → denegada por defecto (`denyAll()`).

## API REST

Las URLs siguientes muestran las rutas directas de cada servicio. El **Gateway** (`http://localhost:8080`) también enruta `/api/order/**` y `/api/driver/**`.

| Método | Ruta | Rol | Función |
| --- | --- | --- | --- |
| `POST` | `/api/order` | `ADMIN` | Crear una orden |
| `GET` | `/api/order/{id}` | `USER` / `ADMIN` | Consultar una orden por UUID |
| `GET` | `/api/order/buscar` | `USER` / `ADMIN` | Buscar órdenes con filtros opcionales |
| `PATCH` | `/api/order/{id}/status?status=IN_TRANSIT` | `ADMIN` | Cambiar el estado |
| `POST` | `/api/order/{orderId}/assignment` | `ADMIN` | Asignar conductor |
| `GET` | `/api/order/{orderId}/assignment` | `USER` / `ADMIN` | Consultar asignación y nombres de archivo |
| `PUT` | `/api/order/{orderId}/assignment/pdf` | `ADMIN` | Cargar PDF (multipart `file`) |
| `PUT` | `/api/order/{orderId}/assignment/image` | `ADMIN` | Cargar imagen (multipart `file`) |
| `POST` | `/api/driver` | `ADMIN` | Registrar conductor |
| `GET` | `/api/driver` | `USER` / `ADMIN` | Listar conductores activos |
| `GET` | `/api/driver/{id}` | `USER` / `ADMIN` | Consultar conductor por UUID |

### Ejemplos de Uso

*(Incluye el header `Authorization: Bearer <TOKEN_JWT>` en todas las peticiones a `/api/**`.)*

**Crear orden:**
```http
POST http://localhost:8081/api/order
Authorization: Bearer <TOKEN_JWT>
Content-Type: application/json
```
```json
{
  "origin": "Almacen Central CDMX",
  "destination": "Sucursal Guadalajara"
}
```

**Buscar órdenes por varios criterios:**
```http
GET http://localhost:8081/api/order/buscar?status=CREATED&from=2026-12-01T00:00:00Z&to=2027-01-01T00:00:00Z&origin=cdmx&destination=guadalajara
Authorization: Bearer <TOKEN_JWT>
```

**Asignar conductor a una orden `CREATED`:**
```http
POST http://localhost:8081/api/order/{orderId}/assignment
Authorization: Bearer <TOKEN_JWT>
Content-Type: application/json
```
```json
{
  "driverId": "UUID-del-conductor-activo"
}
```

**Subir archivos con `curl`:**
```bash
curl -X PUT "http://localhost:8081/api/order/ORDER_ID/assignment/pdf" \
  -H "Authorization: Bearer <TOKEN_JWT>" \
  -F "file=@guia.pdf"

curl -X PUT "http://localhost:8081/api/order/ORDER_ID/assignment/image" \
  -H "Authorization: Bearer <TOKEN_JWT>" \
  -F "file=@evidencia.jpg"
```

## PostgreSQL y Migraciones

El archivo `schema-postgresql.sql` contiene el esquema completo para las tablas `driver`, `orders` y `order_assignments`.

Si ya existen las tablas `driver` y `orders`, aplica estas migraciones en la base correspondiente:
1. `order/src/main/resources/db/migration/V1__order_assignments.sql` en la base de `order`.
2. `driver/src/main/resources/db/migration/V1__unique_driver_license.sql` en la base de `driver`. Si existen licencias duplicadas, corrígelas antes de crear el índice único.

Los servicios utilizan `spring.jpa.hibernate.ddl-auto=validate`: validan el esquema al arrancar pero no crean ni modifican tablas. Si `order` no inicia indicando que falta `order_assignments`, aplica la migración y reinicia el servicio.

## Configuración de Variables de Entorno

Copia `.env.example` a `.env` en la raíz del proyecto y sustituye `DB_PASS`:

```dotenv
# Base de datos (usa 'postgres' en Docker Compose; usa 'localhost' en local)
POSTGRES_DB=logistictransport_db
POSTGRES_PORT=5433
DB_URL=jdbc:postgresql://postgres:5432/logistictransport_db
DB_USER=admin
DB_PASS=CAMBIAR_ESTA_CLAVE

# Puertos de servicios
EUREKA_PORT=8761
GATEWAY_PORT=8080
ORDER_PORT=8081
DRIVER_PORT=8082
AUTH_PORT=9000

# Seguridad / JWT
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=http://auth:9000
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI=http://auth:9000/oauth2/jwks
```

## Compilar y Ejecutar Pruebas

Desde PowerShell, en la raíz del proyecto:
```powershell
.\build-and-test.ps1
```

El script instala primero `commons`. Las pruebas unitarias usan **JUnit 5** y **Mockito** y no requieren PostgreSQL en ejecución.

**Cobertura unitaria incluida (19 pruebas):**
- **`commons`:** reglas del enum compartido `StatusOrder`.
- **`driver`:** creación y validaciones de conductores y operaciones del servicio.
- **`order`:** creación de órdenes, transiciones, filtros, asignaciones y validación de archivos.

También puedes compilar manualmente con Maven:
```bash
mvn -B -f commons/pom.xml -DskipTests install
mvn -B -f eureka/pom.xml -DskipTests package
mvn -B -f auth/pom.xml -DskipTests package
mvn -B -f driver/pom.xml -DskipTests package
mvn -B -f order/pom.xml -DskipTests package
mvn -B -f gateway/pom.xml -DskipTests package
```

## Arranque Local

Inicia los servicios en este orden:
1. **Eureka:** `http://localhost:8761`
2. **Auth:** `http://localhost:9000`
3. **Driver:** `http://localhost:8082`
4. **Order:** `http://localhost:8081`
5. **Gateway:** `http://localhost:8080`

## Despliegue con Docker Compose

Después de completar `.env`, desde la raíz ejecuta:

```bash
docker compose config
docker compose up -d --build
```

Para revisar el estado y los logs:
```bash
docker compose ps
docker compose logs -f gateway
```

Para detener los contenedores (agrega `-v` solo si deseas borrar el volumen `postgres_data` y reinicializar `schema-postgresql.sql`):
```bash
docker compose down
```

## Documentación OpenAPI / Swagger

- **Dashboard de Eureka:** `http://localhost:8761`
- **Swagger UI (`order`):** `http://localhost:8081/swagger-ui.html`
- **Swagger UI (`driver`):** `http://localhost:8082/swagger-ui.html`

## Respuestas de Error y Logging

El manejo de excepciones se centraliza con `@ControllerAdvice` y handlers de seguridad bajo el estándar **Problem Details**:

- **`400`**: datos o parámetros inválidos.
- **`401` / `403`**: token JWT ausente, inválido o sin el rol requerido.
- **`404`**: orden o conductor no encontrado.
- **`409`**: transición no permitida, orden no asignable, conductor inactivo, licencia duplicada o asignación existente.
- **`503`**: `driver` no disponible para validar el conductor.

Para diagnosticar una asignación, confirma que el UUID existe en `driver`, que el conductor está activo, que la orden continúa en `CREATED` y que `driver` está registrado correctamente en Eureka. Los servicios emiten logs estructurados en formato JSON (`logstash`).