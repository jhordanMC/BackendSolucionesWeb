package com.solwebp.upn.backend;

import com.solwebp.upn.backend.repository.RecargaRepository;
import com.solwebp.upn.backend.service.RecargaService;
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

public class TestRecarga {

    @Mock
    private RecargaRepository recargaRepository;

    private RecargaService recargaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        recargaService = new RecargaService(recargaRepository);
    }

    // ── obtenerTarjetasParaRecarga ────────────────────────────────────

    @Test
    void obtenerTarjetasParaRecarga_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_CURSOR", List.of());

        when(recargaRepository.obtenerTarjetasParaRecarga(1L)).thenReturn(res);

        List<Map<String, Object>> lista = recargaService.obtenerTarjetasParaRecarga(1L);
        assertNotNull(lista);
    }

    @Test
    void obtenerTarjetasParaRecarga_sinTarjetas() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(recargaRepository.obtenerTarjetasParaRecarga(1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.obtenerTarjetasParaRecarga(1L)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void obtenerTarjetasParaRecarga_errorInterno() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 99);

        when(recargaRepository.obtenerTarjetasParaRecarga(1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.obtenerTarjetasParaRecarga(1L)
        );
        assertEquals(500, ex.getStatusCode().value());
    }

    // ── registrarRecarga ──────────────────────────────────────────────

    @Test
    void registrarRecarga_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_MENSAJE", "Recarga exitosa.");
        res.put("P_ID_RECARGA", 100L);
        res.put("P_SALDO_NUEVO", 80.0);

        when(recargaRepository.registrarRecarga(5L, 1L, 2L, 30.0, "APP")).thenReturn(res);

        Map<String, Object> resultado = recargaService.registrarRecarga(5L, 1L, 2L, 30.0, "APP");
        assertEquals("Recarga exitosa.", resultado.get("mensaje"));
        assertEquals(80.0, resultado.get("saldoNuevo"));
    }

    @Test
    void registrarRecarga_tarjetaNoEncontrada() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(recargaRepository.registrarRecarga(5L, 1L, 2L, 30.0, "APP")).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.registrarRecarga(5L, 1L, 2L, 30.0, "APP")
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void registrarRecarga_montoInvalido() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 2);

        when(recargaRepository.registrarRecarga(5L, 1L, 2L, 0.0, "APP")).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.registrarRecarga(5L, 1L, 2L, 0.0, "APP")
        );
        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void registrarRecarga_metodoPagoInactivo() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 3);

        when(recargaRepository.registrarRecarga(5L, 1L, 99L, 30.0, "APP")).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.registrarRecarga(5L, 1L, 99L, 30.0, "APP")
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    // ── obtenerHistorialRecargas ──────────────────────────────────────

    @Test
    void obtenerHistorialRecargas_exitoso() {
        Map<String, Object> fila = new HashMap<>();
        fila.put("ID_RECARGA", 1L);
        fila.put("MONTO", 30.0);
        fila.put("FECHA_RECARGA", "2026-06-01");
        fila.put("CANAL", "APP");
        fila.put("METODO_PAGO", "Yape");
        fila.put("METODO_IMAGEN", "yape.png");

        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_CURSOR", List.of(fila));

        when(recargaRepository.obtenerHistorialRecargas(5L, 1L)).thenReturn(res);

        List<Map<String, Object>> historial = recargaService.obtenerHistorialRecargas(5L, 1L);
        assertEquals(1, historial.size());
        assertEquals(30.0, historial.get(0).get("monto"));
    }

    @Test
    void obtenerHistorialRecargas_tarjetaNoEncontrada() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(recargaRepository.obtenerHistorialRecargas(5L, 1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.obtenerHistorialRecargas(5L, 1L)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    // ── obtenerMetodosPago ────────────────────────────────────────────

    @Test
    void obtenerMetodosPago_exitoso() {
        Map<String, Object> fila = new HashMap<>();
        fila.put("ID_METODO_PAGO", 1L);
        fila.put("NOMBRE", "Yape");
        fila.put("DESCRIPCION", "Pago con Yape");
        fila.put("IMAGEN_URL", "yape.png");

        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_CURSOR", List.of(fila));

        when(recargaRepository.obtenerMetodosPago()).thenReturn(res);

        List<Map<String, Object>> metodos = recargaService.obtenerMetodosPago();
        assertEquals(1, metodos.size());
        assertEquals("Yape", metodos.get(0).get("nombre"));
    }

    @Test
    void obtenerMetodosPago_errorInterno() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 99);

        when(recargaRepository.obtenerMetodosPago()).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> recargaService.obtenerMetodosPago()
        );
        assertEquals(500, ex.getStatusCode().value());
    }
}
