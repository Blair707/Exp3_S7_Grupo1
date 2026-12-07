# Backend Clínica Veterinaria PetSalud

API REST en Spring Boot 3.3 (Java 17) para gestionar citas, mascotas, expedientes médicos, usuarios, productos, ventas, notificaciones y recompensas. La documentación de los endpoints se genera con **springdoc-openapi** (OpenAPI 3) y se visualiza con **Swagger UI**.

## Requisitos

- JDK 17
- Maven 3.9 o el wrapper incluido (`mvnw` / `mvnw.cmd`)
- MySQL 8 (solo si se usa el perfil por defecto)

## Iniciar el proyecto

### Opción A: base de datos en memoria H2 (recomendada para revisar la documentación)

No necesita MySQL y carga datos de ejemplo al iniciar.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

En Windows:

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Usuarios de prueba que se crean automáticamente:

| Rol         | Email                    | Contraseña  |
|-------------|--------------------------|-------------|
| ADMIN       | admin@petsalud.cl        | admin123    |
| VETERINARIO | veterinario@petsalud.cl  | vet123      |
| CLIENTE     | cliente@petsalud.cl      | cliente123  |

También se crean las mascotas *Firulais* (id 1) y *Michi* (id 2), y una cita (id 1).

### Opción B: MySQL

1. Editar `src/main/resources/application.properties` con el usuario y contraseña de MySQL.
2. La base `petsalud_db` se crea automáticamente si no existe.
3. Ejecutar:

```bash
./mvnw spring-boot:run
```

## Ver la documentación (Swagger UI)

Con la aplicación en ejecución:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificación JSON: http://localhost:8080/v3/api-docs
- Especificación YAML: http://localhost:8080/v3/api-docs.yaml

Swagger UI y `/v3/api-docs` son públicos. Para probar los endpoints:

1. Presionar **Authorize** (candado verde).
2. Ingresar email y contraseña de un usuario (por ejemplo `admin@petsalud.cl` / `admin123`).
3. Abrir un endpoint, presionar **Try it out** y luego **Execute**.

## Exportar el JSON de OpenAPI

El archivo `docs/openapi.json` se genera automáticamente al ejecutar las pruebas:

```bash
./mvnw test
```

También se puede descargar con la aplicación en ejecución:

```bash
curl http://localhost:8080/v3/api-docs -o docs/openapi.json
```

## Importar en Postman

1. En Postman: **Import** → seleccionar `docs/openapi.json`.
2. Elegir **Postman Collection** y confirmar.
3. En la colección, pestaña **Variables**, verificar que `baseUrl` sea `http://localhost:8080`.
4. En la pestaña **Authorization** de la colección elegir **Basic Auth** con `admin@petsalud.cl` / `admin123`.
5. Ejecutar las solicitudes y comparar los códigos y cuerpos de respuesta con lo documentado.

## Endpoints documentados en detalle

### Citas (`/api/citas`)

| Método | Ruta                                   | Descripción                     |
|--------|----------------------------------------|---------------------------------|
| GET    | `/api/citas`                           | Listar todas las citas          |
| POST   | `/api/citas`                           | Agendar una cita (201)          |
| GET    | `/api/citas/{id}`                      | Obtener una cita                |
| PUT    | `/api/citas/{id}/estado`               | Cambiar el estado               |
| DELETE | `/api/citas/{id}`                      | Cancelar (eliminar) una cita    |
| GET    | `/api/citas/mascota/{mascotaId}`       | Citas de una mascota            |
| GET    | `/api/citas/veterinario/{veterinarioId}` | Citas de un veterinario       |
| GET    | `/api/citas/entre-fechas`              | Citas en un rango de fechas     |

### Mascotas (`/api/mascotas`)

| Método | Ruta                                       | Descripción                         |
|--------|--------------------------------------------|-------------------------------------|
| GET    | `/api/mascotas`                            | Listar todas las mascotas           |
| POST   | `/api/mascotas/propietario/{propietarioId}`| Registrar una mascota (201)         |
| GET    | `/api/mascotas/{id}`                       | Obtener una mascota                 |
| PUT    | `/api/mascotas/{id}`                       | Reemplazar todos sus datos          |
| PATCH  | `/api/mascotas/{id}`                       | Actualizar solo los campos enviados |
| DELETE | `/api/mascotas/{id}`                       | Eliminar una mascota                |
| GET    | `/api/mascotas/propietario/{propietarioId}`| Mascotas de un propietario          |

Los demás controladores (expedientes, usuarios, productos, ventas, notificaciones y recompensas) están agrupados por etiqueta y tienen resumen y descripción en Swagger UI.

## Pruebas

```bash
./mvnw test
```

`OpenApiDocumentacionTest` verifica que:

- `/v3/api-docs` sea público y contenga los endpoints y modelos de Citas y Mascotas.
- Swagger UI sea accesible sin autenticación.
- Los endpoints de negocio exijan autenticación (401).
- Se exporte la especificación a `docs/openapi.json`.
