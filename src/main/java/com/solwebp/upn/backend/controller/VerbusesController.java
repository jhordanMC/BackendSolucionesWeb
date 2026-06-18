package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.VerbusesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/verbuses")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class VerbusesController {

    private final VerbusesService verbusesService;

    public VerbusesController(VerbusesService verbusesService) {
        this.verbusesService = verbusesService;
    }

    // GET /api/v1/verbuses/lineas
    // Lista todas las líneas activas con horario y días de operación
    @GetMapping("/lineas")
    public ResponseEntity<List<Map<String, Object>>> obtenerLineas() {
        return ResponseEntity.ok(verbusesService.obtenerLineas());
    }

    // GET /api/v1/verbuses/{idLinea}/paraderos?direccion=ida
    // Paraderos de la ruta ida o vuelta de una línea, ordenados
    @GetMapping("/{idLinea}/paraderos")
    public ResponseEntity<List<Map<String, Object>>> obtenerParaderosRuta(
            @PathVariable Long idLinea,
            @RequestParam(defaultValue = "ida") String direccion) {

        return ResponseEntity.ok(
                verbusesService.obtenerParaderosRuta(idLinea, direccion));
    }

    // GET /api/v1/verbuses/{idLinea}/buses
    // Buses activos de una línea con conductor y turno asignado
    @GetMapping("/{idLinea}/buses")
    public ResponseEntity<List<Map<String, Object>>> obtenerBusesLinea(
            @PathVariable Long idLinea) {

        return ResponseEntity.ok(verbusesService.obtenerBusesLinea(idLinea));
    }
}