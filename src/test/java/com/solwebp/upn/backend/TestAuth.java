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

    @Mock
    private AuthRepository authRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private JwtUtil jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        authService = new AuthService(
                authRepo,
                passwordEncoder,
                mailSender,
                jwtUtil
        );
    }

    @Test
    void loginCorrecto() {

        // 1. Mock del login
        Map<String, Object> respuestaLogin = new HashMap<>();
        respuestaLogin.put("P_RESULTADO", 0);
        respuestaLogin.put("P_HASH", "hash_guardado");

        when(authRepo.login("admin@correo.com", "12345678"))
                .thenReturn(respuestaLogin);

        // 2. Mock del passwordEncoder
        when(passwordEncoder.matches("12345678", "hash_guardado"))
                .thenReturn(true);

        // 3. ✅ Mock correcto: reenviarCodigo retorna Map, no void
        Map<String, Object> respuestaReenvio = new HashMap<>();
        respuestaReenvio.put("P_RESULTADO", 0);
        respuestaReenvio.put("P_MENSAJE", "123456"); // código 2FA

        when(authRepo.reenviarCodigo("admin@correo.com"))
                .thenReturn(respuestaReenvio);

        // 4. Mock del mailSender para evitar envío real de email
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        // 5. Verificar que no lanza excepción
        assertDoesNotThrow(() ->
                authService.iniciarLogin("admin@correo.com", "12345678")
        );
    }

    @Test
    void loginContrasenaIncorrecta() {

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("P_RESULTADO", 0);
        respuesta.put("P_HASH", "hash_guardado");

        when(authRepo.login("admin@correo.com", "12345678"))
                .thenReturn(respuesta);

        when(passwordEncoder.matches("12345678", "hash_guardado"))
                .thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.iniciarLogin("admin@correo.com", "12345678")
        );

        assertEquals("401 UNAUTHORIZED \"Credenciales incorrectas.\"", ex.getMessage());
    }
}