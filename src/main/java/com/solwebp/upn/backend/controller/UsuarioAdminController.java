package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.UsuarioAdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/usuarios")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
@PreAuthorize("hasAuthority('Administrador')")
public class UsuarioAdminController {

    private final UsuarioAdminService usuarioAdminService;

    public UsuarioAdminController(UsuarioAdminService usuarioAdminService) {
        this.usuarioAdminService = usuarioAdminService;
    }

    // GET /api/v1/admin/usuarios?busqueda=&pagina=1&tamPagina=10
    @GetMapping
    public ResponseEntity<Map<String, Object>> listar(
            @RequestParam(required = false)        String busqueda,
            @RequestParam(defaultValue = "1")       int pagina,
            @RequestParam(defaultValue = "10")      int tamPagina) {

        return ResponseEntity.ok(usuarioAdminService.listarUsuariosAdmin(busqueda, pagina, tamPagina));
    }

    // GET /api/v1/admin/usuarios/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioAdminService.obtenerUsuarioAdmin(id));
    }

    // PUT /api/v1/admin/usuarios/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> editar(
            @PathVariable Long id, @Valid @RequestBody UsuarioEditarRequest body) {

        usuarioAdminService.editarUsuarioAdmin(
                id, body.nombres(), body.apellidos(), body.correo(), body.telefono(),
                body.tipoDocumento(), body.nroDocumento(), body.idRol(), body.estado()
        );
        return ResponseEntity.ok(Map.of("mensaje", "Usuario actualizado correctamente."));
    }

    // PATCH /api/v1/admin/usuarios/{id}/estado
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>> cambiarEstado(
            @PathVariable Long id, @Valid @RequestBody CambiarEstadoRequest body) {

        usuarioAdminService.cambiarEstadoUsuarioAdmin(id, body.estado());
        return ResponseEntity.ok(Map.of("mensaje", "Estado actualizado correctamente."));
    }

    // GET /api/v1/admin/usuarios/roles
    @GetMapping("/roles")
    public ResponseEntity<java.util.List<Map<String, Object>>> listarRoles() {
        return ResponseEntity.ok(usuarioAdminService.listarRoles());
    }

    // DELETE /api/v1/admin/usuarios/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        usuarioAdminService.eliminarUsuarioAdmin(id);
        return ResponseEntity.ok(Map.of("mensaje", "Usuario eliminado correctamente."));
    }

    // ── DTOs ─────────────────────────────────────────────────────────
    public record UsuarioEditarRequest(
            @NotBlank String nombres,
            @NotBlank String apellidos,
            @NotBlank @Email String correo,
            String telefono,
            String tipoDocumento,
            String nroDocumento,
            @NotNull Long idRol,
            @NotNull Integer estado
    ) {}

    public record CambiarEstadoRequest(
            @NotNull Integer estado
    ) {}
}