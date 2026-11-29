
# Video Game Store API

API REST para administrar una tienda de videojuegos: categorias, productos, clientes, usuarios y ventas Maestro-Detalle.

Proyecto academico desarrollado con Spring Boot y PostgreSQL.

## Tecnologias

- Java 25
- Gradle Wrapper 9.9.2
- Spring Boot 4.2.0
- Spring MVC
- Spring Data JPA
- Bean Validation
- PostgreSQL
- Hibernate
- MapStruct
- Spring Security
- BCrypt
- JJWT 0.13.0
- Springdoc OpenAPI
- Swagger UI

## Arquitectura

El proyecto utiliza una arquitectura por capas.

```text
src/main/java/com/tecnm/merida/videogame_store_backend/
├── domain/
│   ├── dto/
│   ├── repository/
│   └── service/
├── persistence/
│   ├── crud/
│   ├── entity/
│   └── mapper/
└── web/
    ├── controller/
    ├── exception/
    └── security/
        └── filter/
```

### Responsabilidades

- Domain: modelos de dominio, DTO, interfaces y servicios de negocio.
- Persistence: entidades JPA, repositorios CRUD, mappers y acceso a datos.
- Controller: endpoints REST.
- Security: autenticacion JWT y autorizacion por roles.
- Exception: manejo global de excepciones.

## Instalacion local

### 1. Clonar el repositorio

Clonar el repositorio desde GitHub y abrir la carpeta del proyecto en IntelliJ IDEA o una terminal.

### 2. Requisitos

- JDK 25.
- PostgreSQL.
- Configurar JAVA_HOME si es necesario.

No es necesario instalar Gradle por separado, ya que el proyecto incluye Gradle Wrapper.

### 3. Configurar la base de datos

Crear una base de datos nueva llamada:

```text
videogame_store_db
```

Desde pgAdmin, ejecutar los siguientes archivos en orden sobre la base de datos vacia:

1. database/schema.sql
2. database/seed.sql

Estos scripts no son migraciones y no deben ejecutarse sobre una base existente.

### 4. Configurar la aplicacion

Copiar la configuracion de ejemplo:

```powershell
Copy-Item src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
```

Si ya existe el archivo privado, conservarlo.

Editar la copia con las credenciales locales de PostgreSQL.

### 5. Generar clave JWT

Generar una clave independiente y aleatoria de 32 bytes mediante PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
Remove-Variable bytes,rng
```

Guardar el valor generado en jwt.secret dentro de application-dev.properties.

No compartir ni publicar la clave.

### 6. Crear administrador inicial

Para una base nueva, configurar temporalmente:

```properties
app.dev.seed-password=YOUR_SECURE_PASSWORD
```

La contrasena debe contener al menos 12 caracteres y hasta 72 bytes UTF-8.

El inicializador crea el usuario admin si no existe.

Despues del primer inicio exitoso, retirar la propiedad. El hash BCrypt permanece almacenado en PostgreSQL.

### 7. Compilar y ejecutar

Desde Windows PowerShell:

```powershell
.\gradlew.bat clean build
.\gradlew.bat bootRun --no-daemon
```

En Linux o macOS utilizar ./gradlew en lugar de gradlew.bat.

## Swagger y autenticacion

- Base URL: http://localhost:8080/videogame/api
- Swagger UI: http://localhost:8080/videogame/api/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/videogame/api/v3/api-docs

### Inicio de sesion

Ejecutar POST /auth/login desde Swagger:

```json
{
    "username": "admin",
    "password": "YOUR_PASSWORD"
}
```

Copiar solamente el valor del JWT devuelto.

Presionar Authorize y pegar el token sin el prefijo Bearer.

Las peticiones protegidas utilizan:

```http
Authorization: Bearer <token>
```

La duracion predeterminada del JWT es una hora.

## Roles y permisos

| Operacion | ADMIN | SELLER |
|---|---|---|
| Consultar categorias | Yes | Yes |
| Administrar categorias | Yes | No |
| Consultar productos | Yes | Yes |
| Administrar productos | Yes | No |
| Consultar clientes | Yes | Yes |
| Registrar clientes | Yes | Yes |
| Actualizar clientes | Yes | Yes |
| Eliminar clientes | Yes | No |
| Consultar ventas | Yes | Yes |
| Registrar ventas | Yes | Yes |
| Administrar usuarios | Yes | No |

Los usuarios se desactivan mediante baja logica.

Los usuarios inactivos no pueden iniciar sesion ni utilizar sus JWT mientras permanezcan inactivos.

## Endpoints

Rutas relativas a la Base URL.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | /auth/login | Authenticate user |

### Categories

| Method | Endpoint | Description |
|---|---|---|
| GET | /categories | Get all categories |
| GET | /categories/{id} | Get category |
| POST | /categories | Create category |
| PUT | /categories/{id} | Update category |
| DELETE | /categories/{id} | Delete category |

### Products

| Method | Endpoint | Description |
|---|---|---|
| GET | /products | Get all products |
| GET | /products/{id} | Get product |
| GET | /products/category/{id} | Filter by category |
| GET | /products/scarce/{quantity} | Get scarce products |
| GET | /products/type/{type} | Filter by type |
| POST | /products | Create product |
| PUT | /products/{id} | Update product |
| DELETE | /products/{id} | Delete product |

### Clients

| Method | Endpoint | Description |
|---|---|---|
| GET | /clients | Get all clients |
| GET | /clients/{id} | Get client |
| GET | /clients/email?email=... | Get client by email |
| POST | /clients | Create client |
| PUT | /clients/{id} | Update client |
| DELETE | /clients/{id} | Delete client |

### Users

| Method | Endpoint | Description |
|---|---|---|
| GET | /users | Get all users |
| GET | /users/{id} | Get user |
| GET | /users/username/{username} | Get user by username |
| POST | /users | Create user |
| PUT | /users/{id} | Update user |
| DELETE | /users/{id} | Deactivate user |

### Sales

| Method | Endpoint | Description |
|---|---|---|
| GET | /sales | Get all sales |
| GET | /sales/{id} | Get sale |
| GET | /sales/client/{id} | Get sales by client |
| GET | /sales/user/{id} | Get sales by user |
| POST | /sales | Create master-detail sale |

Total: 31 REST endpoints.

## Master-Detail Sales

POST /sales registra una venta y sus detalles dentro de una transaccion.

Ejemplo (comprobar identificadores y disponibilidad antes de ejecutar):

```json
{
    "clientId": 1,
    "items": [
        {
            "productId": 1,
            "quantity": 1
        },
        {
            "productId": 2,
            "quantity": 1
        }
    ]
}
```

El backend:

- Obtiene los precios desde PostgreSQL.
- Identifica al vendedor autenticado.
- Calcula los subtotales.
- Calcula el total de la venta.
- Actualiza las existencias.
- Persiste los detalles mediante JPA Cascade.
- Revierte la transaccion si ocurre un conflicto.

Las ventas se conservan como historial. No se ofrece PUT ni DELETE de ventas.

## API Error Handling

El DTO ApiError estandariza las respuestas de error.

```json
{
    "timestamp": "2026-11-29T18:00:00Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Request validation failed",
    "path": "/videogame/api/products",
    "fieldErrors": {
        "stock": "Stock cannot be negative"
    }
}
```

### HTTP Status Codes

| Code | Description |
|---|---|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 405 | Method Not Allowed |
| 409 | Conflict |
| 415 | Unsupported Media Type |
| 500 | Internal Server Error |

## Pruebas de integracion

Con Spring Boot ejecutandose en el puerto 8080, abrir una segunda terminal PowerShell en la raiz del proyecto.

```powershell
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\scripts\final-tests.ps1
```

Si el script descargado esta bloqueado, revisar su contenido antes de utilizar:

```powershell
Unblock-File -LiteralPath .\scripts\final-tests.ps1
```

El script solicita la contrasena local de admin de forma oculta.

Comprueba autenticacion, autorizacion, validaciones, documentacion OpenAPI, Maestro-Detalle, inventario y rollback.

Registra una venta real de prueba con dos productos y desactiva al vendedor temporal. La venta permanece almacenada y descuenta existencias.

No repetir estas pruebas sobre datos de produccion.

### JWT Expiration Test

Detener el servidor y configurar temporalmente:

```powershell
$env:JWT_EXPIRATION = "15000"
.\gradlew.bat bootRun --no-daemon
```

Desde otra terminal ejecutar:

```powershell
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\scripts\final-tests.ps1 -ExpiryOnly
```

Despues de finalizar la prueba, detener el servidor, eliminar la variable temporal desde la terminal de arranque y reiniciar.

```powershell
Remove-Item Env:JWT_EXPIRATION
.\gradlew.bat bootRun --no-daemon
```

## Seguridad

- Autenticacion mediante JWT.
- Contrasenas protegidas mediante BCrypt.
- Validacion de firma y expiracion.
- Autorizacion mediante roles ADMIN y SELLER.
- Verificacion de usuarios activos.
- Proteccion de credenciales y claves secretas.
- Manejo centralizado de errores.
- Sesiones HTTP desactivadas.
- Configuracion privada excluida de Git.

## Alcance

La API escucha localmente en 127.0.0.1.

Un despliegue real requiere HTTPS, gestion de secretos y medidas adicionales como la limitacion de intentos de autenticacion.

Cambiar una contrasena no revoca inmediatamente los JWT previamente emitidos.

No se implementan refresh tokens.

La documentacion completa de la API esta disponible mediante Swagger UI.
