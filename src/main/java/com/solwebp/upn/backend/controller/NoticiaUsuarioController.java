package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.NoticiaUsuarioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints USUARIO — base: /api/v1/noticias
 * No colisiona con NoticiaAdminController (/api/v1/admin/noticias).
 * Requieren JWT (anyRequest().authenticated() en SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/noticias")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class NoticiaUsuarioController {

    private final NoticiaUsuarioService service;

    public NoticiaUsuarioController(NoticiaUsuarioService service) {
        this.service = service;
    }

    // ── GET /api/v1/noticias?categoria=Todas&pagina=1&tamPagina=6 ───
    @GetMapping
    public ResponseEntity<Map<String, Object>> listar(
            @RequestParam(defaultValue = "Todas") String categoria,
            @RequestParam(defaultValue = "1")      int pagina,
            @RequestParam(defaultValue = "6")      int tamPagina) {

        return ResponseEntity.ok(service.listarNoticias(categoria, pagina, tamPagina));
    }

    // ── GET /api/v1/noticias/{id} ────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerDetalle(id));
    }

    // ── POST /api/v1/noticias/{id}/vista ─────────────────────────────
    @PostMapping("/{id}/vista")
    public ResponseEntity<Map<String, Object>> registrarVista(@PathVariable Long id) {
        Long idUsuario = extraerIdUsuario();
        int vistasActuales = service.registrarVista(id, idUsuario);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Vista registrada.",
                "vistas",  vistasActuales
        ));
    }

    // ── GET /api/v1/noticias/{id}/relacionadas?max=4 ─────────────────
    @GetMapping("/{id}/relacionadas")
    public ResponseEntity<List<Map<String, Object>>> relacionadas(
            @PathVariable Long id,
            @RequestParam String categoria,
            @RequestParam(defaultValue = "4") int max) {

        return ResponseEntity.ok(service.listarRelacionadas(id, categoria, max));
    }

    // ── GET /api/v1/noticias/{id}/comentarios ────────────────────────
    @GetMapping("/{id}/comentarios")
    public ResponseEntity<Map<String, Object>> comentarios(@PathVariable Long id) {
        Long idUsuario = extraerIdUsuario();
        return ResponseEntity.ok(service.listarComentarios(id, idUsuario));
    }

    // ── GET /api/v1/noticias/comentarios/{idComentario}/respuestas ───
    @GetMapping("/comentarios/{idComentario}/respuestas")
    public ResponseEntity<List<Map<String, Object>>> respuestas(
            @PathVariable Long idComentario) {

        Long idUsuario = extraerIdUsuario();
        return ResponseEntity.ok(service.listarRespuestas(idComentario, idUsuario));
    }

    // ── POST /api/v1/noticias/{id}/comentarios ───────────────────────
    @PostMapping("/{id}/comentarios")
    public ResponseEntity<Map<String, Object>> crearComentario(
            @PathVariable Long id,
            @Valid @RequestBody ComentarioRequest body) {

        Long idUsuario = extraerIdUsuario();
        Long idComentario = service.crearComentario(id, idUsuario, body.idComentarioPadre(), body.contenido());
        return ResponseEntity.ok(Map.of(
                "mensaje",      "Comentario publicado correctamente.",
                "idComentario", idComentario
        ));
    }

    // ── DELETE /api/v1/noticias/comentarios/{idComentario} ───────────
    @DeleteMapping("/comentarios/{idComentario}")
    public ResponseEntity<Map<String, String>> eliminarComentario(
            @PathVariable Long idComentario) {

        Long idUsuario = extraerIdUsuario();
        service.eliminarComentario(idComentario, idUsuario);
        return ResponseEntity.ok(Map.of("mensaje", "Comentario eliminado correctamente."));
    }

    // ── POST /api/v1/noticias/comentarios/{idComentario}/like ────────
    @PostMapping("/comentarios/{idComentario}/like")
    public ResponseEntity<Map<String, Object>> toggleLike(
            @PathVariable Long idComentario) {

        Long idUsuario = extraerIdUsuario();
        return ResponseEntity.ok(service.toggleLike(idComentario, idUsuario));
    }

    // ── Helper ───────────────────────────────────────────────────────
    private Long extraerIdUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Long.parseLong(auth.getName());
    }

    // ── DTO ──────────────────────────────────────────────────────────
    public record ComentarioRequest(
            Long   idComentarioPadre,   // null = comentario raíz
            @NotBlank String contenido
    ) {}
}