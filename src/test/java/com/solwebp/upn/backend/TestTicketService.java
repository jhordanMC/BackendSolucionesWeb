package com.solwebp.upn.backend;

import com.solwebp.upn.backend.repository.TicketRepository;
import com.solwebp.upn.backend.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TestTicketService {

    @Mock
    private TicketRepository repo;

    private TicketService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TicketService(repo);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Map<String, Object> res(int resultado) {
        Map<String, Object> map = new HashMap<>();
        map.put("P_RESULTADO", resultado);
        return map;
    }

    // ════════════════════════════════════════════════════════════════════════
    // crearTicket
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void crearTicket_exitoso_retornaIdTicket() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_ID_TICKET", 55L);
        when(repo.crearTicket(1L, "Reclamo", "Mi bus no llegó", null, null))
                .thenReturn(respuesta);

        Long id = service.crearTicket(1L, "Reclamo", "Mi bus no llegó", null, null);
        assertEquals(55L, id);
    }

    @Test
    void crearTicket_usuarioNoEncontrado() {
        when(repo.crearTicket(99L, "Reclamo", "desc", null, null)).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearTicket(99L, "Reclamo", "desc", null, null));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void crearTicket_limiteUnoPorDia() {
        when(repo.crearTicket(1L, "Reclamo", "desc", null, null)).thenReturn(res(2));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearTicket(1L, "Reclamo", "desc", null, null));
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void crearTicket_errorInterno() {
        when(repo.crearTicket(1L, "Reclamo", "desc", null, null)).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.crearTicket(1L, "Reclamo", "desc", null, null));
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // statsTicketsAdmin
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void statsTicketsAdmin_exitoso() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_TOTAL",       10);
        respuesta.put("P_PENDIENTES",  6);
        respuesta.put("P_RESPONDIDOS", 4);
        when(repo.statsTicketsAdmin()).thenReturn(respuesta);

        Map<String, Object> stats = service.statsTicketsAdmin();
        assertEquals(10, stats.get("total"));
        assertEquals(6,  stats.get("pendientes"));
        assertEquals(4,  stats.get("respondidos"));
    }

    @Test
    void statsTicketsAdmin_errorInterno() {
        when(repo.statsTicketsAdmin()).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.statsTicketsAdmin());
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // listarTicketsAdmin
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void listarTicketsAdmin_exitoso_mapeaCamposCorrectamente() {
        Map<String, Object> fila = new HashMap<>();
        fila.put("ID_TICKET",         1L);
        fila.put("ID_USUARIO",        2L);
        fila.put("NOMBRE_USUARIO",    "Juan Perez");
        fila.put("CORREO_ELECTRONICO","juan@test.com");
        fila.put("TIPO",              "Reclamo");
        fila.put("DESCRIPCION",       "Mi bus no llegó");
        fila.put("TIENE_IMAGEN",      0);
        fila.put("ESTADO",            "Pendiente");
        fila.put("RESPUESTA",         null);
        fila.put("FECHA_CREACION",    "2026-06-23");
        fila.put("FECHA_RESPUESTA",   null);

        Map<String, Object> respuesta = res(0);
        respuesta.put("P_CURSOR", List.of(fila));
        when(repo.listarTicketsAdmin("Pendiente", "")).thenReturn(respuesta);

        List<Map<String, Object>> lista = service.listarTicketsAdmin("Pendiente", "");

        assertEquals(1, lista.size());
        assertEquals("Juan Perez",    lista.get(0).get("nombreUsuario"));
        assertEquals("Reclamo",       lista.get(0).get("tipo"));
        assertEquals(false,           lista.get(0).get("tieneImagen"));
        assertEquals("Pendiente",     lista.get(0).get("estado"));
    }

    @Test
    void listarTicketsAdmin_cursorVacio_retornaListaVacia() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_CURSOR", null);
        when(repo.listarTicketsAdmin(null, null)).thenReturn(respuesta);

        List<Map<String, Object>> lista = service.listarTicketsAdmin(null, null);
        assertTrue(lista.isEmpty());
    }

    @Test
    void listarTicketsAdmin_tieneImagen_mapea1ComoTrue() {
        Map<String, Object> fila = new HashMap<>();
        fila.put("ID_TICKET",         2L);
        fila.put("ID_USUARIO",        1L);
        fila.put("NOMBRE_USUARIO",    "Ana");
        fila.put("CORREO_ELECTRONICO","ana@test.com");
        fila.put("TIPO",              "Sugerencia");
        fila.put("DESCRIPCION",       "Texto");
        fila.put("TIENE_IMAGEN",      1);
        fila.put("ESTADO",            "Respondido");
        fila.put("RESPUESTA",         "Gracias");
        fila.put("FECHA_CREACION",    "2026-06-20");
        fila.put("FECHA_RESPUESTA",   "2026-06-21");

        Map<String, Object> respuesta = res(0);
        respuesta.put("P_CURSOR", List.of(fila));
        when(repo.listarTicketsAdmin(null, null)).thenReturn(respuesta);

        List<Map<String, Object>> lista = service.listarTicketsAdmin(null, null);
        assertEquals(true, lista.get(0).get("tieneImagen"));
    }

    @Test
    void listarTicketsAdmin_errorInterno() {
        when(repo.listarTicketsAdmin(any(), any())).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.listarTicketsAdmin(null, null));
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // obtenerTicketAdmin
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void obtenerTicketAdmin_exitoso_mapeaCamposCorrectamente() {
        Map<String, Object> fila = new HashMap<>();
        fila.put("ID_TICKET",         10L);
        fila.put("ID_USUARIO",        1L);
        fila.put("NOMBRE_USUARIO",    "Carlos");
        fila.put("CORREO_ELECTRONICO","carlos@test.com");
        fila.put("TIPO",              "Reclamo");
        fila.put("DESCRIPCION",       "Descripción del reclamo");
        fila.put("IMAGEN_URL",        "https://img.url/foto.png");
        fila.put("ESTADO",            "Pendiente");
        fila.put("RESPUESTA",         null);
        fila.put("FECHA_CREACION",    "2026-06-23");
        fila.put("FECHA_RESPUESTA",   null);

        Map<String, Object> respuesta = res(0);
        respuesta.put("P_CURSOR", List.of(fila));
        when(repo.obtenerTicketAdmin(10L)).thenReturn(respuesta);

        Map<String, Object> ticket = service.obtenerTicketAdmin(10L);
        assertEquals("Carlos",                    ticket.get("nombreUsuario"));
        assertEquals("https://img.url/foto.png",  ticket.get("imagenUrl"));
        assertEquals("Pendiente",                  ticket.get("estado"));
    }

    @Test
    void obtenerTicketAdmin_ticketNoEncontrado_resultado1() {
        when(repo.obtenerTicketAdmin(99L)).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.obtenerTicketAdmin(99L));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void obtenerTicketAdmin_cursorVacio_lanzaNotFound() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_CURSOR", List.of());
        when(repo.obtenerTicketAdmin(99L)).thenReturn(respuesta);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.obtenerTicketAdmin(99L));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void obtenerTicketAdmin_errorInterno() {
        when(repo.obtenerTicketAdmin(1L)).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.obtenerTicketAdmin(1L));
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // responderTicket
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void responderTicket_exitoso() {
        when(repo.responderTicket(1L, 2L, "Gracias por tu reporte.")).thenReturn(res(0));

        assertDoesNotThrow(() -> service.responderTicket(1L, 2L, "Gracias por tu reporte."));
    }

    @Test
    void responderTicket_ticketNoEncontrado() {
        when(repo.responderTicket(99L, 2L, "Respuesta")).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.responderTicket(99L, 2L, "Respuesta"));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void responderTicket_yaRespondido() {
        when(repo.responderTicket(1L, 2L, "Otra respuesta")).thenReturn(res(2));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.responderTicket(1L, 2L, "Otra respuesta"));
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void responderTicket_errorInterno() {
        when(repo.responderTicket(1L, 2L, "Respuesta")).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.responderTicket(1L, 2L, "Respuesta"));
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // eliminarTicket
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void eliminarTicket_exitoso() {
        when(repo.eliminarTicket(1L)).thenReturn(res(0));

        assertDoesNotThrow(() -> service.eliminarTicket(1L));
    }

    @Test
    void eliminarTicket_ticketNoEncontrado() {
        when(repo.eliminarTicket(99L)).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.eliminarTicket(99L));
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void eliminarTicket_errorInterno() {
        when(repo.eliminarTicket(1L)).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.eliminarTicket(1L));
        assertEquals(500, ex.getStatusCode().value());
    }
}
