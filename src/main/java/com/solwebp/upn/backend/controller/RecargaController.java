package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.RecargaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/recargas")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class RecargaController {

    private final RecargaService recargaService;

    public RecargaController(RecargaService recargaService) {
        this.recargaService = recargaService;
    }

    // GET /api/v1/recargas/tarjetas
    // Usado por el guard de Angular — si lanza excepción → 404 → bloquea ruta
    @GetMapping("/tarjetas")
    public ResponseEntity<List<Map<String, Object>>> obtenerTarjetasParaRecarga() {
        return ResponseEntity.ok(
                recargaService.obtenerTarjetasParaRecarga(extraerIdUsuario()));
    }

    // POST /api/v1/recargas
    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarRecarga(
            @Valid @RequestBody RegistrarRecargaRequest body) {

        Map<String, Object> resultado = recargaService.registrarRecarga(
                body.idTarjetaUsuario(),
                extraerIdUsuario(),
                body.idMetodoPago(),
                body.monto(),
                body.canal()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    // GET /api/v1/recargas/{idTarjetaUsuario}/historial
    @GetMapping("/{idTarjetaUsuario}/historial")
    public ResponseEntity<List<Map<String, Object>>> obtenerHistorial(
            @PathVariable Long idTarjetaUsuario) {

        return ResponseEntity.ok(
                recargaService.obtenerHistorialRecargas(
                        idTarjetaUsuario, extraerIdUsuario()));
    }

    // GET /api/v1/recargas/metodos-pago
    @GetMapping("/metodos-pago")
    public ResponseEntity<List<Map<String, Object>>> obtenerMetodosPago() {
        return ResponseEntity.ok(recargaService.obtenerMetodosPago());
    }

    // ── Helper ───────────────────────────────────────────────────────
    private Long extraerIdUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Long.parseLong(auth.getName());
    }

    // ── DTOs ─────────────────────────────────────────────────────────
    public record RegistrarRecargaRequest(
            @NotNull                        Long   idTarjetaUsuario,
            @NotNull                        Long   idMetodoPago,
            @NotNull @Positive              Double monto,
            @Size(max = 100)                String canal
    ) {}
}