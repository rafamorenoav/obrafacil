# ObraFácil · Incremento 1

Aplicación web para que autónomos y pequeñas empresas de construcción y reformas
gestionen sus **clientes** y sus **obras** desde un único sitio.

Proyecto Intermodular · Desarrollo de Aplicaciones Web.

## Funcionalidades (incremento 1)

| HU | Funcionalidad |
|----|---------------|
| HU01–HU04 | Alta, listado, edición y eliminación de clientes |
| HU05–HU08 | Alta, listado, edición y eliminación de obras asociadas a un cliente |
| HU09 | Búsqueda de clientes por nombre o email |
| HU10 | Filtro de obras por estado (pendiente, en curso, finalizada) |
| HU18 | Interfaz adaptable a móvil y ordenador |

Además: validación de datos en el navegador y en el servidor con mensajes claros,
persistencia en MySQL y API REST documentada.

## Tecnologías

- **Backend:** Java 17, Spring Boot 3.5 (Web, Data JPA, Validation), Maven
- **Base de datos:** MySQL 8
- **Frontend:** HTML5, CSS3 y JavaScript (módulos ES, sin frameworks)
- **Pruebas:** JUnit 5 + MockMvc con base de datos H2 en memoria

## Estructura del proyecto

```
ObraFacil/
├── database/
│   ├── obrafacil.sql          # Crea la base de datos y las tablas
│   └── datos_prueba.sql       # Datos de ejemplo (opcional)
├── src/main/java/es/obrafacil/
│   ├── ObraFacilApplication.java
│   ├── controller/            # API REST (ClientController, WorkController)
│   ├── service/               # Lógica de negocio y reglas
│   ├── repository/            # Acceso a datos (Spring Data JPA)
│   ├── model/                 # Entidades JPA (Client, Work, WorkStatus)
│   ├── dto/                   # Datos de entrada/salida de la API
│   └── exception/             # Errores y manejador global
├── src/main/resources/
│   ├── application.properties
│   └── static/                # Interfaz web (index.html, css/, js/, img/)
└── src/test/                  # Pruebas automáticas de la API
```

Arquitectura en capas: **Controller → Service → Repository → MySQL**. Los controladores
no acceden a la base de datos directamente y la API no expone las entidades, sino DTOs.

## Puesta en marcha

### Requisitos
- JDK 17 o superior
- MySQL 8
- Maven 3.9+ (o la extensión de Java de VS Code)

### Pasos
1. Arranca MySQL y ejecuta `database/obrafacil.sql` (por ejemplo en MySQL Workbench).
   Opcional: ejecuta `database/datos_prueba.sql` para tener datos de ejemplo.
2. Configura tus credenciales de MySQL de **una** de estas formas:
   - Copia `application-local.properties.example` como `application-local.properties`
     (en la raíz del proyecto) y escribe tu usuario y contraseña. Este archivo no se sube a Git.
   - O define las variables de entorno `DB_USER` y `DB_PASSWORD`.
3. Ejecuta:
   ```bash
   mvn spring-boot:run
   ```
4. Abre <http://localhost:8080>.

### Pruebas automáticas
```bash
mvn test
```
Usan una base de datos H2 en memoria, así que no necesitan MySQL ni modifican tus datos.

## API REST

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/clients` | Lista de clientes (ordenada por nombre) |
| GET | `/api/clients/{id}` | Un cliente |
| POST | `/api/clients` | Crea un cliente |
| PUT | `/api/clients/{id}` | Modifica un cliente |
| DELETE | `/api/clients/{id}` | Elimina un cliente (solo si no tiene obras) |
| GET | `/api/works` | Lista de obras; admite `?status=PENDIENTE\|EN_CURSO\|FINALIZADA` |
| GET | `/api/works/{id}` | Una obra |
| POST | `/api/works` | Crea una obra |
| PUT | `/api/works/{id}` | Modifica una obra |
| DELETE | `/api/works/{id}` | Elimina una obra |

Ejemplo de cuerpo para crear una obra:

```json
{
  "title": "Reforma de baño",
  "clientId": 1,
  "description": "Cambio de alicatado y plato de ducha",
  "address": "C/ Mayor 12, Sevilla",
  "status": "PENDIENTE",
  "startDate": "2026-12-15"
}
```

### Códigos de respuesta
- `200 OK` / `201 Created` / `204 No Content`: operación correcta.
- `400 Bad Request`: datos no válidos. La respuesta incluye `message` y `fieldErrors` por campo.
- `404 Not Found`: el cliente u obra no existe.
- `409 Conflict`: email repetido, o cliente con obras que se intenta borrar.

```json
{
  "timestamp": "2026-12-10T18:30:00",
  "status": 400,
  "message": "El email no tiene un formato válido.",
  "fieldErrors": { "email": "El email no tiene un formato válido." }
}
```
