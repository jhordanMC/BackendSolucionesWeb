package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.GestionarLineasService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/lineas")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
@PreAuthorize("hasAuthority('Administrador')")
public class GestionarLineasController {

    private final GestionarLineasService service;

    public GestionarLineasController(GestionarLineasService service) {
        this.service = service;
    }

    /* ════════════════════════ LÍNEAS ════════════════════════ */

    // GET /api/v1/admin/lineas
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listarLineas() {
        return ResponseEntity.ok(service.listarLineas());
    }

    // POST /api/v1/admin/lineas
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearLinea(@Valid @RequestBody LineaRequest body) {
        Long idLinea = service.crearLinea(body.nombre(), body.idEmpresa());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("idLinea", idLinea, "mensaje", "Línea creada correctamente."));
    }

    // PUT /api/v1/admin/lineas/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> actualizarLinea(
            @PathVariable Long id, @Valid @RequestBody LineaRequest body) {
        service.actualizarLinea(id, body.nombre(), body.idEmpresa());
        return ResponseEntity.ok(Map.of("mensaje", "Línea actualizada correctamente."));
    }

    // DELETE /api/v1/admin/lineas/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminarLinea(@PathVariable Long id) {
        service.eliminarLinea(id);
        return ResponseEntity.ok(Map.of("mensaje", "Línea eliminada correctamente."));
    }

    /* ════════════════════════ RUTAS ════════════════════════ */

    // GET /api/v1/admin/lineas/{idLinea}/rutas
    @GetMapping("/{idLinea}/rutas")
    public ResponseEntity<List<Map<String, Object>>> listarRutas(@PathVariable Long idLinea) {
        return ResponseEntity.ok(service.listarRutasLinea(idLinea));
    }

    // POST /api/v1/admin/lineas/{idLinea}/rutas
    @PostMapping("/{idLinea}/rutas")
    public ResponseEntity<Map<String, Object>> crearRuta(
            @PathVariable Long idLinea, @Valid @RequestBody RutaRequest body) {
        Long idRuta = service.crearRuta(idLinea, body.idaVuelta());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("idRuta", idRuta, "mensaje", "Ruta creada correctamente."));
    }

    // DELETE /api/v1/admin/lineas/rutas/{idRuta}
    @DeleteMapping("/rutas/{idRuta}")
    public ResponseEntity<Map<String, String>> eliminarRuta(@PathVariable Long idRuta) {
        service.eliminarRuta(idRuta);
        return ResponseEntity.ok(Map.of("mensaje", "Ruta eliminada correctamente."));
    }

    /* ════════════════════════ PARADEROS ════════════════════════ */

    // GET /api/v1/admin/lineas/rutas/{idRuta}/paraderos
    @GetMapping("/rutas/{idRuta}/paraderos")
    public ResponseEntity<List<Map<String, Object>>> listarParaderos(@PathVariable Long idRuta) {
        return ResponseEntity.ok(service.listarParaderosRuta(idRuta));
    }

    // POST /api/v1/admin/lineas/rutas/{idRuta}/paraderos
    @PostMapping("/rutas/{idRuta}/paraderos")
    public ResponseEntity<Map<String, Object>> agregarParadero(
            @PathVariable Long idRuta, @Valid @RequestBody ParaderoRequest body) {
        Long idParadero = service.agregarParaderoRuta(
                idRuta, body.nombre(), body.direccion(), body.latitud(), body.longitud(), body.km());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("idParadero", idParadero, "mensaje", "Paradero agregado correctamente."));
    }

    // PUT /api/v1/admin/lineas/rutas/{idRuta}/paraderos/{idParadero}
    @PutMapping("/rutas/{idRuta}/paraderos/{idParadero}")
    public ResponseEntity<Map<String, String>> editarParadero(
            @PathVariable Long idRuta, @PathVariable Long idParadero, @Valid @RequestBody ParaderoRequest body) {
        service.editarParaderoRuta(
                idRuta, idParadero, body.nombre(), body.direccion(), body.latitud(), body.longitud(), body.km());
        return ResponseEntity.ok(Map.of("mensaje", "Paradero actualizado correctamente."));
    }

    // DELETE /api/v1/admin/lineas/rutas/{idRuta}/paraderos/{idParadero}
    @DeleteMapping("/rutas/{idRuta}/paraderos/{idParadero}")
    public ResponseEntity<Map<String, String>> eliminarParadero(
            @PathVariable Long idRuta, @PathVariable Long idParadero) {
        service.eliminarParaderoRuta(idRuta, idParadero);
        return ResponseEntity.ok(Map.of("mensaje", "Paradero eliminado correctamente."));
    }

    // PUT /api/v1/admin/lineas/rutas/{idRuta}/paraderos/orden
    // body: { "idsEnOrden": [15, 9, 22, 3] } — igual al resultado del drag&drop del front
    @PutMapping("/rutas/{idRuta}/paraderos/orden")
    public ResponseEntity<Map<String, String>> reordenarParaderos(
            @PathVariable Long idRuta, @Valid @RequestBody ReordenarRequest body) {
        service.reordenarParaderosRuta(idRuta, body.idsEnOrden());
        return ResponseEntity.ok(Map.of("mensaje", "Orden actualizado correctamente."));
    }

    /* ════════════════════════ HORARIOS ════════════════════════ */

    // GET /api/v1/admin/lineas/rutas/{idRuta}/horarios
    @GetMapping("/rutas/{idRuta}/horarios")
    public ResponseEntity<List<Map<String, Object>>> listarHorarios(@PathVariable Long idRuta) {
        return ResponseEntity.ok(service.listarHorariosRuta(idRuta));
    }

    // POST /api/v1/admin/lineas/rutas/{idRuta}/horarios
    @PostMapping("/rutas/{idRuta}/horarios")
    public ResponseEntity<Map<String, Object>> asignarHorario(
            @PathVariable Long idRuta, @Valid @RequestBody HorarioRequest body) {
        Long idHorario = service.asignarHorario(
                idRuta, body.lunes(), body.martes(), body.miercoles(), body.jueves(),
                body.viernes(), body.sabado(), body.domingo(), body.horaInicio(), body.horaFin());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("idHorario", idHorario, "mensaje", "Horario agregado correctamente."));
    }

    // PUT /api/v1/admin/lineas/horarios/{idHorario}
    @PutMapping("/horarios/{idHorario}")
    public ResponseEntity<Map<String, String>> editarHorario(
            @PathVariable Long idHorario, @Valid @RequestBody HorarioRequest body) {
        service.editarHorario(
                idHorario, body.lunes(), body.martes(), body.miercoles(), body.jueves(),
                body.viernes(), body.sabado(), body.domingo(), body.horaInicio(), body.horaFin());
        return ResponseEntity.ok(Map.of("mensaje", "Horario actualizado correctamente."));
    }

    // DELETE /api/v1/admin/lineas/horarios/{idHorario}
    @DeleteMapping("/horarios/{idHorario}")
    public ResponseEntity<Map<String, String>> eliminarHorario(@PathVariable Long idHorario) {
        service.eliminarHorario(idHorario);
        return ResponseEntity.ok(Map.of("mensaje", "Horario eliminado correctamente."));
    }

    /* ── DTOs ─────────────────────────────────────────────────────────── */

    public record LineaRequest(
            @NotBlank String nombre,
            @NotNull Long idEmpresa
    ) {}

    public record RutaRequest(
            @NotBlank String idaVuelta // "ida" | "vuelta"
    ) {}

    public record ParaderoRequest(
            @NotBlank String nombre,
            String direccion,
            @NotNull Double latitud,
            @NotNull Double longitud,
            Double km
    ) {}

    public record ReordenarRequest(
            @NotEmpty List<Long> idsEnOrden
    ) {}

    public record HorarioRequest(
            boolean lunes, boolean martes, boolean miercoles, boolean jueves,
            boolean viernes, boolean sabado, boolean domingo,
            @NotBlank String horaInicio, // "HH:mm"
            @NotBlank String horaFin
    ) {}
}