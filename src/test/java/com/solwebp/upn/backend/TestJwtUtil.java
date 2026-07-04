package com.solwebp.upn.backend;

import com.solwebp.upn.backend.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class TestJwtUtil {

    // Mismo secret del application.properties
    private static final String SECRET      = "c0rr3d0r4zul$3cr3tK3y2025!CorredorAzulS3cur3";
    private static final long   EXPIRATION  = 3_600_000L; // 1 hora

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",       SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", EXPIRATION);
    }

    // ════════════════════════════════════════════════════════════════════════
    // generarToken
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void generarToken_retornaTokenNoNulo() {
        String token = jwtUtil.generarToken(1L, 1L, "Juan", "Usuario");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void generarToken_tieneFormatoJwt() {
        String token = jwtUtil.generarToken(1L, 1L, "Juan", "Usuario");
        // JWT tiene exactamente 3 partes separadas por punto
        assertEquals(3, token.split("\\.").length);
    }

    // ════════════════════════════════════════════════════════════════════════
    // parsearToken — claims correctos
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void parsearToken_subjectEsIdUsuario() {
        String token = jwtUtil.generarToken(42L, 1L, "Juan", "Usuario");
        Claims claims = jwtUtil.parsearToken(token);
        assertEquals("42", claims.getSubject());
    }

    @Test
    void parsearToken_claimIdRolCorrecto() {
        String token = jwtUtil.generarToken(1L, 2L, "Admin", "Administrador");
        Claims claims = jwtUtil.parsearToken(token);
        assertEquals(2L, ((Number) claims.get("idRol")).longValue());
    }

    @Test
    void parsearToken_claimNombresCorrecto() {
        String token = jwtUtil.generarToken(1L, 1L, "María García", "Usuario");
        Claims claims = jwtUtil.parsearToken(token);
        assertEquals("María García", claims.get("nombres"));
    }

    @Test
    void parsearToken_claimRolCorrecto() {
        String token = jwtUtil.generarToken(1L, 2L, "Admin", "Administrador");
        Claims claims = jwtUtil.parsearToken(token);
        assertEquals("Administrador", claims.get("rol"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // esValido
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void esValido_tokenFrescoRetornaTrue() {
        String token = jwtUtil.generarToken(1L, 1L, "Juan", "Usuario");
        assertTrue(jwtUtil.esValido(token));
    }

    @Test
    void esValido_tokenMalformadoRetornaFalse() {
        assertFalse(jwtUtil.esValido("esto.no.es.un.jwt"));
    }

    @Test
    void esValido_stringAleatorioRetornaFalse() {
        assertFalse(jwtUtil.esValido("basura123"));
    }

    @Test
    void esValido_cadenaVaciaRetornaFalse() {
        assertFalse(jwtUtil.esValido(""));
    }

    @Test
    void esValido_tokenFirmadoConOtroSecretRetornaFalse() {
        // Token generado con un secret diferente no debe ser aceptado
        JwtUtil otroJwt = new JwtUtil();
        ReflectionTestUtils.setField(otroJwt, "secret",       "OtroSecretTotalmenteDiferente123!");
        ReflectionTestUtils.setField(otroJwt, "expirationMs", EXPIRATION);

        String tokenAjeno = otroJwt.generarToken(1L, 1L, "Juan", "Usuario");
        assertFalse(jwtUtil.esValido(tokenAjeno));
    }

    @Test
    void esValido_tokenExpiradoRetornaFalse() {
        // Genera un token con expiración negativa (ya expirado desde el origen)
        JwtUtil jwtExpirado = new JwtUtil();
        ReflectionTestUtils.setField(jwtExpirado, "secret",       SECRET);
        ReflectionTestUtils.setField(jwtExpirado, "expirationMs", -1000L);

        String tokenExpirado = jwtExpirado.generarToken(1L, 1L, "Juan", "Usuario");
        assertFalse(jwtUtil.esValido(tokenExpirado));
    }
}
