package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.AuditoriaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/auditorias")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    /**
     * GET /api/v1/admin/auditorias
     *
     * Protegido automáticamente por SecurityConfig → .hasAuthority("Administrador")
     *
     * Query params:
     *   tabla      (String,  default "Todas")      → nombre de tabla o "Todas"
     *   fechaIni   (String,  ISO yyyy-MM-dd)        → límite inferior (opcional)
     *   fechaFin   (String,  ISO yyyy-MM-dd)        → límite superior (opcional)
     *   usuario    (String)                         → filtro nombre/correo (opcional)
     *   pagina     (int,     default 1)             → 1-indexed
     *   tamPagina  (int,     default 10)            → registros por página
     *
     * Response 200:
     * {
     *   "data":           [ { id, usuario, correo, rol, tablaAfectada, operacion,
     *                         idRegistro, accion, valorAnterior, valorNuevo,
     *                         fechaDeModificacion }, ... ],
     *   "totalRegistros": 120,
     *   "pagina":         1,
     *   "tamPagina":      10,
     *   "totalPaginas":   12
     * }
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listarAuditorias(
            @RequestParam(defaultValue = "Todas")  String  tabla,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                   Date    fechaIni,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                   Date    fechaFin,
            @RequestParam(required = false)        String  usuario,
            @RequestParam(defaultValue = "1")      int     pagina,
            @RequestParam(defaultValue = "10")     int     tamPagina
    ) {
        return ResponseEntity.ok(
                auditoriaService.listarAuditorias(
                        tabla, fechaIni, fechaFin, usuario, pagina, tamPagina));
    }
}