package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/v1/auth/registro
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registro(
            @Valid @RequestBody RegistroRequest body) {

        authService.registrar(
                body.nombres(), body.apellidos(), body.tipoDocumento(),
                body.nroDocumento(), body.correo(), body.contrasena(), body.telefono()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Cuenta creada correctamente."));
    }

    // POST /api/v1/auth/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Valid @RequestBody LoginRequest body) {

        authService.iniciarLogin(body.correo(), body.contrasena());

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("mensaje", "Código enviado a tu correo. Válido por 5 minutos."));
    }

    // POST /api/v1/auth/verificar
    @PostMapping("/verificar")
    public ResponseEntity<Map<String, String>> verificar(
            @Valid @RequestBody VerificarRequest body) {

        String token = authService.verificarCodigo(body.correo(), body.codigo());

        return ResponseEntity.ok(Map.of("token", token, "mensaje", "Autenticación exitosa."));
    }

    // POST /api/v1/auth/reenviar
    @PostMapping("/reenviar")
    public ResponseEntity<Map<String, String>> reenviar(
            @Valid @RequestBody CorreoRequest body) {

        authService.reenviarCodigo(body.correo());

        return ResponseEntity.ok(Map.of("mensaje", "Nuevo código enviado a tu correo."));
    }

    // POST /api/v1/auth/recuperar
    @PostMapping("/recuperar")
    public ResponseEntity<Map<String, String>> recuperar(
            @Valid @RequestBody CorreoRequest body) {

        authService.solicitarRecuperacion(body.correo());

        return ResponseEntity.ok(Map.of("mensaje", "Te enviamos un enlace a tu correo. Válido por 15 minutos."));
    }

    // GET /api/v1/auth/validar-token?token=<UUID>
    @GetMapping("/validar-token")
    public ResponseEntity<Map<String, String>> validarToken(
            @RequestParam String token) {

        authService.validarTokenRecuperacion(token);

        return ResponseEntity.ok(Map.of("mensaje", "Token válido."));
    }

    // POST /api/v1/auth/reset-password
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest body) {

        authService.resetearContrasena(body.token(), body.nuevaContrasena());

        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente."));
    }

    // ============================================
    // RECORDS (DTOs)
    // ============================================

    public record RegistroRequest(
            @NotBlank @Size(min = 2, max = 150)                         String nombres,
            @NotBlank @Size(min = 2, max = 150)                         String apellidos,
            @NotBlank @Pattern(regexp = "^(DNI|CE|Pasaporte)$")         String tipoDocumento,
            @NotBlank @Size(min = 6, max = 30)                          String nroDocumento,
            @NotBlank @Email                                             String correo,
            @NotBlank @Size(min = 8)                                    String contrasena,
            @Pattern(regexp = "^[0-9]{9}$")                             String telefono
    ) {}

    public record LoginRequest(
            @NotBlank @Email                    String correo,
            @NotBlank @Size(min = 8)            String contrasena
    ) {}

    public record VerificarRequest(
            @NotBlank @Email                                    String correo,
            @NotBlank @Pattern(regexp = "^[0-9]{6}$")          String codigo
    ) {}

    public record CorreoRequest(
            @NotBlank @Email String correo
    ) {}

    public record ResetPasswordRequest(
            @NotBlank               String token,
            @NotBlank @Size(min = 8) String nuevaContrasena
    ) {}
}