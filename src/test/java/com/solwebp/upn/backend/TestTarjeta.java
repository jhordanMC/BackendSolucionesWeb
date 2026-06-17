package com.solwebp.upn.backend;

import com.solwebp.upn.backend.repository.TarjetaRepository;
import com.solwebp.upn.backend.service.TarjetaService;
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

public class TestTarjeta {

    @Mock
    private TarjetaRepository tarjetaRepository;

    private TarjetaService tarjetaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        tarjetaService = new TarjetaService(tarjetaRepository);
    }

    // ── obtenerTarjetas ───────────────────────────────────────────────

    @Test
    void obtenerTarjetas_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_CURSOR", List.of());

        when(tarjetaRepository.obtenerTarjetasUsuario(1L)).thenReturn(res);

        List<Map<String, Object>> lista = tarjetaService.obtenerTarjetas(1L);
        assertNotNull(lista);
    }

    @Test
    void obtenerTarjetas_usuarioNoEncontrado() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(tarjetaRepository.obtenerTarjetasUsuario(1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.obtenerTarjetas(1L)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void obtenerTarjetas_errorInterno() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 99);

        when(tarjetaRepository.obtenerTarjetasUsuario(1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.obtenerTarjetas(1L)
        );
        assertEquals(500, ex.getStatusCode().value());
    }

    // ── agregarTarjeta ────────────────────────────────────────────────

    @Test
    void agregarTarjeta_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_MENSAJE", "Tarjeta agregada correctamente.");
        res.put("P_ID_TARJETA_USUARIO", 10L);

        when(tarjetaRepository.agregarTarjeta(1L, "ABC123", "Mi tarjeta")).thenReturn(res);

        Map<String, Object> resultado = tarjetaService.agregarTarjeta(1L, "ABC123", "Mi tarjeta");
        assertEquals("Tarjeta agregada correctamente.", resultado.get("mensaje"));
    }

    @Test
    void agregarTarjeta_tarjetaNoEncontrada() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(tarjetaRepository.agregarTarjeta(1L, "XXX", null)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.agregarTarjeta(1L, "XXX", null)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void agregarTarjeta_yaVinculadaAlMismoUsuario() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 2);

        when(tarjetaRepository.agregarTarjeta(1L, "ABC123", null)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.agregarTarjeta(1L, "ABC123", null)
        );
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void agregarTarjeta_pertenecaOtroUsuario() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 3);

        when(tarjetaRepository.agregarTarjeta(1L, "ABC123", null)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.agregarTarjeta(1L, "ABC123", null)
        );
        assertEquals(409, ex.getStatusCode().value());
    }

    // ── editarTarjeta ─────────────────────────────────────────────────

    @Test
    void editarTarjeta_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);

        when(tarjetaRepository.editarTarjeta(5L, 1L, "Nuevo alias")).thenReturn(res);

        assertDoesNotThrow(() -> tarjetaService.editarTarjeta(5L, 1L, "Nuevo alias"));
    }

    @Test
    void editarTarjeta_noEncontrada() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(tarjetaRepository.editarTarjeta(5L, 1L, "Alias")).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.editarTarjeta(5L, 1L, "Alias")
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    // ── eliminarTarjeta ───────────────────────────────────────────────

    @Test
    void eliminarTarjeta_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);

        when(tarjetaRepository.eliminarTarjeta(5L, 1L)).thenReturn(res);

        assertDoesNotThrow(() -> tarjetaService.eliminarTarjeta(5L, 1L));
    }

    @Test
    void eliminarTarjeta_noEncontrada() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(tarjetaRepository.eliminarTarjeta(5L, 1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.eliminarTarjeta(5L, 1L)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    // ── obtenerSaldo ──────────────────────────────────────────────────

    @Test
    void obtenerSaldo_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_CODIGO_TARJETA", "ABC123");
        res.put("P_SALDO", 50.0);

        when(tarjetaRepository.obtenerSaldo(5L, 1L)).thenReturn(res);

        Map<String, Object> resultado = tarjetaService.obtenerSaldo(5L, 1L);
        assertEquals(50.0, resultado.get("saldo"));
        assertEquals("ABC123", resultado.get("codigoTarjeta"));
    }

    @Test
    void obtenerSaldo_noEncontrada() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(tarjetaRepository.obtenerSaldo(5L, 1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> tarjetaService.obtenerSaldo(5L, 1L)
        );
        assertEquals(404, ex.getStatusCode().value());
    }
}
