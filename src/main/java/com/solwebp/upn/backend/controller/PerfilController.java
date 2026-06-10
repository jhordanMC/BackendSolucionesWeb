package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.PerfilService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/perfil")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    // GET /api/v1/perfil
    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerPerfil() {
        return ResponseEntity.ok(perfilService.obtenerPerfil(extraerIdUsuario()));
    }

    // PUT /api/v1/perfil
    @PutMapping
    public ResponseEntity<Map<String, String>> editarPerfil(
            @Valid @RequestBody EditarPerfilRequest body) {

        perfilService.editarPerfil(
                extraerIdUsuario(),
                body.nombres(), body.apellidos(),
                body.tipoDocumento(), body.nroDocumento(),
                body.telefono()
        );
        return ResponseEntity.ok(Map.of("mensaje", "Perfil actualizado correctamente."));
    }

    // PATCH /api/v1/perfil/contrasena
    @PatchMapping("/contrasena")
    public ResponseEntity<Map<String, String>> cambiarContrasena(
            @Valid @RequestBody CambiarContrasenaRequest body) {

        perfilService.cambiarContrasena(
                extraerIdUsuario(),
                body.contrasenaActual(),
                body.contrasenaNueva()
        );
        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente."));
    }

    // ── Helper ───────────────────────────────────────────────────────
    private Long extraerIdUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Long.parseLong(auth.getName()); // getName() devuelve el "sub" que pusimos en JwtFilter
    }

    // ── DTOs ─────────────────────────────────────────────────────────
    public record EditarPerfilRequest(
            @NotBlank @Size(min = 2, max = 150)                 String nombres,
            @NotBlank @Size(min = 2, max = 150)                 String apellidos,
            @NotBlank @Pattern(regexp = "^(DNI|CE|Pasaporte)$") String tipoDocumento,
            @NotBlank @Size(min = 6, max = 30)                  String nroDocumento,
            @Pattern(regexp = "^[0-9]{9}$")                     String telefono
    ) {}

    public record CambiarContrasenaRequest(
            @NotBlank @Size(min = 8) String contrasenaActual,
            @NotBlank @Size(min = 8) String contrasenaNueva
    ) {}
}