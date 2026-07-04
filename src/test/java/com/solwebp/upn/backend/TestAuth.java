package com.solwebp.upn.backend;

import com.solwebp.upn.backend.repository.AuthRepository;
import com.solwebp.upn.backend.service.AuthService;
import com.solwebp.upn.backend.util.JwtUtil;

import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TestAuth {

    @Mock private AuthRepository  authRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JavaMailSender  mailSender;
    @Mock private JwtUtil         jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(authRepo, passwordEncoder, mailSender, jwtUtil);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Map<String, Object> res(int resultado) {
        Map<String, Object> map = new HashMap<>();
        map.put("P_RESULTADO", resultado);
        return map;
    }

    private void mockMailSender() {
        when(mailSender.createMimeMessage()).thenReturn(mock(MimeMessage.class));
    }

    // ════════════════════════════════════════════════════════════════════════
    // iniciarLogin
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void login_exitoso() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_HASH", "hash_guardado");
        respuesta.put("P_CODIGO", "123456");
        when(authRepo.loginYGenerarCodigo("user@test.com")).thenReturn(respuesta);
        when(passwordEncoder.matches("pass1234", "hash_guardado")).thenReturn(true);
        mockMailSender();

        assertDoesNotThrow(() -> authService.iniciarLogin("user@test.com", "pass1234"));
    }

    @Test
    void login_contrasenaIncorrecta() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_HASH", "hash_guardado");
        when(authRepo.loginYGenerarCodigo("user@test.com")).thenReturn(respuesta);
        when(passwordEncoder.matches("wrongpass", "hash_guardado")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.iniciarLogin("user@test.com", "wrongpass"));
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void login_credencialesInvalidas_resultado1() {
        when(authRepo.loginYGenerarCodigo("user@test.com")).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.iniciarLogin("user@test.com", "pass1234"));
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void login_cuentaDesactivada() {
        when(authRepo.loginYGenerarCodigo("user@test.com")).thenReturn(res(3));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.iniciarLogin("user@test.com", "pass1234"));
        assertEquals(403, ex.getStatusCode().value());
    }

    @Test
    void login_errorInterno() {
        when(authRepo.loginYGenerarCodigo("user@test.com")).thenReturn(res(99));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.iniciarLogin("user@test.com", "pass1234"));
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // registrar
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void registrar_exitoso() {
        when(authRepo.registrar(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(res(0));
        when(passwordEncoder.encode("pass1234")).thenReturn("hash");

        assertDoesNotThrow(() ->
                authService.registrar("Juan", "Perez", "DNI", "12345678",
                        "user@test.com", "pass1234", "987654321"));
    }

    @Test
    void registrar_correoDuplicado() {
        when(authRepo.registrar(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.registrar("Juan", "Perez", "DNI", "12345678",
                        "user@test.com", "pass1234", "987654321"));
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void registrar_documentoDuplicado() {
        when(authRepo.registrar(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(res(2));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.registrar("Juan", "Perez", "DNI", "12345678",
                        "user@test.com", "pass1234", "987654321"));
        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void registrar_rolNoEncontrado() {
        when(authRepo.registrar(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(res(3));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.registrar("Juan", "Perez", "DNI", "12345678",
                        "user@test.com", "pass1234", "987654321"));
        assertEquals(500, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // verificarCodigo
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void verificarCodigo_exitoso() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_ID_USUARIO", 1L);
        respuesta.put("P_ID_ROL",     1L);
        respuesta.put("P_NOMBRES",    "Juan");
        respuesta.put("P_NOMBRE_ROL", "Usuario");
        when(authRepo.verificar2FA("user@test.com", "123456")).thenReturn(respuesta);
        when(jwtUtil.generarToken(1L, 1L, "Juan", "Usuario")).thenReturn("token.jwt");

        String token = authService.verificarCodigo("user@test.com", "123456");
        assertEquals("token.jwt", token);
    }

    @Test
    void verificarCodigo_codigoIncorrecto() {
        when(authRepo.verificar2FA("user@test.com", "000000")).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.verificarCodigo("user@test.com", "000000"));
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void verificarCodigo_codigoExpirado() {
        when(authRepo.verificar2FA("user@test.com", "123456")).thenReturn(res(2));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.verificarCodigo("user@test.com", "123456"));
        assertEquals(410, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // reenviarCodigo
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void reenviarCodigo_exitoso() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_MENSAJE", "654321");
        when(authRepo.reenviarCodigo("user@test.com")).thenReturn(respuesta);
        mockMailSender();

        assertDoesNotThrow(() -> authService.reenviarCodigo("user@test.com"));
    }

    @Test
    void reenviarCodigo_correoNoRegistrado() {
        when(authRepo.reenviarCodigo("noexiste@test.com")).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.reenviarCodigo("noexiste@test.com"));
        assertEquals(404, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // solicitarRecuperacion
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void solicitarRecuperacion_exitoso() {
        Map<String, Object> respuesta = res(0);
        respuesta.put("P_TOKEN", "uuid-token-123");
        when(authRepo.recuperarContrasena("user@test.com")).thenReturn(respuesta);
        mockMailSender();

        assertDoesNotThrow(() -> authService.solicitarRecuperacion("user@test.com"));
    }

    @Test
    void solicitarRecuperacion_correoNoExiste() {
        when(authRepo.recuperarContrasena("noexiste@test.com")).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.solicitarRecuperacion("noexiste@test.com"));
        assertEquals(404, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // validarTokenRecuperacion
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void validarToken_valido() {
        when(authRepo.validarTokenRecuperacion("token-ok")).thenReturn(res(0));
        assertDoesNotThrow(() -> authService.validarTokenRecuperacion("token-ok"));
    }

    @Test
    void validarToken_invalido() {
        when(authRepo.validarTokenRecuperacion("token-malo")).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.validarTokenRecuperacion("token-malo"));
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void validarToken_expirado() {
        when(authRepo.validarTokenRecuperacion("token-expirado")).thenReturn(res(2));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.validarTokenRecuperacion("token-expirado"));
        assertEquals(410, ex.getStatusCode().value());
    }

    @Test
    void validarToken_yaUtilizado() {
        when(authRepo.validarTokenRecuperacion("token-usado")).thenReturn(res(3));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.validarTokenRecuperacion("token-usado"));
        assertEquals(409, ex.getStatusCode().value());
    }

    // ════════════════════════════════════════════════════════════════════════
    // resetearContrasena
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void resetearContrasena_exitoso() {
        when(authRepo.resetPassword("token-ok", "nuevo_hash")).thenReturn(res(0));
        when(passwordEncoder.encode("nueva1234")).thenReturn("nuevo_hash");

        assertDoesNotThrow(() -> authService.resetearContrasena("token-ok", "nueva1234"));
    }

    @Test
    void resetearContrasena_tokenInvalido() {
        when(authRepo.resetPassword(eq("token-malo"), any())).thenReturn(res(1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.resetearContrasena("token-malo", "nueva1234"));
        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void resetearContrasena_tokenExpirado() {
        when(authRepo.resetPassword(eq("token-expirado"), any())).thenReturn(res(2));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.resetearContrasena("token-expirado", "nueva1234"));
        assertEquals(410, ex.getStatusCode().value());
    }

    @Test
    void resetearContrasena_tokenYaUtilizado() {
        when(authRepo.resetPassword(eq("token-usado"), any())).thenReturn(res(3));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.resetearContrasena("token-usado", "nueva1234"));
        assertEquals(409, ex.getStatusCode().value());
    }
}
