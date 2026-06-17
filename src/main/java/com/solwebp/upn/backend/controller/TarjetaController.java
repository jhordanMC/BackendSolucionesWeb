package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.TarjetaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tarjetas")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class TarjetaController {

    private final TarjetaService tarjetaService;

    public TarjetaController(TarjetaService tarjetaService) {
        this.tarjetaService = tarjetaService;
    }

    // GET /api/v1/tarjetas
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> obtenerTarjetas() {
        return ResponseEntity.ok(tarjetaService.obtenerTarjetas(extraerIdUsuario()));
    }

    // POST /api/v1/tarjetas
    @PostMapping
    public ResponseEntity<Map<String, Object>> agregarTarjeta(
            @Valid @RequestBody AgregarTarjetaRequest body) {

        Map<String, Object> resultado = tarjetaService.agregarTarjeta(
                extraerIdUsuario(),
                body.codigoTarjeta(),
                body.alias()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    // PUT /api/v1/tarjetas/{idTarjetaUsuario}
    @PutMapping("/{idTarjetaUsuario}")
    public ResponseEntity<Map<String, String>> editarTarjeta(
            @PathVariable Long idTarjetaUsuario,
            @Valid @RequestBody EditarTarjetaRequest body) {

        tarjetaService.editarTarjeta(idTarjetaUsuario, extraerIdUsuario(), body.alias());
        return ResponseEntity.ok(Map.of("mensaje", "Tarjeta actualizada correctamente."));
    }

    // DELETE /api/v1/tarjetas/{idTarjetaUsuario}
    @DeleteMapping("/{idTarjetaUsuario}")
    public ResponseEntity<Map<String, String>> eliminarTarjeta(
            @PathVariable Long idTarjetaUsuario) {

        tarjetaService.eliminarTarjeta(idTarjetaUsuario, extraerIdUsuario());
        return ResponseEntity.ok(Map.of("mensaje", "Tarjeta eliminada correctamente."));
    }

    // GET /api/v1/tarjetas/{idTarjetaUsuario}/saldo
    @GetMapping("/{idTarjetaUsuario}/saldo")
    public ResponseEntity<Map<String, Object>> obtenerSaldo(
            @PathVariable Long idTarjetaUsuario) {

        return ResponseEntity.ok(tarjetaService.obtenerSaldo(idTarjetaUsuario, extraerIdUsuario()));
    }

    // ── Helper ───────────────────────────────────────────────────────
    private Long extraerIdUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Long.parseLong(auth.getName());
    }

    // ── DTOs ─────────────────────────────────────────────────────────
    public record AgregarTarjetaRequest(
            @NotBlank @Size(max = 100) String codigoTarjeta,
            @Size(max = 100)           String alias
    ) {}

    public record EditarTarjetaRequest(
            @NotBlank @Size(max = 100) String alias
    ) {}
}