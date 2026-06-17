package com.solwebp.upn.backend;

import com.solwebp.upn.backend.repository.PerfilRepository;
import com.solwebp.upn.backend.service.PerfilService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TestPerfil {

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private PerfilService perfilService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        perfilService = new PerfilService(perfilRepository, passwordEncoder);
    }

    // ── obtenerPerfil ─────────────────────────────────────────────────

    @Test
    void obtenerPerfil_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_NOMBRES", "Juan");
        res.put("P_APELLIDOS", "Perez");
        res.put("P_TIPO_DOCUMENTO", "DNI");
        res.put("P_NRO_DOCUMENTO", "12345678");
        res.put("P_CORREO", "juan@correo.com");
        res.put("P_TELEFONO", "987654321");
        res.put("P_TIPO_TARJETA", null);

        when(perfilRepository.obtenerPerfil(1L)).thenReturn(res);

        Map<String, Object> perfil = perfilService.obtenerPerfil(1L);
        assertEquals("Juan", perfil.get("nombres"));
        assertEquals("Sin tarjeta asignada", perfil.get("tipoTarjeta"));
    }

    @Test
    void obtenerPerfil_usuarioNoEncontrado() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(perfilRepository.obtenerPerfil(1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> perfilService.obtenerPerfil(1L)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void obtenerPerfil_errorInterno() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 99);

        when(perfilRepository.obtenerPerfil(1L)).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> perfilService.obtenerPerfil(1L)
        );
        assertEquals(500, ex.getStatusCode().value());
    }

    // ── editarPerfil ──────────────────────────────────────────────────

    @Test
    void editarPerfil_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);

        when(perfilRepository.editarPerfil(1L, "Juan", "Perez", "DNI", "12345678", "987654321"))
                .thenReturn(res);

        assertDoesNotThrow(() ->
                perfilService.editarPerfil(1L, "Juan", "Perez", "DNI", "12345678", "987654321")
        );
    }

    @Test
    void editarPerfil_usuarioNoEncontrado() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(perfilRepository.editarPerfil(1L, "Juan", "Perez", "DNI", "12345678", null))
                .thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> perfilService.editarPerfil(1L, "Juan", "Perez", "DNI", "12345678", null)
        );
        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void editarPerfil_documentoDuplicado() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 2);

        when(perfilRepository.editarPerfil(1L, "Juan", "Perez", "DNI", "99999999", null))
                .thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> perfilService.editarPerfil(1L, "Juan", "Perez", "DNI", "99999999", null)
        );
        assertEquals(409, ex.getStatusCode().value());
    }

    // ── cambiarContrasena ─────────────────────────────────────────────

    @Test
    void cambiarContrasena_exitoso() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_HASH_ACTUAL", "hash_actual");

        when(perfilRepository.cambiarContrasena(1L, "")).thenReturn(res);
        when(passwordEncoder.matches("pass123", "hash_actual")).thenReturn(true);
        when(passwordEncoder.encode("nueva123")).thenReturn("nuevo_hash");

        assertDoesNotThrow(() -> perfilService.cambiarContrasena(1L, "pass123", "nueva123"));
        verify(perfilRepository).cambiarContrasena(1L, "nuevo_hash");
    }

    @Test
    void cambiarContrasena_contrasenaActualIncorrecta() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 0);
        res.put("P_HASH_ACTUAL", "hash_actual");

        when(perfilRepository.cambiarContrasena(1L, "")).thenReturn(res);
        when(passwordEncoder.matches("wrongpass", "hash_actual")).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> perfilService.cambiarContrasena(1L, "wrongpass", "nueva123")
        );
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void cambiarContrasena_usuarioNoEncontrado() {
        Map<String, Object> res = new HashMap<>();
        res.put("P_RESULTADO", 1);

        when(perfilRepository.cambiarContrasena(1L, "")).thenReturn(res);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> perfilService.cambiarContrasena(1L, "pass123", "nueva123")
        );
        assertEquals(404, ex.getStatusCode().value());
    }
}
