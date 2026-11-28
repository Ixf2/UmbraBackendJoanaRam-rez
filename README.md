# UMBRA — Backend REST API

<p align="center">
  <strong>Tu universo, tus personajes, tus historias.</strong><br>
  Your universe, your characters, your stories.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 4.1.2">
  <img src="https://img.shields.io/badge/Hibernate-JPA-59666C?logo=hibernate&logoColor=white" alt="Hibernate JPA">
  <img src="https://img.shields.io/badge/MariaDB-SQL-003545?logo=mariadb&logoColor=white" alt="MariaDB">
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white" alt="Maven">
</p>

**Idioma / Language:** [Español](#español) · [English](#english) · [Evidencias / Evidence](#evidencias--evidence)

## Evidencias / Evidence

Las capturas del backend se incorporarán en `docs/images/backend/` cuando estén disponibles. / Backend screenshots will be added to `docs/images/backend/` when available.

<!-- Descomentar después de añadir los archivos reales / Uncomment after adding the actual files:
### MariaDB y Hibernate / MariaDB and Hibernate
<p align="center">
  <img src="docs/images/backend/modelo_datos.png" alt="Modelo de datos / Data model" width="420">
  <img src="docs/images/backend/hibernate.png" alt="Persistencia Hibernate / Hibernate persistence" width="420">
</p>

### API REST y seguridad / REST API and security
<p align="center">
  <img src="docs/images/backend/crud.png" alt="Pruebas CRUD / CRUD tests" width="420">
  <img src="docs/images/backend/seguridad_401.png" alt="Acceso anónimo rechazado / Anonymous access denied" width="420">
  <img src="docs/images/backend/compartidos.png" alt="Relación muchos a muchos / Many-to-many relationship" width="420">
  <img src="docs/images/backend/imagenes_bd.png" alt="Imágenes binarias / Binary images" width="420">
</p>
-->

## Español

### 1. Descripción

UMBRA es una aplicación multiplataforma para crear, consultar y gestionar personajes de rol. Este repositorio contiene el backend REST compartido por los clientes web (React) y Android (Kotlin). Centraliza la autenticación, las reglas de negocio, los permisos, la persistencia de fichas y el procesamiento de retratos.

Proyecto Interdisciplinar de 2.º DAM, curso 2026–2027, IES El Rincón. La rama de desarrollo es `develop`.

### 2. Funcionalidades

- Registro de usuarios, autenticación mediante correo y contraseña, consulta de sesión y cierre de sesión.
- Contraseñas almacenadas como hashes BCrypt; respuestas DTO sin contraseñas.
- CRUD de personajes, biblioteca personal y catálogo público accesible únicamente a usuarios autenticados.
- Validación de datos, visibilidad pública o privada y control de propiedad en el servidor.
- Gestión de accesos compartidos mediante una relación muchos a muchos entre usuarios y personajes, con cuatro métodos HTTP.
- Subida de retratos PNG, JPEG o WebP; generación de miniatura y retrato de detalle en WebP, almacenados como datos binarios en MariaDB.
- Persistencia con Spring Data JPA e Hibernate y consultas específicas de imágenes mediante JdbcTemplate.

### 3. Repositorios

| Componente | Tecnología | Repositorio |
| --- | --- | --- |
| Web | React, Vite | [UMBRA Web](https://github.com/Ixf2/UMBRAJoanaRamirez) |
| Android | Kotlin, XML Views, Jetpack Compose, Retrofit | [UMBRA Android](https://github.com/Ixf2/UMBRAAndroid) |
| Backend | Java, Spring Boot, Maven | [UMBRA Backend](https://github.com/Ixf2/UmbraBackendJoanaRam-rez) |
| Base de datos | MariaDB, SQL | [Script SQL `umbra`](https://drive.google.com/file/d/1jVAfkBek3cXsasbAn0mDg8_ejbLLUk1e/view?usp=sharing) |

### 4. Tecnologías y arquitectura

| Tecnología | Función |
| --- | --- |
| Java 21 | Lógica de negocio |
| Spring Boot 4.1.2 | Configuración y ejecución del backend |
| Spring MVC | Controladores REST y peticiones HTTP |
| Spring Security | Autenticación, sesiones y autorización |
| Jakarta Validation | Validaciones de DTO |
| Spring Data JPA / Hibernate | Mapeo objeto-relacional, repositorios y transacciones |
| MariaDB / MariaDB Connector/J | Persistencia relacional |
| JdbcTemplate | Lectura selectiva de datos binarios |
| WebP ImageIO 0.11.0 | Codificación de retratos WebP |
| Maven / Maven Wrapper | Dependencias, compilación y ejecución |

```mermaid
flowchart TD
    W[React / Vite] -->|HTTP / JSON| SEC[Spring Security]
    A[Android / Retrofit] -->|HTTP / JSON| SEC
    SEC --> C[Controladores REST]
    C --> S[Servicios y DTO]
    S --> R[Repositorios JPA / Hibernate]
    S --> I[JdbcTemplate: lectura de imágenes]
    R --> D[(MariaDB)]
    I --> D
```

#### Estructura del código

```text
src/
├── main/
│   ├── java/com/umbra/backend/
│   │   ├── config/       # Seguridad
│   │   ├── controller/   # Endpoints REST
│   │   ├── dto/          # Contratos de entrada y salida
│   │   ├── model/        # Entidades JPA
│   │   ├── repository/   # Acceso a datos
│   │   ├── service/      # Lógica de negocio
│   │   └── UmbraBackendApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/umbra/backend/
```

### 5. Persistencia y relaciones ORM (AED)

Las entidades se asocian al esquema `umbra` mediante anotaciones Jakarta Persistence. Los servicios emplean `@Transactional` para las modificaciones y transacciones de solo lectura para las consultas que lo requieren. Los DTO separan el contrato de la API de las entidades y los rasgos se convierten entre una lista y JSON almacenado como texto.

| Entidad / tabla | Responsabilidad |
| --- | --- |
| `Usuario` / `usuario` | Cuenta, correo único, hash de contraseña, rol y preferencias básicas |
| `Personaje` / `personaje` | Ficha, creador, categoría, estadísticas, rasgos, visibilidad y favorito |
| `Categoria` / `categoria` | Clasificación de personajes |
| `Configuracion` / `configuracion` | Preferencias asociadas al usuario |
| `Notificacion` / `notificacion` | Notificaciones del usuario |
| `ImagenPersonaje` / `imagen_personaje` | Miniatura y retrato de detalle binarios |
| `personaje_compartido` | Tabla intermedia de accesos compartidos |

```mermaid
erDiagram
    USUARIO ||--o{ PERSONAJE : crea
    CATEGORIA ||--o{ PERSONAJE : clasifica
    USUARIO ||--o| CONFIGURACION : tiene
    USUARIO ||--o{ NOTIFICACION : recibe
    PERSONAJE ||--o| IMAGEN_PERSONAJE : posee
    USUARIO ||--o{ PERSONAJE_COMPARTIDO : recibe
    PERSONAJE ||--o{ PERSONAJE_COMPARTIDO : comparte
```

La relación N:M se mapea mediante `@ManyToMany` y `@JoinTable` en `Usuario.personajesCompartidos`; `Personaje.usuariosConAcceso` es el lado inverso (`mappedBy`). Las operaciones de compartición actualizan la colección propietaria dentro de una transacción. Al eliminar un personaje se retiran previamente sus asociaciones compartidas.

Hibernate utiliza `spring.jpa.hibernate.ddl-auto=none`: el esquema debe existir previamente y mantenerse mediante SQL. Las entidades de configuración y notificaciones están presentes, pero no se publican controladores REST específicos para ellas en la rama revisada.

### 6. API REST (PGV)

URL base local: `http://localhost:8080`. Todas las rutas de personajes e imágenes requieren autenticación, incluso el catálogo público.

#### Autenticación

| Método | Ruta | Resultado correcto |
| --- | --- | --- |
| POST | `/api/auth/register` | 201 — nueva cuenta |
| POST | `/api/auth/login` | 200 — usuario y sesión |
| GET | `/api/auth/me` | 200 — usuario autenticado |
| POST | `/api/auth/logout` | 204 — sesión invalidada |

El registro recibe `nombreUsuario` (2–50 caracteres), `email` (válido, máximo 100) y `password` (8–72 caracteres). El servicio normaliza el correo y devuelve 409 si ya está registrado. BCrypt tiene además un límite de 72 bytes: conviene validarlo en todos los clientes y en el servidor.

#### Personajes

| Método | Ruta | Resultado correcto |
| --- | --- | --- |
| GET | `/api/personajes/mios` | 200 — fichas propias |
| GET | `/api/personajes/publicos` | 200 — catálogo público |
| GET | `/api/personajes/{id}` | 200 — ficha visible |
| POST | `/api/personajes` | 201 — ficha creada |
| PUT | `/api/personajes/{id}` | 200 — ficha actualizada |
| DELETE | `/api/personajes/{id}` | 204 — ficha eliminada |

Ejemplo de cuerpo JSON de creación (la categoría 1 debe existir):

```json
{
  "nombre": "Iriel Sombraluna",
  "historia": "Custodia los secretos de un bosque ancestral.",
  "personalidad": "Leal, prudente y reservada.",
  "imagen": null,
  "fuerza": 10,
  "destreza": 16,
  "inteligencia": 18,
  "carisma": 15,
  "visibilidad": "privado",
  "idCategoria": 1,
  "clase": "Hechicera",
  "raza": "Elfa",
  "nivel": 8,
  "origen": "Bosque ancestral",
  "rasgos": ["Leal", "Prudente"],
  "retrato": 2,
  "favorito": false
}
```

Las estadísticas y el nivel admiten valores enteros de 1 a 20. Nombre, historia y personalidad son obligatorios; nombre, clase y raza tienen un máximo de 50 caracteres; origen e imagen de referencia, 100. Se admiten hasta seis rasgos de 40 caracteres y un índice de retrato de 0 a 5. La identidad del creador se obtiene de la sesión, no del JSON.

#### Relación muchos a muchos: personajes compartidos

| Método | Ruta | Resultado correcto |
| --- | --- | --- |
| GET | `/api/personajes/{idPersonaje}/compartidos` | 200 — usuarios con acceso |
| POST | `/api/personajes/{idPersonaje}/compartidos` | 201 — nueva asociación |
| PUT | `/api/personajes/{idPersonaje}/compartidos/{idUsuario}` | 201 si se crea; 204 si ya existe |
| DELETE | `/api/personajes/{idPersonaje}/compartidos/{idUsuario}` | 204 — asociación retirada |

El POST recibe un JSON como `{"idUsuario": 2}`. Solo el propietario o un administrador pueden gestionar estas asociaciones. Una asociación duplicada mediante POST devuelve 409; PUT establece el acceso de forma idempotente. El destinatario y el personaje deben existir.

**Alcance actual:** la asociación permite consultar la imagen privada compartida, pero `PersonajeService.obtenerVisiblePorId()` todavía limita las fichas privadas a su propietario. El listado personal tampoco incluye automáticamente fichas compartidas. Queda pendiente armonizar estos permisos y exponer el flujo completo en los clientes. Compartir no concede permisos de edición ni eliminación.

#### Imágenes

| Método | Ruta | Resultado correcto |
| --- | --- | --- |
| POST | `/api/personajes/{idPersonaje}/imagen` | 204 — retrato almacenado |
| GET | `/api/personajes/{idPersonaje}/imagen/miniatura` | 200 — `image/webp` |
| GET | `/api/personajes/{idPersonaje}/imagen/detalle` | 200 — `image/webp` |

La subida utiliza `multipart/form-data` con el campo `archivo`. Solo el propietario puede subir o sustituir el retrato. Las descargas verifican visibilidad, propiedad o acceso compartido.

### 7. Seguridad

Spring Security mantiene una sesión HTTP mediante `JSESSIONID`. El login autentica las credenciales, cambia el identificador de sesión y guarda el contexto de seguridad. El logout invalida la sesión. Las únicas rutas de negocio abiertas sin autenticación son registro e inicio de sesión; el despacho de errores también está permitido.

| Operación | Anónimo | Usuario autenticado ajeno | Propietario |
| --- | --- | --- | --- |
| Registro e inicio de sesión | Sí | Sí | Sí |
| Consultar personaje público | No | Sí | Sí |
| Consultar ficha privada | No | No | Sí |
| Consultar retrato privado | No | Solo con acceso compartido | Sí |
| Crear personaje propio | No | Sí | Sí |
| Editar, eliminar o subir retrato ajeno | No | No | Sí, sobre el propio |
| Gestionar accesos compartidos | No | Solo administrador | Sí |

Códigos frecuentes: 400 (datos inválidos), 401 (sin autenticación), 403 (operación no autorizada), 404 (recurso inexistente o no visible), 409 (conflicto), 413 (archivo demasiado grande) y 422 (imagen que no puede optimizarse).

**Desarrollo frente a producción:** actualmente se permite HTTP local, se configura CORS mediante Spring Security, se mantiene HTTP Basic y se excluye `/api/**` de la protección CSRF. Antes de publicar el servicio se deben revisar CSRF para autenticación por cookies, CORS, HTTPS, cookies seguras y gestión externa de credenciales. No publicar contraseñas, cookies de sesión ni volcados con datos reales.

### 8. Instalación y ejecución local

Requisitos: JDK 21, Git, MariaDB y un IDE compatible con Maven (por ejemplo IntelliJ IDEA). El repositorio incluye Maven Wrapper.

```bash
git clone -b develop https://github.com/Ixf2/UmbraBackendJoanaRam-rez.git
cd UmbraBackendJoanaRam-rez
```

1. Iniciar MariaDB y crear/importar el esquema `umbra` desde el script SQL actualizado.
2. Comprobar que existen las tablas, las relaciones y al menos una categoría válida (los clientes utilizan la categoría 1 por defecto).
3. Configurar la conexión y las credenciales locales. Se pueden usar variables de entorno para sobrescribir las propiedades de Spring Boot.

Ejemplo en PowerShell (sustituir los valores ficticios):

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mariadb://localhost:3306/umbra'
$env:SPRING_DATASOURCE_USERNAME = 'tu_usuario_local'
$env:SPRING_DATASOURCE_PASSWORD = 'tu_contraseña_local'
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
export SPRING_DATASOURCE_URL='jdbc:mariadb://localhost:3306/umbra'
export SPRING_DATASOURCE_USERNAME='tu_usuario_local'
export SPRING_DATASOURCE_PASSWORD='tu_contraseña_local'
./mvnw spring-boot:run
```

También se puede abrir el proyecto Maven en IntelliJ, configurar las variables de entorno de la ejecución y ejecutar `UmbraBackendApplication`. El puerto configurado es `8080`. La configuración de Hibernate no crea automáticamente las tablas.

#### Conexión con los clientes

- React: iniciar el frontend por separado con `npm ci` y `npm run dev`. Su proxy Vite dirige `/api` al backend local.
- Android: configurar Retrofit con `http://127.0.0.1:8080/` y ejecutar `adb reverse tcp:8080 tcp:8080` tras arrancar el emulador. El servidor ADB y el backend deben estar en el mismo equipo o máquina virtual.
- ISARD: el uso de ADB Reverse evita depender de una IP fija de la máquina virtual Windows. Consultar el README de Android para la configuración completa y la automatización Before Launch.

### 9. Pruebas y evidencias

#### Compilación y pruebas Maven

| Acción | Windows | Linux/macOS |
| --- | --- | --- |
| Compilar | `.\mvnw.cmd clean compile` | `./mvnw clean compile` |
| Ejecutar pruebas | `.\mvnw.cmd test` | `./mvnw test` |
| Empaquetar | `.\mvnw.cmd clean package` | `./mvnw clean package` |

El repositorio contiene `UmbraBackendApplicationTests.java`. Las pruebas manuales de API complementan el test del contexto; no se afirma una cobertura automatizada completa. La ejecución puede requerir MariaDB configurada.

#### Acceso anónimo (PowerShell)

```powershell
curl.exe -i http://localhost:8080/api/personajes/publicos
curl.exe -i http://localhost:8080/api/personajes/26
curl.exe -i http://localhost:8080/api/personajes/26/imagen/miniatura
curl.exe -i http://localhost:8080/api/personajes/26/imagen/detalle
```

Resultado observado el 28/11/2026 en el entorno de desarrollo: las cuatro peticiones devolvieron HTTP 401 sin credenciales. El ID 26 corresponde al personaje de prueba de ese entorno y puede variar en otras instalaciones.

#### Prueba de sesión y CRUD con Postman

1. Registrar una cuenta ficticia mediante POST `/api/auth/register`.
2. Iniciar sesión mediante POST `/api/auth/login` con `email` y `password`; conservar la cookie de sesión en el cliente HTTP.
3. Verificar GET `/api/auth/me`, crear una ficha de prueba, consultar, actualizar y eliminar. Guardar su identificador real para las peticiones posteriores.
4. Con otra cuenta, verificar que se pueden leer fichas públicas pero no editar ni borrar las ajenas; comprobar que las fichas privadas ajenas no son accesibles.
5. Con el propietario, probar GET, POST, PUT y DELETE de compartidos con un destinatario de prueba; comprobar también conflictos, permisos y persistencia de la asociación.
6. Cerrar sesión y comprobar nuevamente que las rutas protegidas devuelven 401.

#### Comprobaciones SQL

```sql
SELECT p.id_personaje, p.nombre, u.nombre_usuario, p.visibilidad
FROM personaje p
JOIN usuario u ON u.id_usuario = p.id_usuario_creador;

SELECT id_usuario, id_personaje
FROM personaje_compartido;

SELECT p.id_personaje, p.nombre,
       OCTET_LENGTH(i.miniatura) AS bytes_miniatura,
       OCTET_LENGTH(i.imagen_detalle) AS bytes_detalle
FROM personaje p
LEFT JOIN imagen_personaje i ON i.id_personaje = p.id_personaje;
```

### 10. Optimización y sostenibilidad (SOJ)

El backend acepta retratos de hasta 5 MiB en PNG, JPEG o WebP y genera dos versiones optimizadas. Se valida la resolución (máximo 5000 px por dimensión y 12 millones de píxeles). Los límites de las versiones generadas son:

| Variante | Dimensiones máximas | Tamaño máximo |
| --- | --- | --- |
| Miniatura | 256 × 320 px | 50 KiB |
| Detalle | 768 × 1024 px | 250 KiB |

Se conservan las proporciones, se ajusta la calidad de compresión y se rechaza la imagen si no puede cumplir los límites. Los binarios se guardan en `imagen_personaje` como `MEDIUMBLOB`. JdbcTemplate selecciona únicamente la columna requerida; las respuestas JSON de los personajes no transportan los binarios. Los endpoints de imagen devuelven `Cache-Control: no-store`.

La separación de miniaturas y detalle reduce la cantidad de datos necesaria para consultar una biblioteca. El ahorro efectivo depende de las imágenes y del patrón de uso; las auditorías de frontend complementan estas medidas.

### 11. Estado y autoría

**28/11/2026:** backend con autenticación obligatoria, CRUD, gestión de asociaciones compartidas y procesamiento de retratos. Cuatro comprobaciones de acceso anónimo superadas. Pendientes: revisión integral de permisos e integración, coherencia del acceso a fichas compartidas, evidencias definitivas y endurecimiento de seguridad para producción. En React queda pendiente el guardado de retratos desde Inspiración.

**Autora:** Joana del Pino Ramírez García — [GitHub: Ixf2](https://github.com/Ixf2).

**Formación:** 2.º DAM · IES El Rincón · 2026–2027.

---

## English

### 1. Overview

UMBRA is a cross-platform roleplaying character manager. This repository contains the shared REST backend for the React web application and Kotlin Android client. It centralises authentication, business rules, permissions, character persistence and portrait processing.

Second-year DAM interdisciplinary academic project, IES El Rincón, 2026–2027. Development branch: `develop`.

### 2. Features

- User registration, email/password authentication, session lookup and logout.
- BCrypt password hashing and response DTOs that do not expose passwords.
- Character CRUD, personal library and public catalogue restricted to authenticated users.
- Input validation, public/private visibility and server-side ownership checks.
- Shared character access through a many-to-many user–character relationship with four HTTP methods.
- PNG, JPEG and WebP portrait uploads; optimised WebP thumbnails and detail portraits stored as binary data in MariaDB.
- Spring Data JPA and Hibernate persistence; selective binary image retrieval through JdbcTemplate.

### 3. Repositories

| Component | Technology | Repository |
| --- | --- | --- |
| Web | React, Vite | [UMBRA Web](https://github.com/Ixf2/UMBRAJoanaRamirez/tree/develop) |
| Android | Kotlin, XML Views, Jetpack Compose, Retrofit | [UMBRA Android](https://github.com/Ixf2/UMBRAAndroid/tree/develop) |
| Backend | Java, Spring Boot, Maven | [UMBRA Backend](https://github.com/Ixf2/UmbraBackendJoanaRam-rez/tree/develop) |
| Database | MariaDB, SQL | [SQL script `umbra`](https://drive.google.com/file/d/1jVAfkBek3cXsasbAn0mDg8_ejbLLUk1e/view?usp=sharing) |

### 4. Technology stack and architecture

| Technology | Purpose |
| --- | --- |
| Java 21 | Business logic |
| Spring Boot 4.1.2 | Backend configuration and execution |
| Spring MVC | REST controllers and HTTP requests |
| Spring Security | Authentication, sessions and authorisation |
| Jakarta Validation | DTO validation |
| Spring Data JPA / Hibernate | ORM, repositories and transactions |
| MariaDB / MariaDB Connector/J | Relational persistence |
| JdbcTemplate | Selective binary data retrieval |
| WebP ImageIO 0.11.0 | WebP encoding |
| Maven / Maven Wrapper | Dependencies, build and execution |

```mermaid
flowchart TD
    W[React / Vite] -->|HTTP / JSON| SEC[Spring Security]
    A[Android / Retrofit] -->|HTTP / JSON| SEC
    SEC --> C[REST controllers]
    C --> S[Services and DTOs]
    S --> R[JPA repositories / Hibernate]
    S --> I[JdbcTemplate: image reads]
    R --> D[(MariaDB)]
    I --> D
```

The Java source is located under `src/main/java/com/umbra/backend/`, with `config`, `controller`, `dto`, `model`, `repository` and `service` packages. Application settings are in `src/main/resources/application.properties`; tests are in `src/test/`.

### 5. Persistence and ORM relationships

Jakarta Persistence annotations map entities to the `umbra` schema. Services use transactional boundaries for mutations and read-only transactions where required. DTOs separate the API contract from persistence entities; traits are converted between lists and stored JSON text.

| Entity / table | Responsibility |
| --- | --- |
| `Usuario` / `usuario` | Account, unique email, password hash, role and basic preferences |
| `Personaje` / `personaje` | Character sheet, creator, category, attributes, traits, visibility and favourite flag |
| `Categoria` / `categoria` | Character classification |
| `Configuracion` / `configuracion` | User preferences |
| `Notificacion` / `notificacion` | User notifications |
| `ImagenPersonaje` / `imagen_personaje` | Binary thumbnail and detail portrait |
| `personaje_compartido` | Shared access join table |

See the [entity relationship diagram](#5-persistencia-y-relaciones-orm-aed). `Usuario.personajesCompartidos` owns the many-to-many association through `@JoinTable`; `Personaje.usuariosConAcceso` is the inverse side. Sharing operations modify the owning collection within a transaction. Character deletion first removes sharing associations.

Hibernate uses `spring.jpa.hibernate.ddl-auto=none`, so the SQL schema must be prepared before starting the application. Configuration and notification entities exist, but no dedicated REST controllers for them were found in the reviewed branch.

### 6. REST API

Local base URL: `http://localhost:8080`. All character and portrait routes, including the public catalogue, require authentication.

#### Authentication

| Method | Path | Successful result |
| --- | --- | --- |
| POST | `/api/auth/register` | 201 — account created |
| POST | `/api/auth/login` | 200 — user and session |
| GET | `/api/auth/me` | 200 — authenticated user |
| POST | `/api/auth/logout` | 204 — session invalidated |

Registration accepts `nombreUsuario` (2–50 characters), `email` (valid, up to 100 characters), and `password` (8–72 characters). Email is normalised and duplicates return 409. BCrypt also has a 72-byte limit, which should be validated consistently on both clients and server.

#### Characters

| Method | Path | Successful result |
| --- | --- | --- |
| GET | `/api/personajes/mios` | 200 — owned characters |
| GET | `/api/personajes/publicos` | 200 — public catalogue |
| GET | `/api/personajes/{id}` | 200 — visible character |
| POST | `/api/personajes` | 201 — created character |
| PUT | `/api/personajes/{id}` | 200 — updated character |
| DELETE | `/api/personajes/{id}` | 204 — deleted character |

See the [example JSON request](#personajes) above. Level and four attributes range from 1 to 20. Name, backstory and personality are mandatory; name, class and race have a 50-character limit; origin and image reference have a 100-character limit. Up to six traits of 40 characters and portrait indices 0–5 are supported. Ownership comes from the authenticated identity rather than the request body.

#### Many-to-many shared access

| Method | Path | Successful result |
| --- | --- | --- |
| GET | `/api/personajes/{idPersonaje}/compartidos` | 200 — users with access |
| POST | `/api/personajes/{idPersonaje}/compartidos` | 201 — association created |
| PUT | `/api/personajes/{idPersonaje}/compartidos/{idUsuario}` | 201 if created; 204 if already present |
| DELETE | `/api/personajes/{idPersonaje}/compartidos/{idUsuario}` | 204 — association removed |

POST accepts a body such as `{"idUsuario": 2}`. The owner or an administrator can manage associations. Duplicate POST requests return 409; PUT establishes access idempotently. Both character and recipient must exist.

**Current limitation:** sharing grants access to the private portrait, but `PersonajeService.obtenerVisiblePorId()` still restricts private character sheets to their owner. The personal library does not automatically include shared characters. Consistent access rules and full client integration remain pending. Sharing does not grant edit or delete permissions.

#### Images

| Method | Path | Successful result |
| --- | --- | --- |
| POST | `/api/personajes/{idPersonaje}/imagen` | 204 — portrait stored |
| GET | `/api/personajes/{idPersonaje}/imagen/miniatura` | 200 — `image/webp` |
| GET | `/api/personajes/{idPersonaje}/imagen/detalle` | 200 — `image/webp` |

Uploads use `multipart/form-data` with the `archivo` field and are restricted to the owner. Downloads check visibility, ownership or shared access.

### 7. Security

Spring Security maintains HTTP sessions through `JSESSIONID`. Login authenticates credentials, changes the session ID and stores the security context; logout invalidates the session. Registration and login are the only business routes open without authentication; error dispatches are also permitted.

| Operation | Anonymous | Other authenticated user | Owner |
| --- | --- | --- | --- |
| Registration and login | Yes | Yes | Yes |
| Read public character | No | Yes | Yes |
| Read private sheet | No | No | Yes |
| Read private portrait | No | Only with shared access | Yes |
| Create own character | No | Yes | Yes |
| Edit, delete or upload portrait | No | Not for others' characters | Yes, for own character |
| Manage shared access | No | Administrators only | Yes |

Common status codes: 400 invalid input, 401 unauthenticated, 403 forbidden, 404 missing or hidden resource, 409 conflict, 413 oversized upload and 422 image optimisation failure.

**Development versus production:** local HTTP is enabled, CORS is configured through Spring Security, HTTP Basic remains enabled and `/api/**` is excluded from CSRF protection. Before production, review CSRF for cookie-based authentication, CORS, HTTPS, secure cookies and external credential management. Do not publish real credentials, session cookies or database dumps containing personal data.

### 8. Local installation and setup

Requirements: JDK 21, Git, MariaDB and a Maven-compatible IDE such as IntelliJ IDEA. Maven Wrapper is included.

```bash
git clone -b develop https://github.com/Ixf2/UmbraBackendJoanaRam-rez.git
cd UmbraBackendJoanaRam-rez
```

1. Start MariaDB and create/import the `umbra` schema from the current SQL script.
2. Ensure tables and relationships exist, including a valid category (clients default to category 1).
3. Configure local database access. Spring Boot properties can be overridden with environment variables.

Windows PowerShell (replace the placeholder values):

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mariadb://localhost:3306/umbra'
$env:SPRING_DATASOURCE_USERNAME = 'your_local_user'
$env:SPRING_DATASOURCE_PASSWORD = 'your_local_password'
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
export SPRING_DATASOURCE_URL='jdbc:mariadb://localhost:3306/umbra'
export SPRING_DATASOURCE_USERNAME='your_local_user'
export SPRING_DATASOURCE_PASSWORD='your_local_password'
./mvnw spring-boot:run
```

Alternatively, open the Maven project in IntelliJ, configure the run configuration environment variables and launch `UmbraBackendApplication`. The configured port is `8080`. Hibernate does not create the tables automatically.

#### Connecting clients

- React: run `npm ci` and `npm run dev` in the frontend repository. The Vite proxy forwards `/api` to the local backend.
- Android: set Retrofit to `http://127.0.0.1:8080/` and run `adb reverse tcp:8080 tcp:8080` after starting the emulator. The ADB server and backend must run on the same host or virtual machine.
- ISARD: ADB Reverse avoids relying on a fixed Windows VM IP address. See the Android README for complete setup and Before Launch automation.

### 9. Testing and evidence

| Action | Windows | Linux/macOS |
| --- | --- | --- |
| Compile | `.\mvnw.cmd clean compile` | `./mvnw clean compile` |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Package | `.\mvnw.cmd clean package` | `./mvnw clean package` |

The repository contains `UmbraBackendApplicationTests.java`. Manual API testing complements the context test; full automated coverage is not claimed. A configured MariaDB instance may be required.

On 28 November 2026, four unauthenticated requests to the public catalogue, character detail, thumbnail and detail portrait returned HTTP 401 in the development environment. See the [PowerShell commands](#acceso-anónimo-powershell) above.

Recommended manual integration checks: register and sign in with test accounts, retain the session cookie, perform CRUD, verify ownership with a second account, test the four shared-access methods, verify image uploads and database byte lengths, sign out and repeat anonymous-access checks. Use disposable test records. See [SQL verification queries](#comprobaciones-sql) and the [evidence gallery](#evidencias--evidence).

### 10. Optimisation and sustainability

The backend accepts PNG, JPEG and WebP portraits up to 5 MiB and generates two optimised WebP variants. Input dimensions are limited to 5000 px per side and 12 million pixels.

| Variant | Maximum dimensions | Maximum size |
| --- | --- | --- |
| Thumbnail | 256 × 320 px | 50 KiB |
| Detail | 768 × 1024 px | 250 KiB |

Aspect ratios are retained, compression quality is adjusted and images that cannot satisfy the limits are rejected. Binary data is stored in `imagen_personaje` as `MEDIUMBLOB`. JdbcTemplate reads only the required column; character JSON does not contain binary portraits. Image responses use `Cache-Control: no-store`.

Separating thumbnails from detail portraits reduces the data needed to browse a library. Actual savings depend on image content and usage patterns; frontend audits complement these measures.

### 11. Project status and author

**28 November 2026:** mandatory authentication, CRUD, shared-access management and portrait processing implemented. Four anonymous-access checks passed. Full permissions and integration review, consistent shared-sheet access, final evidence and production security hardening remain pending. React Inspiration portrait persistence still needs fixing.

**Author:** Joana del Pino Ramírez García — [GitHub: Ixf2](https://github.com/Ixf2).

**Programme:** Second-year DAM · IES El Rincón · 2026–2027.

---

<p align="center"><strong>UMBRA</strong> · Create. Explore. Imagine.</p>
