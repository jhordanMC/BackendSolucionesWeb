package com.solwebp.upn.backend;

import com.solwebp.upn.backend.util.RateLimitFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TestRateLimitFilter {

    private RateLimitFilter filter;

    @BeforeEach
    void setUp() {
        // Nueva instancia por test → buckets vacíos, sin estado compartido
        filter = new RateLimitFilter();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private MockHttpServletRequest buildRequest(String uri, String ip) {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", uri);
        req.setRemoteAddr(ip);
        return req;
    }

    private void consumir(String uri, String ip, int veces) throws Exception {
        for (int i = 0; i < veces; i++) {
            filter.doFilter(buildRequest(uri, ip), new MockHttpServletResponse(), mock(FilterChain.class));
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // /auth/login — límite: 5 por minuto
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void login_primeros5IntentosPermitidos() throws Exception {
        String ip = "10.0.0.1";

        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse res = new MockHttpServletResponse();
            FilterChain chain          = mock(FilterChain.class);

            filter.doFilter(buildRequest("/api/v1/auth/login", ip), res, chain);

            assertNotEquals(429, res.getStatus(), "Request " + (i + 1) + " no debería ser bloqueada");
            verify(chain, times(1)).doFilter(any(), any());
        }
    }

    @Test
    void login_sextoIntentoBloqueadoCon429() throws Exception {
        String ip = "10.0.0.2";

        consumir("/api/v1/auth/login", ip, 5);

        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain          = mock(FilterChain.class);

        filter.doFilter(buildRequest("/api/v1/auth/login", ip), res, chain);

        assertEquals(429, res.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void login_respuesta429TieneMensajeJson() throws Exception {
        String ip = "10.0.0.3";
        consumir("/api/v1/auth/login", ip, 5);

        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(buildRequest("/api/v1/auth/login", ip), res, mock(FilterChain.class));

        assertEquals("application/json;charset=UTF-8", res.getContentType());
        assertTrue(res.getContentAsString().contains("mensaje"));
    }

    // ════════════════════════════════════════════════════════════════════════
    // /auth/reenviar — límite: 3 por 5 minutos
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void reenviar_primeros3IntentosPermitidos() throws Exception {
        String ip = "10.0.1.1";

        for (int i = 0; i < 3; i++) {
            MockHttpServletResponse res = new MockHttpServletResponse();
            FilterChain chain          = mock(FilterChain.class);

            filter.doFilter(buildRequest("/api/v1/auth/reenviar", ip), res, chain);

            assertNotEquals(429, res.getStatus(), "Request " + (i + 1) + " no debería ser bloqueada");
            verify(chain, times(1)).doFilter(any(), any());
        }
    }

    @Test
    void reenviar_cuartoIntentoBloqueado() throws Exception {
        String ip = "10.0.1.2";
        consumir("/api/v1/auth/reenviar", ip, 3);

        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain          = mock(FilterChain.class);

        filter.doFilter(buildRequest("/api/v1/auth/reenviar", ip), res, chain);

        assertEquals(429, res.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    // ════════════════════════════════════════════════════════════════════════
    // /auth/registro — límite: 5 por hora
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void registro_primeros5IntentosPermitidos() throws Exception {
        String ip = "10.0.2.1";

        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse res = new MockHttpServletResponse();
            FilterChain chain          = mock(FilterChain.class);

            filter.doFilter(buildRequest("/api/v1/auth/registro", ip), res, chain);

            assertNotEquals(429, res.getStatus(), "Request " + (i + 1) + " no debería ser bloqueada");
            verify(chain, times(1)).doFilter(any(), any());
        }
    }

    @Test
    void registro_sextaIntentoBloqueado() throws Exception {
        String ip = "10.0.2.2";
        consumir("/api/v1/auth/registro", ip, 5);

        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain          = mock(FilterChain.class);

        filter.doFilter(buildRequest("/api/v1/auth/registro", ip), res, chain);

        assertEquals(429, res.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    // ════════════════════════════════════════════════════════════════════════
    // Endpoints no limitados — siempre pasan
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void endpointNoListado_siemprePermitido() throws Exception {
        String ip = "10.0.3.1";

        for (int i = 0; i < 20; i++) {
            MockHttpServletResponse res = new MockHttpServletResponse();
            FilterChain chain          = mock(FilterChain.class);

            filter.doFilter(buildRequest("/api/v1/usuario/perfil", ip), res, chain);

            assertNotEquals(429, res.getStatus());
            verify(chain, times(1)).doFilter(any(), any());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Aislamiento por IP — buckets independientes
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void diferentesIps_noInterfiereEntreEllas() throws Exception {
        String ipA = "10.0.4.1";
        String ipB = "10.0.4.2";

        // IP A agota su límite
        consumir("/api/v1/auth/login", ipA, 5);

        // IP B no debería estar bloqueada
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain          = mock(FilterChain.class);

        filter.doFilter(buildRequest("/api/v1/auth/login", ipB), res, chain);

        assertNotEquals(429, res.getStatus());
        verify(chain, times(1)).doFilter(any(), any());
    }

    @Test
    void mismaIp_limitesIndependientesPorEndpoint() throws Exception {
        String ip = "10.0.5.1";

        // Agota el límite de /login
        consumir("/api/v1/auth/login", ip, 5);

        // /reenviar de esa misma IP no debería estar bloqueado
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain          = mock(FilterChain.class);

        filter.doFilter(buildRequest("/api/v1/auth/reenviar", ip), res, chain);

        assertNotEquals(429, res.getStatus());
        verify(chain, times(1)).doFilter(any(), any());
    }

    // ════════════════════════════════════════════════════════════════════════
    // X-Forwarded-For — respeta IP real detrás de proxy
    // ════════════════════════════════════════════════════════════════════════

    @Test
    void xForwardedFor_usaIpRealDelHeader() throws Exception {
        String ipReal  = "203.0.113.5";
        String ipProxy = "10.0.0.99";

        // Agota el límite usando el header X-Forwarded-For
        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest req = buildRequest("/api/v1/auth/login", ipProxy);
            req.addHeader("X-Forwarded-For", ipReal);
            filter.doFilter(req, new MockHttpServletResponse(), mock(FilterChain.class));
        }

        // El 6to con la misma IP real debe ser bloqueado aunque cambie el remoteAddr
        MockHttpServletRequest req = buildRequest("/api/v1/auth/login", ipProxy);
        req.addHeader("X-Forwarded-For", ipReal);
        MockHttpServletResponse res = new MockHttpServletResponse();
        FilterChain chain          = mock(FilterChain.class);

        filter.doFilter(req, res, chain);

        assertEquals(429, res.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void xForwardedFor_multivalor_usaPrimeraIp() throws Exception {
        // X-Forwarded-For puede tener varios proxies: "cliente, proxy1, proxy2"
        String ip = "203.0.113.10";
        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest req = buildRequest("/api/v1/auth/login", "10.0.0.1");
            req.addHeader("X-Forwarded-For", ip + ", 10.1.1.1, 10.2.2.2");
            filter.doFilter(req, new MockHttpServletResponse(), mock(FilterChain.class));
        }

        MockHttpServletRequest req = buildRequest("/api/v1/auth/login", "10.0.0.1");
        req.addHeader("X-Forwarded-For", ip + ", 10.1.1.1, 10.2.2.2");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, mock(FilterChain.class));

        assertEquals(429, res.getStatus());
    }
}
