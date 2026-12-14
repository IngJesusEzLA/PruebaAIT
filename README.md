# AITPrueba — Sistema de gestión de transporte

Aplicación distribuida con Spring Boot para registrar conductores y órdenes de transporte, consultar órdenes mediante filtros y asignar conductores con sus documentos e imágenes.

## Arquitectura

El repositorio contiene estos módulos:

- **commons**: biblioteca compartida con DTO, excepciones, utilidades, clientes internos y el enum `StatusOrder`.
- **eureka**: registro y descubrimiento de servicios.
- **gateway**: punto de entrada HTTP que enruta las APIs de Driver y Order.
- **driver**: alta y consulta de conductores.
- **order**: gestión de órdenes, búsqueda y asignaciones. Las asignaciones se mantienen dentro de este servicio; no se crea otro servicio.

La comunicación de Order con Driver usa Feign. Cada servicio conserva sus propias entidades y repositorios. La asignación almacena el UUID remoto del conductor y no crea una llave foránea entre las bases de ambos servicios.

## Tecnologías y requisitos

- Java 17 o posterior.
- Maven 3.6.3 o posterior.
- PostgreSQL.
- Docker y Docker Compose, opcionales para ejecutar los contenedores.
- Spring Boot 3.5, Spring Cloud 2025.0, Spring Data JPA, Jakarta Validation, OpenAPI/Swagger, JUnit 5 y Mockito.

## Funcionalidades

### Órdenes

- Crear una orden con origen y destino. Se genera un UUID y comienza en estado `CREATED`.
- Consultar una orden por UUID.
- Buscar órdenes combinando filtros opcionales de estado, fecha de creación, origen y destino.
- Cambiar el estado de acuerdo con las reglas de `StatusOrder`, compartidas desde `commons`.
- Validar origen y destino: ambos son obligatorios, tienen límite de longitud y no pueden ser iguales.

Transiciones permitidas:

| Estado actual | Estados siguientes |
| --- | --- |
| `CREATED` | `IN_TRANSIT`, `CANCELLED` |
| `IN_TRANSIT` | `DELIVERED`, `CANCELLED` |
| `DELIVERED` | Ninguno |
| `CANCELLED` | Ninguno |

Los filtros de origen y destino buscan texto contenido, sin distinguir mayúsculas. Los límites de fecha se reciben en formato ISO-8601; `from` es inclusivo y `to` exclusivo. Los valores de texto vacíos se omiten.

### Conductores

- Registrar un conductor con nombre y número de licencia; inicia activo.
- Listar conductores activos.
- Consultar un conductor por UUID.
- Impedir números de licencia duplicados.

### Asignaciones y archivos

- Asignar un conductor activo a una orden en estado `CREATED`.
- Permitir una sola asignación por orden.
- Adjuntar un PDF de hasta 10 MB y una imagen PNG/JPG de hasta 5 MB.
- Validar extensión, tipo declarado y firma inicial del archivo.
- Guardar los archivos como `BYTEA` en PostgreSQL. La consulta de asignación devuelve los nombres de archivos y los UUID, no el contenido binario.

## API

Las URLs siguientes muestran las rutas del servicio directamente. El Gateway también enruta `/api/order/**` y `/api/driver/**`.

| Método | Ruta | Función |
| --- | --- | --- |
| `POST` | `/api/order` | Crear una orden |
| `GET` | `/api/order/{id}` | Consultar una orden |
| `GET` | `/api/order/buscar` | Buscar órdenes con filtros opcionales |
| `PATCH` | `/api/order/{id}/status?status=IN_TRANSIT` | Cambiar el estado |
| `POST` | `/api/order/{orderId}/assignment` | Asignar conductor |
| `GET` | `/api/order/{orderId}/assignment` | Consultar asignación y nombres de archivo |
| `PUT` | `/api/order/{orderId}/assignment/pdf` | Cargar PDF, multipart `file` |
| `PUT` | `/api/order/{orderId}/assignment/image` | Cargar imagen, multipart `file` |
| `POST` | `/api/driver` | Registrar conductor |
| `GET` | `/api/driver` | Listar conductores activos |
| `GET` | `/api/driver/{id}` | Consultar conductor por UUID |

### Ejemplos

Crear orden:

```http
POST http://localhost:8081/api/order
Content-Type: application/json
```

```json
{
  "origin": "Almacen Central CDMX",
  "destination": "Sucursal Guadalajara"
}
```

Buscar por varios criterios:

```text
GET http://localhost:8081/api/order/buscar?status=CREATED&from=2026-12-01T00:00:00Z&to=2027-01-01T00:00:00Z&origin=cdmx&destination=guadalajara
```

Asignar conductor a una orden `CREATED`:

```http
POST http://localhost:8081/api/order/{orderId}/assignment
Content-Type: application/json
```

```json
{
  "driverId": "UUID-del-conductor-activo"
}
```

Subir archivos con `curl`:

```bash
curl -X PUT "http://localhost:8081/api/order/ORDER_ID/assignment/pdf" \
  -F "file=@guia.pdf"

curl -X PUT "http://localhost:8081/api/order/ORDER_ID/assignment/image" \
  -F "file=@evidencia.jpg"
```

## PostgreSQL

El archivo `schema-postgresql.sql` contiene el esquema completo para las tablas `driver`, `orders` y `order_assignments`.

Si ya tienes las tablas `driver` y `orders`, aplica estas migraciones en la base correspondiente:

1. `order/src/main/resources/db/migration/V1__order_assignments.sql` en la base de Order.
2. `driver/src/main/resources/db/migration/V1__unique_driver_license.sql` en la base de Driver. Si hay licencias duplicadas, corrígelas antes de crear el índice único.

Las aplicaciones usan `spring.jpa.hibernate.ddl-auto=validate`: validan el esquema al arrancar, pero no crean ni modifican las tablas. Si Order no inicia y el log indica que falta `order_assignments`, aplica la migración de Order y reinicia el servicio.

## Configuración local

Copia `.env.example` a `.env` en la raíz y sustituye los valores de ejemplo por los de tu entorno. Variables de base de datos y puertos:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/logistictransport_db
DB_USER=admin
DB_PASS=CAMBIAR
ORDER_PORT=8081
DRIVER_PORT=8082
DRIVER_SERVICE_URL=http://localhost:8082
EUREKA_URL=http://localhost:8761/eureka
```

## Compilar y ejecutar pruebas

Desde PowerShell, en la raíz del proyecto:

```powershell
.\build-and-test.ps1
```

El script instala primero `commons`. Las pruebas usan JUnit 5 y Mockito; no necesitan una base PostgreSQL en ejecución.

Cobertura unitaria incluida:

- `commons`: reglas del enum compartido.
- `driver`: creación y validaciones de conductores, y operaciones del servicio.
- `order`: creación de órdenes, transiciones, filtros, asignaciones y validación de archivos.

Total actual: 19 pruebas unitarias. Los módulos `eureka` y `gateway` se compilan en el mismo flujo.

## Arranque local

Inicia los servicios en este orden:

1. Eureka — `http://localhost:8761`
2. Driver — `http://localhost:8082`
3. Order — `http://localhost:8081`
4. Gateway — `http://localhost:8080`


## Docker Compose

Después de compilar los módulos y completar `.env`, desde la raíz ejecuta:

```bash
docker compose up --build
```

## Respuestas de error

Los errores de validación usan Problem Details:

- `400`: datos o parámetros inválidos.
- `404`: orden o conductor no encontrado.
- `409`: transición no permitida, orden no asignable, conductor inactivo, duplicado o asignación existente.
- `503`: Driver no disponible para validar el conductor.

Para diagnosticar una asignación, confirma que el UUID existe en Driver, que el conductor está activo, que la orden continúa en `CREATED` y que `DRIVER_SERVICE_URL` apunta al puerto donde responde Driver.
