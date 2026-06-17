# Refactorización del Backend — Corredor Azul

## Resumen

Se aplicaron dos mejoras de código limpio sobre la capa de servicios del backend Spring Boot, sin alterar el comportamiento funcional de la aplicación.

---

## Cambio 1 — `TarjetaService.java`: `RuntimeException` → `ResponseStatusException`

### Problema (antes)

Al lanzar `RuntimeException` genérico, Spring no sabe qué código HTTP responder al cliente. Por defecto devuelve **500 Internal Server Error** para cualquier error, aunque sea un 404 o un 409.

```java
// ANTES — sin código HTTP específico
public List<Map<String, Object>> obtenerTarjetas(Long idUsuario) {
    Map<String, Object> res = tarjetaRepository.obtenerTarjetasUsuario(idUsuario);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new RuntimeException("Usuario no encontrado.");         // ❌ siempre 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al obtener las tarjetas.");  // ❌ siempre 500
    // ...
}

public Map<String, Object> agregarTarjeta(Long idUsuario, String codigoTarjeta, String alias) {
    Map<String, Object> res = tarjetaRepository.agregarTarjeta(idUsuario, codigoTarjeta, alias);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new RuntimeException("Tarjeta no encontrada o inactiva.");              // ❌ siempre 500
    if (resultado == 2)
        throw new RuntimeException("La tarjeta ya está vinculada a tu cuenta.");     // ❌ siempre 500
    if (resultado == 3)
        throw new RuntimeException("La tarjeta ya está registrada por otro usuario."); // ❌ siempre 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al agregar la tarjeta.");           // ❌ siempre 500
    // ...
}

public void editarTarjeta(Long idTarjetaUsuario, Long idUsuario, String nuevoAlias) {
    Map<String, Object> res = tarjetaRepository.editarTarjeta(idTarjetaUsuario, idUsuario, nuevoAlias);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new RuntimeException("Tarjeta no encontrada o no pertenece al usuario.");  // ❌ siempre 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al editar la tarjeta.");               // ❌ siempre 500
}

public void eliminarTarjeta(Long idTarjetaUsuario, Long idUsuario) {
    Map<String, Object> res = tarjetaRepository.eliminarTarjeta(idTarjetaUsuario, idUsuario);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new RuntimeException("Tarjeta no encontrada o no pertenece al usuario.");  // ❌ siempre 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al eliminar la tarjeta.");              // ❌ siempre 500
}

public Map<String, Object> obtenerSaldo(Long idTarjetaUsuario, Long idUsuario) {
    Map<String, Object> res = tarjetaRepository.obtenerSaldo(idTarjetaUsuario, idUsuario);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new RuntimeException("Tarjeta no encontrada o no pertenece al usuario.");  // ❌ siempre 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al obtener el saldo.");                 // ❌ siempre 500
    // ...
}
```

### Solución (después)

Se reemplaza `RuntimeException` por `ResponseStatusException` de Spring, indicando el código HTTP semánticamente correcto para cada caso.

```java
// DESPUÉS — con código HTTP correcto
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public List<Map<String, Object>> obtenerTarjetas(Long idUsuario) {
    Map<String, Object> res = tarjetaRepository.obtenerTarjetasUsuario(idUsuario);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");          // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las tarjetas."); // ✅ 500
    // ...
}

public Map<String, Object> agregarTarjeta(Long idUsuario, String codigoTarjeta, String alias) {
    Map<String, Object> res = tarjetaRepository.agregarTarjeta(idUsuario, codigoTarjeta, alias);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o inactiva.");             // ✅ 404
    if (resultado == 2)
        throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarjeta ya está vinculada a tu cuenta.");      // ✅ 409
    if (resultado == 3)
        throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarjeta ya está registrada por otro usuario."); // ✅ 409
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al agregar la tarjeta."); // ✅ 500
    // ...
}

public void editarTarjeta(Long idTarjetaUsuario, Long idUsuario, String nuevoAlias) {
    Map<String, Object> res = tarjetaRepository.editarTarjeta(idTarjetaUsuario, idUsuario, nuevoAlias);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");    // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al editar la tarjeta.");     // ✅ 500
}

public void eliminarTarjeta(Long idTarjetaUsuario, Long idUsuario) {
    Map<String, Object> res = tarjetaRepository.eliminarTarjeta(idTarjetaUsuario, idUsuario);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");    // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar la tarjeta.");   // ✅ 500
}

public Map<String, Object> obtenerSaldo(Long idTarjetaUsuario, Long idUsuario) {
    Map<String, Object> res = tarjetaRepository.obtenerSaldo(idTarjetaUsuario, idUsuario);
    int resultado = ((Number) res.get("P_RESULTADO")).intValue();

    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");    // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el saldo.");      // ✅ 500
    // ...
}
```

### Tabla de códigos HTTP aplicados

| Resultado del SP | Significado              | Antes     | Después                  |
|------------------|--------------------------|-----------|--------------------------|
| `1`              | Recurso no encontrado    | 500       | **404 NOT_FOUND**        |
| `2` / `3`        | Conflicto / duplicado    | 500       | **409 CONFLICT**         |
| `99`             | Error interno            | 500       | **500 INTERNAL_SERVER_ERROR** |

---

## Cambio 2 — `AuthService.java`: `System.out.println` → Logger SLF4J

### Problema (antes)

Usar `System.out.println` para depuración en producción mezcla logs con la salida estándar, no tiene niveles de severidad y no se puede controlar ni apagar sin tocar el código.

```java
// ANTES — debug con println
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public void iniciarLogin(String correo, String contrasena) {

    Map<String, Object> res = authRepo.login(correo, contrasena);
    System.out.println("LOGIN MAPA COMPLETO: " + res);   // ❌ siempre visible en consola

    switch (toInt(res.get("P_RESULTADO"))) {
        case 0 -> {
            String hashGuardado = (String) res.get("P_HASH");
            if (!passwordEncoder.matches(contrasena, hashGuardado)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas.");
            }
            System.out.println("HASH OK, llamando reenviarCodigo...");  // ❌ siempre visible en consola
            reenviarCodigo(correo);
        }
        // ...
    }
}

@Transactional(propagation = Propagation.NOT_SUPPORTED)
public void reenviarCodigoInterno(String correo) {
    Map<String, Object> res = authRepo.reenviarCodigo(correo);
    System.out.println("REENVIAR MAPA: " + res);  // ❌ siempre visible en consola
    // ...
}
```

### Solución (después)

Se declara un `Logger` SLF4J (incluido en Spring Boot sin dependencias extra) y se usa `log.debug(...)`, que solo aparece en consola si el nivel de log está en DEBUG — en producción se silencia automáticamente.

```java
// DESPUÉS — logger SLF4J
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class); // ✅ logger declarado

    // ...

    public void iniciarLogin(String correo, String contrasena) {

        Map<String, Object> res = authRepo.login(correo, contrasena);
        log.debug("LOGIN MAPA COMPLETO: {}", res);   // ✅ solo aparece si logging.level=DEBUG

        switch (toInt(res.get("P_RESULTADO"))) {
            case 0 -> {
                String hashGuardado = (String) res.get("P_HASH");
                if (!passwordEncoder.matches(contrasena, hashGuardado)) {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas.");
                }
                log.debug("HASH OK, llamando reenviarCodigo...");  // ✅ solo aparece si logging.level=DEBUG
                reenviarCodigo(correo);
            }
            // ...
        }
    }

    public void reenviarCodigoInterno(String correo) {
        Map<String, Object> res = authRepo.reenviarCodigo(correo);
        log.debug("REENVIAR MAPA: {}", res);  // ✅ solo aparece si logging.level=DEBUG
        // ...
    }
}
```

### Comparación directa

| Aspecto               | `System.out.println`         | `Logger` SLF4J (`log.debug`)         |
|-----------------------|------------------------------|--------------------------------------|
| Visible en producción | Siempre                      | No (requiere nivel DEBUG activo)     |
| Niveles de severidad  | No tiene                     | TRACE, DEBUG, INFO, WARN, ERROR      |
| Control por config    | No                           | Sí, desde `application.properties`  |
| Formato de salida     | Sin timestamp ni clase       | Con timestamp, clase y nivel         |
| Buena práctica        | No                           | Sí                                   |

---

## Cambio 3 — `RecargaService.java`: `RuntimeException` → `ResponseStatusException`

### Problema (antes)

```java
// ANTES
public List<Map<String, Object>> obtenerTarjetasParaRecarga(Long idUsuario) {
    // ...
    if (resultado == 1)
        throw new RuntimeException("El usuario no tiene tarjetas registradas.");  // ❌ 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al obtener las tarjetas.");     // ❌ 500
}

public Map<String, Object> registrarRecarga(...) {
    // ...
    if (resultado == 1)
        throw new RuntimeException("Tarjeta no encontrada o no pertenece al usuario."); // ❌ 500
    if (resultado == 2)
        throw new RuntimeException("El monto debe ser mayor a cero.");                  // ❌ 500
    if (resultado == 3)
        throw new RuntimeException("Método de pago no encontrado o inactivo.");         // ❌ 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al registrar la recarga.");           // ❌ 500
}

public List<Map<String, Object>> obtenerHistorialRecargas(...) {
    // ...
    if (resultado == 1)
        throw new RuntimeException("Tarjeta no encontrada o no pertenece al usuario."); // ❌ 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al obtener el historial.");            // ❌ 500
}

public List<Map<String, Object>> obtenerMetodosPago() {
    // ...
    if (resultado == 99)
        throw new RuntimeException("Error interno al obtener los métodos de pago.");    // ❌ 500
}
```

### Solución (después)

```java
// DESPUÉS
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public List<Map<String, Object>> obtenerTarjetasParaRecarga(Long idUsuario) {
    // ...
    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no tiene tarjetas registradas.");          // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las tarjetas."); // ✅ 500
}

public Map<String, Object> registrarRecarga(...) {
    // ...
    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,   "Tarjeta no encontrada o no pertenece al usuario."); // ✅ 404
    if (resultado == 2)
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,  "El monto debe ser mayor a cero.");                 // ✅ 400
    if (resultado == 3)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,   "Método de pago no encontrado o inactivo.");         // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al registrar la recarga."); // ✅ 500
}

public List<Map<String, Object>> obtenerHistorialRecargas(...) {
    // ...
    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");    // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el historial.");  // ✅ 500
}

public List<Map<String, Object>> obtenerMetodosPago() {
    // ...
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener los métodos de pago."); // ✅ 500
}
```

### Tabla de códigos HTTP aplicados

| Resultado del SP | Significado               | Antes | Después                       |
|------------------|---------------------------|-------|-------------------------------|
| `1`              | Recurso no encontrado     | 500   | **404 NOT_FOUND**             |
| `2`              | Monto inválido            | 500   | **400 BAD_REQUEST**           |
| `3`              | Método de pago inactivo   | 500   | **404 NOT_FOUND**             |
| `99`             | Error interno             | 500   | **500 INTERNAL_SERVER_ERROR** |

---

## Cambio 4 — `PerfilService.java`: `RuntimeException` → `ResponseStatusException`

### Problema (antes)

```java
// ANTES
public Map<String, Object> obtenerPerfil(Long idUsuario) {
    // ...
    if (resultado == 1)
        throw new RuntimeException("Usuario no encontrado.");                    // ❌ 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al obtener el perfil.");      // ❌ 500
}

public void editarPerfil(...) {
    // ...
    if (resultado == 1)
        throw new RuntimeException("Usuario no encontrado.");                                          // ❌ 500
    if (resultado == 2)
        throw new RuntimeException("El documento ya está registrado por otro usuario.");               // ❌ 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al actualizar el perfil.");                          // ❌ 500
}

public void cambiarContrasena(...) {
    // ...
    if (resultado == 1)
        throw new RuntimeException("Usuario no encontrado.");                         // ❌ 500
    if (resultado == 99)
        throw new RuntimeException("Error interno al cambiar la contraseña.");        // ❌ 500
    // ...
    if (!passwordEncoder.matches(contrasenaActual, hashActual))
        throw new RuntimeException("La contraseña actual es incorrecta.");            // ❌ 500
}
```

### Solución (después)

```java
// DESPUÉS
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public Map<String, Object> obtenerPerfil(Long idUsuario) {
    // ...
    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");                    // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el perfil."); // ✅ 500
}

public void editarPerfil(...) {
    // ...
    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");                              // ✅ 404
    if (resultado == 2)
        throw new ResponseStatusException(HttpStatus.CONFLICT, "El documento ya está registrado por otro usuario.");    // ✅ 409
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al actualizar el perfil."); // ✅ 500
}

public void cambiarContrasena(...) {
    // ...
    if (resultado == 1)
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");                           // ✅ 404
    if (resultado == 99)
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al cambiar la contraseña."); // ✅ 500
    // ...
    if (!passwordEncoder.matches(contrasenaActual, hashActual))
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La contraseña actual es incorrecta.");           // ✅ 401
}
```

### Tabla de códigos HTTP aplicados

| Resultado del SP | Significado                       | Antes | Después                       |
|------------------|-----------------------------------|-------|-------------------------------|
| `1`              | Usuario no encontrado             | 500   | **404 NOT_FOUND**             |
| `2`              | Documento duplicado               | 500   | **409 CONFLICT**              |
| `99`             | Error interno                     | 500   | **500 INTERNAL_SERVER_ERROR** |
| (bcrypt falla)   | Contraseña actual incorrecta      | 500   | **401 UNAUTHORIZED**          |

---

## Conclusión

| Archivo            | Cambio aplicado                                          | Beneficio                                      |
|--------------------|----------------------------------------------------------|------------------------------------------------|
| `TarjetaService`   | `RuntimeException` → `ResponseStatusException`           | El frontend recibe el código HTTP correcto     |
| `RecargaService`   | `RuntimeException` → `ResponseStatusException`           | El frontend recibe el código HTTP correcto     |
| `PerfilService`    | `RuntimeException` → `ResponseStatusException`           | El frontend recibe el código HTTP correcto     |
| `AuthService`      | `System.out.println` → `log.debug` (SLF4J)              | Los logs de debug no contaminan producción     |
