package com.solwebp.upn.backend.controller;

import com.solwebp.upn.backend.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class TicketController {

    private final TicketService service;
    public TicketController(TicketService service) { this.service = service; }

    private Long extraerIdUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Long.parseLong(auth.getName());
    }

    // POST /api/v1/tickets
    @PostMapping("/api/v1/tickets")
    public ResponseEntity<Map<String, Object>> crearTicket(@Valid @RequestBody TicketRequest body) {
        Long idUsuario = extraerIdUsuario();
        Long idTicket  = service.crearTicket(idUsuario, body.tipo(), body.descripcion(),
                body.imagenBase64(), body.imagenNombre());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("idTicket", idTicket, "mensaje", "Reporte enviado correctamente."));
    }

    // GET /api/v1/admin/tickets/stats
    @GetMapping("/api/v1/admin/tickets/stats")
    @PreAuthorize("hasAuthority('Administrador')")
    public ResponseEntity<Map<String, Object>> statsTickets() {
        return ResponseEntity.ok(service.statsTicketsAdmin());
    }

    // GET /api/v1/admin/tickets
    @GetMapping("/api/v1/admin/tickets")
    @PreAuthorize("hasAuthority('Administrador')")
    public ResponseEntity<List<Map<String, Object>>> listarTickets(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String busqueda) {
        return ResponseEntity.ok(service.listarTicketsAdmin(estado, busqueda));
    }

    // GET /api/v1/admin/tickets/{id}
    @GetMapping("/api/v1/admin/tickets/{id}")
    @PreAuthorize("hasAuthority('Administrador')")
    public ResponseEntity<Map<String, Object>> obtenerTicket(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerTicketAdmin(id));
    }

    // PUT /api/v1/admin/tickets/{id}/responder
    @PutMapping("/api/v1/admin/tickets/{id}/responder")
    @PreAuthorize("hasAuthority('Administrador')")
    public ResponseEntity<Map<String, String>> responderTicket(
            @PathVariable Long id, @Valid @RequestBody ResponderRequest body) {
        service.responderTicket(id, extraerIdUsuario(), body.respuesta());
        return ResponseEntity.ok(Map.of("mensaje", "Ticket respondido correctamente."));
    }

    // DELETE /api/v1/admin/tickets/{id}
    @DeleteMapping("/api/v1/admin/tickets/{id}")
    @PreAuthorize("hasAuthority('Administrador')")
    public ResponseEntity<Map<String, String>> eliminarTicket(@PathVariable Long id) {
        service.eliminarTicket(id);
        return ResponseEntity.ok(Map.of("mensaje", "Ticket eliminado correctamente."));
    }

    public record TicketRequest(
            @NotBlank String tipo, @NotBlank String descripcion,
            String imagenBase64, String imagenNombre) {}

    public record ResponderRequest(@NotBlank String respuesta) {}
}