# Mejoras sobre la primera entrega (sin nuevas funcionalidades)

Se mantiene el alcance del incremento 1 (HU01–HU10 y HU18) y la misma tecnología.
No se han añadido presupuestos, materiales, gastos ni login.

## Backend (Java / Spring Boot)
- **Arquitectura en capas**: el antiguo `Api.java` (todo en una clase) se divide en
  `controller`, `service`, `repository`, `model`, `dto` y `exception`.
- **DTOs con `record`** (`ClientRequest`, `WorkRequest`, `ClientResponse`, `WorkResponse`):
  la API ya no expone las entidades JPA. Para crear una obra se envía `clientId`
  en lugar del objeto `client` completo, y la respuesta incluye `clientName`.
- **Estado de la obra como `enum`** (`WorkStatus`): ya no se puede guardar un estado inventado.
  En base de datos se sigue guardando el mismo texto (PENDIENTE, EN_CURSO, FINALIZADA).
- **Manejo global de errores** (`GlobalExceptionHandler`): todas las respuestas de error
  tienen el mismo formato JSON con un mensaje en español y los errores por campo.
- **Reglas de negocio claras**: email de cliente único (409), no se puede borrar un cliente
  con obras (409, indicando cuántas tiene), cliente u obra inexistente (404).
- **Validaciones con mensajes en español** (`@NotBlank`, `@Email`, `@Size`, `@Pattern`).
- **Limpieza de datos**: se quitan espacios, el email se guarda en minúsculas y los campos
  opcionales vacíos se guardan como `null`.
- **Transacciones** en los servicios (`@Transactional`).
- **Listados ordenados**: clientes por nombre y obras de la más reciente a la más antigua.
- Nuevos endpoints de consulta individual `GET /api/clients/{id}` y `GET /api/works/{id}`
  (parte del CRUD que faltaba).

## Configuración y seguridad
- **La contraseña de MySQL ya no está en `application.properties`**. Se lee de variables de
  entorno o de `application-local.properties`, que está en `.gitignore`.
- La URL de conexión crea la base de datos si no existe y fija zona horaria y codificación.
- `show-sql` desactivado por defecto y `open-in-view=false` (buenas prácticas de JPA).
- Se elimina el dialecto de Hibernate explícito (ya se detecta automáticamente).
- Se añade `.gitignore` y se eliminan del entregable la carpeta `target/` (compilados)
  y `.github/modernize/` (archivos temporales de una extensión de VS Code).
- `pom.xml` formateado y comentado. Java 17 coherente en pom, README y memoria
  (el README anterior decía JDK 25).

## Base de datos
- `obrafacil.sql` ahora crea también las tablas `clients` y `works` con claves,
  restricción de email único, clave foránea y `CHECK` del estado.
- Nuevo `datos_prueba.sql` con datos de ejemplo para las capturas de la memoria.

## Pruebas
- 6 pruebas automáticas de la API (`mvn test`) con H2 en memoria que cubren
  HU01–HU10: alta, edición, validaciones, email duplicado, borrado con/sin obras,
  filtro por estado y errores 400/404/409.

## Interfaz web
- **Diseño nuevo de estilo vintage Art Déco** (años 20): fondo negro con detalles en oro,
  marcos dobles, rombos, tipografías Marcellus SC y Josefin Sans, iconos SVG e
  insignias por estado. Barra superior fija y tarjetas.
- **Resumen** con el número de clientes y de obras por estado (datos ya existentes).
- **Modo edición visible**: el formulario cambia a "Editar cliente/obra", se resalta,
  aparece el botón **Cancelar** y la fila editada se marca en la tabla.
- **Errores bajo cada campo** (validación en el navegador y la del servidor).
- **Avisos (toasts)** en lugar del texto fijo, y **diálogo de confirmación propio** al borrar.
- **Filtro de estados con botones** (chips) en lugar de un desplegable.
- **Responsive real**: en móvil las tablas se convierten en tarjetas.
- **Accesibilidad**: etiquetas asociadas a cada campo, `aria-live`, foco visible,
  textos para lectores de pantalla y respeto de "reducir movimiento".
- **JavaScript en módulos** (`api.js`, `ui.js`, `app.js`), con nombres claros,
  estado centralizado y delegación de eventos (sin `onclick` en el HTML ni funciones globales).
- **Errores corregidos**: borrar una obra no tenía control de errores; al editar,
  el título seguía diciendo "Nuevo" y no había forma de cancelar; los estados se
  mostraban como `EN_CURSO`; las fechas no se mostraban.
