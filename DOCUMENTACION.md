# Backend - Corredor Azul

API REST desarrollada con Spring Boot para la plataforma Corredor Azul. Provee autenticación con doble factor (2FA vía correo), recuperación de contraseña, gestión de perfil de usuario y autorización basada en roles mediante JWT.

---

## Tabla de Contenidos

- [Tecnologías](#tecnologías)
- [Arquitectura del Proyecto](#arquitectura-del-proyecto)
- [Requisitos Previos](#requisitos-previos)
- [Configuración](#configuración)
- [Ejecución](#ejecución)
- [Modelos de Datos](#modelos-de-datos)
- [Endpoints de la API](#endpoints-de-la-api)
  - [Autenticación](#autenticación-apiv1auth)
  - [Perfil](#perfil-apiv1perfil)
- [Seguridad](#seguridad)
- [Flujo de Autenticación](#flujo-de-autenticación)
- [Estructura del Token JWT](#estructura-del-token-jwt)

---

## Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 4.0.6 |
| Spring Security | (incluido en Boot) |
| Spring Data JPA | (incluido en Boot) |
| Oracle Database | 21c (Cloud - Autonomous DB) |
| Driver JDBC Oracle | ojdbc11 |
| JWT (jjwt) | 0.11.5 |
| Spring Mail | (incluido en Boot) |
| Maven | (wrapper incluido) |

---

## Arquitectura del Proyecto

```
backend/
└── src/main/java/com/solwebp/upn/backend/
    ├── BackendApplication.java       # Clase principal
    ├── config/
    │   └── SecurityConfig.java       # Configuración de Spring Security y CORS
    ├── controller/
    │   ├── AuthController.java       # Endpoints de autenticación
    │   └── PerfilController.java     # Endpoints de perfil de usuario
    ├── models/
    │   ├── Usuario.java              # Entidad USUARIO
    │   ├── Rol.java                  # Entidad ROL
    │   ├── TokenVerificacion.java    # Entidad TOKEN_VERIFICACION (2FA)
    │   └── TokenRecuperacion.java    # Entidad TOKEN_RECUPERACION (reset)
    ├── repository/
    │   ├── AuthRepository.java       # Llamadas a SPs de autenticación
    │   └── PerfilRepository.java     # Llamadas a SPs de perfil
    ├── service/
    │   ├── AuthService.java          # Lógica de negocio de autenticación
    │   └── PerfilService.java        # Lógica de negocio de perfil
    └── util/
        ├── JwtUtil.java              # Generación y validación de JWT
        └── JwtFilter.java            # Filtro JWT en la cadena de seguridad
```

**Patrón:** Controller → Service → Repository → Stored Procedures (Oracle)

Toda la interacción con la base de datos se realiza a través de Stored Procedures invocados con `SimpleJdbcCall` de Spring JDBC.

---

## Requisitos Previos

- JDK 17 instalado
- Maven 3.x (o usar el wrapper `mvnw` incluido)
- Acceso a la base de datos Oracle Cloud (wallet configurado)
- Cuenta Gmail configurada con contraseña de aplicación para el envío de correos

---

## Configuración

El archivo de configuración se encuentra en `src/main/resources/application.properties`.

```properties
# Servidor
server.port=8080

# Base de Datos Oracle Cloud
spring.datasource.url=jdbc:oracle:thin:@jhordancloud_high?TNS_ADMIN=D:/wallet
spring.datasource.username=ADMIN
spring.datasource.password=<contraseña>
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

# Pool de Conexiones (HikariCP)
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.idle-timeout=30000
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.max-lifetime=1800000

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true

# JWT
app.jwt.secret=<clave-secreta>
app.jwt.expiration-ms=3600000

# CORS y Frontend
app.cors.allowed-origins=http://localhost:4200
app.frontend-url=http://localhost:4200/ProyectoSolucionesWeb/#

# Correo (Gmail SMTP)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=<correo>
spring.mail.password=<contraseña-de-app>
spring.mail.properties.mail.smtp.starttls.enable=true
```

**Wallet Oracle:** Debe estar descomprimido en la ruta especificada en `TNS_ADMIN`. Incluye los archivos `tnsnames.ora`, `cwallet.sso`, etc.

---

## Ejecución

```bash
# Con Maven Wrapper (recomendado)
./mvnw spring-boot:run

# O compilar y ejecutar el JAR
./mvnw clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

La API queda disponible en: `http://localhost:8080`

---

## Modelos de Datos

### Usuario

Tabla: `USUARIO`

| Campo | Tipo | Restricciones |
|---|---|---|
| `idUsuario` | Long (PK) | SEQUENCE: seq_usuario |
| `nombres` | String | 2-150 caracteres, requerido |
| `apellidos` | String | 2-150 caracteres, requerido |
| `tipoDocumento` | String | DNI \| CE \| Pasaporte |
| `nroDocumento` | String | 6-30 caracteres, único por tipo |
| `correoElectronico` | String | Único, máx 200 chars |
| `telefono` | String | Exactamente 9 dígitos, opcional |
| `contrasena` | String | BCrypt, 255 chars |
| `authProvider` | String | Proveedor OAuth (opcional) |
| `providerId` | String | ID del proveedor OAuth (opcional) |
| `rol` | Rol | ManyToOne (LAZY) |
| `fechaRegistro` | LocalDateTime | Auto-asignado al crear |
| `estado` | Integer | 1 = activo |

**Restricciones únicas:**
- `uk_usuario_correo` sobre `CORREO_ELECTRONICO`
- `uk_usuario_documento` sobre `(TIPO_DOCUMENTO, NRO_DOCUMENTO)`

---

### Rol

Tabla: `ROL`

| Campo | Tipo | Descripción |
|---|---|---|
| `idRol` | Long (PK) | SEQUENCE: seq_rol |
| `nombreRol` | String | USUARIO \| ADMINISTRADOR \| OPERADOR |
| `descripcion` | String | Descripción del rol, opcional |
| `estado` | Integer | 1 = activo |

---

### TokenVerificacion (2FA)

Tabla: `TOKEN_VERIFICACION`

| Campo | Tipo | Descripción |
|---|---|---|
| `idTokenVeri` | Long (PK) | SEQUENCE: seq_token_veri |
| `usuario` | Usuario | ManyToOne (LAZY) |
| `codigo` | String | Código numérico de 6 dígitos |
| `expiracion` | LocalDateTime | Válido por 5 minutos |
| `usado` | boolean | false por defecto |

---

### TokenRecuperacion

Tabla: `TOKEN_RECUPERACION`

| Campo | Tipo | Descripción |
|---|---|---|
| `idTokenRecu` | Long (PK) | SEQUENCE: seq_token_recu |
| `usuario` | Usuario | ManyToOne (LAZY) |
| `codigo` | String | UUID para el enlace de reset |
| `expiracion` | LocalDateTime | Válido por 15 minutos |
| `usado` | boolean | false por defecto |

---

## Endpoints de la API

### Autenticación (`/api/v1/auth`)

Todos los endpoints de autenticación son públicos (no requieren token).

---

#### `POST /api/v1/auth/registro`

Registra un nuevo usuario en el sistema.

**Request Body:**
```json
{
  "nombres": "Juan",
  "apellidos": "Pérez García",
  "tipoDocumento": "DNI",
  "nroDocumento": "12345678",
  "correo": "juan@ejemplo.com",
  "contrasena": "MiContraseña123",
  "telefono": "987654321"
}
```

**Response `201 Created`:**
```json
{
  "mensaje": "Cuenta creada correctamente."
}
```

**Errores posibles:**
- `409 Conflict` — Correo o documento ya registrado.

---

#### `POST /api/v1/auth/login`

Paso 1 del inicio de sesión. Valida credenciales y envía un código 2FA al correo.

**Request Body:**
```json
{
  "correo": "juan@ejemplo.com",
  "contrasena": "MiContraseña123"
}
```

**Response `202 Accepted`:**
```json
{
  "mensaje": "Código enviado a tu correo. Válido por 5 minutos."
}
```

**Errores posibles:**
- `401 Unauthorized` — Credenciales incorrectas o cuenta inactiva.

---

#### `POST /api/v1/auth/verificar`

Paso 2 del inicio de sesión. Verifica el código 2FA y retorna el JWT.

**Request Body:**
```json
{
  "correo": "juan@ejemplo.com",
  "codigo": "482910"
}
```

**Response `200 OK`:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "mensaje": "Autenticación exitosa."
}
```

**Errores posibles:**
- `401 Unauthorized` — Código incorrecto, expirado o ya usado.

---

#### `POST /api/v1/auth/reenviar`

Reenvía un nuevo código de verificación 2FA al correo del usuario.

**Request Body:**
```json
{
  "correo": "juan@ejemplo.com"
}
```

**Response `200 OK`:**
```json
{
  "mensaje": "Nuevo código enviado a tu correo."
}
```

---

#### `POST /api/v1/auth/recuperar`

Inicia el proceso de recuperación de contraseña. Envía un enlace al correo.

**Request Body:**
```json
{
  "correo": "juan@ejemplo.com"
}
```

**Response `200 OK`:**
```json
{
  "mensaje": "Te enviamos un enlace a tu correo. Válido por 15 minutos."
}
```

**Errores posibles:**
- `404 Not Found` — Correo no registrado.

---

#### `GET /api/v1/auth/validar-token`

Valida si un token de recuperación de contraseña sigue siendo válido.

**Query Parameter:** `token` (String UUID)

```
GET /api/v1/auth/validar-token?token=550e8400-e29b-41d4-a716-446655440000
```

**Response `200 OK`:**
```json
{
  "mensaje": "Token válido."
}
```

**Errores posibles:**
- `403 Forbidden` — Token inválido, expirado o ya utilizado.

---

#### `POST /api/v1/auth/reset-password`

Establece una nueva contraseña usando el token de recuperación.

**Request Body:**
```json
{
  "token": "550e8400-e29b-41d4-a716-446655440000",
  "nuevaContrasena": "NuevaContraseña456"
}
```

**Response `200 OK`:**
```json
{
  "mensaje": "Contraseña actualizada correctamente."
}
```

**Errores posibles:**
- `403 Forbidden` — Token inválido o expirado.

---

### Perfil (`/api/v1/perfil`)

Todos los endpoints requieren autenticación. Incluir en el header:

```
Authorization: Bearer <JWT_TOKEN>
```

---

#### `GET /api/v1/perfil`

Obtiene los datos del perfil del usuario autenticado.

**Response `200 OK`:**
```json
{
  "nombres": "Juan",
  "apellidos": "Pérez García",
  "tipoDocumento": "DNI",
  "nroDocumento": "12345678",
  "correo": "juan@ejemplo.com",
  "telefono": "987654321",
  "tipoTarjeta": "PREMIUM"
}
```

---

#### `PUT /api/v1/perfil`

Actualiza los datos del perfil del usuario autenticado.

**Request Body:**
```json
{
  "nombres": "Juan Carlos",
  "apellidos": "Pérez García",
  "tipoDocumento": "DNI",
  "nroDocumento": "12345678",
  "telefono": "912345678"
}
```

**Response `200 OK`:**
```json
{
  "mensaje": "Perfil actualizado correctamente."
}
```

**Errores posibles:**
- `409 Conflict` — El nuevo número de documento ya está en uso.

---

#### `PATCH /api/v1/perfil/contrasena`

Cambia la contraseña del usuario autenticado. Requiere la contraseña actual.

**Request Body:**
```json
{
  "contrasenaActual": "MiContraseña123",
  "contrasenaNueva": "NuevaContraseña456"
}
```

**Response `200 OK`:**
```json
{
  "mensaje": "Contraseña actualizada correctamente."
}
```

**Errores posibles:**
- `401 Unauthorized` — La contraseña actual es incorrecta.

---

## Seguridad

### CORS

Configurado para aceptar peticiones desde el frontend Angular:

| Parámetro | Valor |
|---|---|
| Origen permitido | `http://localhost:4200` |
| Métodos | GET, POST, PUT, DELETE, OPTIONS |
| Headers | Authorization, Content-Type, Accept |
| Credentials | Habilitado |
| Max Age | 3600 segundos |

### Manejo de Contraseñas

- Todas las contraseñas se almacenan con **BCrypt** (factor de costo por defecto).
- Al cambiar contraseña, se verifica la actual con BCrypt antes de actualizar.

### Stored Procedures

Toda operación de base de datos pasa por Stored Procedures de Oracle, invocados con `SimpleJdbcCall`:

| SP | Propósito |
|---|---|
| `SP_REGISTRAR_USUARIO` | Registrar nuevo usuario |
| `SP_LOGIN` | Validar credenciales |
| `SP_VERIFICAR_2FA` | Verificar código 2FA |
| `SP_REENVIAR_CODIGO` | Regenerar código 2FA |
| `SP_RECUPERAR_CONTRASENA` | Crear token de recuperación |
| `SP_VALIDAR_TOKEN_RECUPERACION` | Validar token de reset |
| `SP_RESET_PASSWORD` | Aplicar nueva contraseña |
| `SP_OBTENER_PERFIL_USUARIO` | Obtener datos de perfil |
| `SP_EDITAR_PERFIL_USUARIO` | Actualizar datos de perfil |
| `SP_CAMBIAR_CONTRASENA` | Cambiar contraseña |

---

## Flujo de Autenticación

### Login con 2FA

```
Cliente                     Backend                      Correo
  |                            |                            |
  |-- POST /auth/login ------->|                            |
  |                            |-- Valida credenciales      |
  |                            |-- Genera código 6 dígitos  |
  |                            |-- Guarda en TOKEN_VERIF.   |
  |                            |-- Envía código ----------->|
  |<-- 202 "Código enviado" ---|                            |
  |                            |                     [código llega]
  |-- POST /auth/verificar --->|                            |
  |   { correo, codigo }       |-- Verifica código          |
  |                            |-- Marca token como usado   |
  |                            |-- Genera JWT               |
  |<-- 200 { token } ----------|                            |
```

### Recuperación de Contraseña

```
Cliente                     Backend                      Correo
  |                            |                            |
  |-- POST /auth/recuperar --->|                            |
  |   { correo }               |-- Genera UUID token        |
  |                            |-- Guarda en TOKEN_RECUP.   |
  |                            |-- Envía enlace ----------->|
  |<-- 200 "Enlace enviado" ---|                            |
  |                            |                    [enlace llega]
  |-- GET /auth/validar-token ->|                           |
  |   ?token=<UUID>            |-- Valida token             |
  |<-- 200 "Token válido" -----|                            |
  |                            |                            |
  |-- POST /auth/reset-password>|                           |
  |   { token, nuevaContraseña}|-- Verifica token           |
  |                            |-- Aplica BCrypt            |
  |                            |-- Marca token como usado   |
  |<-- 200 "Contraseña OK" ----|                            |
```

---

## Estructura del Token JWT

El JWT generado contiene los siguientes claims:

| Claim | Valor |
|---|---|
| `sub` | ID del usuario (String) |
| `idRol` | ID del rol (Long) |
| `nombres` | Nombre del usuario |
| `rol` | Rol formateado como `ROLE_<NOMBRE>` (ej: `ROLE_USUARIO`) |
| Emisión (`iat`) | Timestamp de creación |
| Expiración (`exp`) | Timestamp de expiración (+1 hora) |

**Algoritmo:** HMAC-SHA256  
**Expiración:** 3600000 ms (1 hora)

**Ejemplo de uso en peticiones protegidas:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwibm9...
```

---

## Roles del Sistema

| Rol | Descripción |
|---|---|
| `ROLE_USUARIO` | Usuario estándar de la plataforma |
| `ROLE_ADMINISTRADOR` | Administrador con acceso completo |
| `ROLE_OPERADOR` | Operador con acceso intermedio |
