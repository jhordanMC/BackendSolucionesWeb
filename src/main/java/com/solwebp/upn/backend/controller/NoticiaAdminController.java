package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.NoticiaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/noticias")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
@PreAuthorize("hasAuthority('Administrador')")
public class NoticiaAdminController {

    private final NoticiaService noticiaService;

    public NoticiaAdminController(NoticiaService noticiaService) {
        this.noticiaService = noticiaService;
    }

    // GET /api/v1/admin/noticias?categoria=Todas&busqueda=&pagina=1&tamPagina=6
    @GetMapping
    public ResponseEntity<Map<String, Object>> listar(
            @RequestParam(defaultValue = "Todas") String categoria,
            @RequestParam(required = false)        String busqueda,
            @RequestParam(defaultValue = "1")       int pagina,
            @RequestParam(defaultValue = "6")       int tamPagina) {

        return ResponseEntity.ok(
                noticiaService.listarNoticiasAdmin(categoria, busqueda, pagina, tamPagina)
        );
    }

    // GET /api/v1/admin/noticias/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(noticiaService.obtenerNoticiaAdmin(id));
    }

    // POST /api/v1/admin/noticias
    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody NoticiaRequest body) {
        Long idUsuario = extraerIdUsuario();
        Long idNoticia = noticiaService.crearNoticia(
                idUsuario, body.titulo(), body.contenidoHtml(), body.lead(),
                body.categoria(), body.imagenUrl(), body.publicada(), body.destacada()
        );
        return ResponseEntity.ok(Map.of(
                "mensaje",    "Noticia creada correctamente.",
                "idNoticia",  idNoticia
        ));
    }

    // PUT /api/v1/admin/noticias/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> editar(
            @PathVariable Long id, @Valid @RequestBody NoticiaRequest body) {

        noticiaService.editarNoticia(
                id, body.titulo(), body.contenidoHtml(), body.lead(),
                body.categoria(), body.imagenUrl(), body.publicada(), body.destacada()
        );
        return ResponseEntity.ok(Map.of("mensaje", "Noticia actualizada correctamente."));
    }

    // DELETE /api/v1/admin/noticias/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long id) {
        noticiaService.eliminarNoticia(id);
        return ResponseEntity.ok(Map.of("mensaje", "Noticia eliminada correctamente."));
    }

    // PATCH /api/v1/admin/noticias/{id}/publicacion
    @PatchMapping("/{id}/publicacion")
    public ResponseEntity<Map<String, Object>> cambiarPublicacion(@PathVariable Long id) {
        boolean publicadaActual = noticiaService.cambiarPublicacionNoticia(id);
        return ResponseEntity.ok(Map.of(
                "mensaje",   "Estado de publicación actualizado.",
                "publicada", publicadaActual
        ));
    }

    // PATCH /api/v1/admin/noticias/{id}/destacada
    @PatchMapping("/{id}/destacada")
    public ResponseEntity<Map<String, Object>> toggleDestacada(@PathVariable Long id) {
        boolean destacadaActual = noticiaService.toggleDestacadaNoticia(id);
        return ResponseEntity.ok(Map.of(
                "mensaje",    "Noticia destacada actualizada.",
                "destacada",  destacadaActual
        ));
    }

    // ── Helper ───────────────────────────────────────────────────────
    private Long extraerIdUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Long.parseLong(auth.getName());
    }

    // ── DTO ──────────────────────────────────────────────────────────
    public record NoticiaRequest(
            @NotBlank String titulo,
            @NotBlank String contenidoHtml,
            @NotBlank String lead,
            @NotBlank String categoria,
            String      imagenUrl,
            @NotNull   Boolean publicada,
            @NotNull   Boolean destacada
    ) {}
}