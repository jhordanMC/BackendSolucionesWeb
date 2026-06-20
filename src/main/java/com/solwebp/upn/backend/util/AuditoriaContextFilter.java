package com.solwebp.upn.backend.util;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que se ejecuta DESPUÉS de JwtFilter en la cadena de Spring Security.
 *
 * Toma el id_usuario que ya viene en el token JWT (claim "sub") y lo
 * "empuja" a la sesión Oracle mediante PKG_CONTEXTO_APP.SET_USUARIO.
 *
 * Sin esto, los triggers de auditoría (TRG_AUD_NOTICIA, TRG_AUD_USUARIO, etc.)
 * que leen SYS_CONTEXT('APP_CTX','ID_USUARIO') siempre obtienen NULL,
 * porque nadie le indica a Oracle quién es el usuario autenticado.
 *
 * IMPORTANTE: como Spring usa un pool de conexiones (HikariCP por defecto),
 * el contexto se setea en la conexión que el pool entregue a este hilo en
 * SET_USUARIO, y se limpia con CLEAR_USUARIO al finalizar el request usando
 * la MISMA conexión lógica (gracias a que JdbcTemplate, dentro de una misma
 * transacción/hilo, normalmente reutiliza la conexión obtenida del pool).
 * Por eso es clave que este filtro limpie el contexto en un bloque finally,
 * para no "ensuciar" la conexión cuando vuelva al pool.
 */
@Component
public class AuditoriaContextFilter extends OncePerRequestFilter {

    private final JdbcTemplate jdbcTemplate;
    private final JwtUtil jwtUtil;

    public AuditoriaContextFilter(JdbcTemplate jdbcTemplate, JwtUtil jwtUtil) {
        this.jdbcTemplate = jdbcTemplate;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        boolean contextoSeteado = false;

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            if (jwtUtil.esValido(token)) {
                try {
                    Claims claims = jwtUtil.parsearToken(token);
                    Long idUsuario = Long.parseLong(claims.getSubject());

                    jdbcTemplate.update(
                        "BEGIN PKG_CONTEXTO_APP.SET_USUARIO(?); END;",
                        idUsuario
                    );
                    contextoSeteado = true;
                } catch (Exception e) {
                    // Si el token es válido pero algo falla seteando el contexto,
                    // no se debe romper el request: simplemente la auditoría
                    // quedará con id_usuario NULL para esa operación puntual.
                    logger.warn("No se pudo setear el contexto de auditoría en Oracle", e);
                }
            }
        }

        try {
            chain.doFilter(request, response);
        } finally {
            if (contextoSeteado) {
                try {
                    jdbcTemplate.update("BEGIN PKG_CONTEXTO_APP.CLEAR_USUARIO; END;");
                } catch (Exception e) {
                    logger.warn("No se pudo limpiar el contexto de auditoría en Oracle", e);
                }
            }
        }
    }
}