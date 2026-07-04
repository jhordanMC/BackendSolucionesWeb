package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.AuthRepository;
import com.solwebp.upn.backend.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthRepository  authRepo;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender  mailSender;
    private final JwtUtil         jwtUtil;
    private String frontendUrl = "https://lemon-dune-01393290f.7.azurestaticapps.net/#/";

    public AuthService(AuthRepository authRepo, PasswordEncoder passwordEncoder,
                       JavaMailSender mailSender, JwtUtil jwtUtil) {
        this.authRepo        = authRepo;
        this.passwordEncoder = passwordEncoder;
        this.mailSender      = mailSender;
        this.jwtUtil         = jwtUtil;
    }

    // ============================================
    // REGISTRO
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void registrar(String nombres, String apellidos, String tipoDoc,
                          String nroDoc, String correo, String contrasena, String telefono) {

        Map<String, Object> res = authRepo.registrar(
                nombres, apellidos, tipoDoc, nroDoc,
                correo, passwordEncoder.encode(contrasena), telefono
        );

        switch (toInt(res.get("P_RESULTADO"))) {
            case 0  -> {}
            case 1  -> throw new ResponseStatusException(HttpStatus.CONFLICT,   "El correo ya está registrado.");
            case 2  -> throw new ResponseStatusException(HttpStatus.CONFLICT,   "El documento ya está registrado.");
            case 3  -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Rol no encontrado.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
        }
    }

    // ============================================
    // PASO 1 — Login: valida credenciales y envía código 2FA
    // Un solo viaje a Oracle (SP_LOGIN_Y_GENERAR_CODIGO)
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void iniciarLogin(String correo, String contrasena) {

        Map<String, Object> res = authRepo.loginYGenerarCodigo(correo);
        log.debug("LOGIN_Y_GENERAR MAPA: {}", res);

        switch (toInt(res.get("P_RESULTADO"))) {
            case 1  -> throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas.");
            case 3  -> throw new ResponseStatusException(HttpStatus.FORBIDDEN,    "Cuenta desactivada.");
            case 99 -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
            case 0  -> {
                String hashGuardado = (String) res.get("P_HASH");
                if (!passwordEncoder.matches(contrasena, hashGuardado)) {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas.");
                }
                log.debug("HASH OK, enviando código 2FA...");
                // El código ya fue generado en Oracle — solo enviamos el correo en background
                enviarCodigoAsync(correo, (String) res.get("P_CODIGO"));
            }
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
        }
    }

    // ============================================
    // PASO 2 — Verificar código 2FA
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String verificarCodigo(String correo, String codigo) {

        Map<String, Object> res = authRepo.verificar2FA(correo, codigo);

        return switch (toInt(res.get("P_RESULTADO"))) {
            case 0  -> jwtUtil.generarToken(
                            toLong(res.get("P_ID_USUARIO")),
                            toLong(res.get("P_ID_ROL")),
                            (String) res.get("P_NOMBRES"),
                            (String) res.get("P_NOMBRE_ROL")
                       );
            case 1  -> throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código incorrecto.");
            case 2  -> throw new ResponseStatusException(HttpStatus.GONE,         "Código expirado.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
        };
    }

    // ============================================
    // REENVIAR CÓDIGO 2FA (endpoint público)
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void reenviarCodigo(String correo) {
        Map<String, Object> res = authRepo.reenviarCodigo(correo);
        switch (toInt(res.get("P_RESULTADO"))) {
            case 0  -> enviarCodigoAsync(correo, (String) res.get("P_MENSAJE"));
            case 1  -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Correo no registrado.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al generar código 2FA.");
        }
    }

    // ============================================
    // RECUPERACIÓN — Paso 1: enviar link
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void solicitarRecuperacion(String correo) {

        Map<String, Object> res = authRepo.recuperarContrasena(correo);

        switch (toInt(res.get("P_RESULTADO"))) {
            case 0  -> enviarLinkRecuperacionAsync(correo, (String) res.get("P_TOKEN"));
            case 1  -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
        }
    }

    // ============================================
    // RECUPERACIÓN — Paso 2: validar token
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void validarTokenRecuperacion(String token) {

        Map<String, Object> res = authRepo.validarTokenRecuperacion(token);

        switch (toInt(res.get("P_RESULTADO"))) {
            case 0  -> {}
            case 1  -> throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido.");
            case 2  -> throw new ResponseStatusException(HttpStatus.GONE,         "El enlace ha expirado.");
            case 3  -> throw new ResponseStatusException(HttpStatus.CONFLICT,     "El enlace ya fue utilizado.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
        }
    }

    // ============================================
    // RECUPERACIÓN — Paso 3: resetear contraseña
    // ============================================

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void resetearContrasena(String token, String nuevaContrasena) {

        Map<String, Object> res = authRepo.resetPassword(token, passwordEncoder.encode(nuevaContrasena));

        switch (toInt(res.get("P_RESULTADO"))) {
            case 0  -> {}
            case 1  -> throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido.");
            case 2  -> throw new ResponseStatusException(HttpStatus.GONE,         "El enlace ha expirado.");
            case 3  -> throw new ResponseStatusException(HttpStatus.CONFLICT,     "El enlace ya fue utilizado.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno.");
        }
    }

    // ============================================
    // ENVÍO ASYNC — Código 2FA
    // @Async hace que Spring lo ejecute en un thread separado,
    // el endpoint responde de inmediato sin esperar el SMTP.
    // ============================================

    @Async
    public void enviarCodigoAsync(String destinatario, String codigo) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("noreply@corredorazul.pe", "Corredor Azul");
            helper.setTo(destinatario);
            helper.setSubject("Tu código de verificación — Corredor Azul");
            helper.setText(buildEmailHtml(
                    codigo,
                    "Código de verificación",
                    "Hemos recibido una solicitud de acceso a tu cuenta. " +
                    "Ingresa el siguiente código para continuar."
            ), true);
            mailSender.send(message);
            log.debug("Código 2FA enviado a {}", destinatario);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            // Log del error pero no lanza excepción (el request ya respondió)
            log.error("Error al enviar código 2FA a {}: {}", destinatario, e.getMessage());
        }
    }

    // ============================================
    // ENVÍO ASYNC — Link de recuperación
    // ============================================

    @Async
    public void enviarLinkRecuperacionAsync(String destinatario, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("noreply@corredorazul.pe", "Corredor Azul");
            helper.setTo(destinatario);
            helper.setSubject("Recupera tu contraseña — Corredor Azul");
            helper.setText(buildEmailRecuperacionHtml(link), true);
            mailSender.send(message);
            log.debug("Link de recuperación enviado a {}", destinatario);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("Error al enviar link de recuperación a {}: {}", destinatario, e.getMessage());
        }
    }

    // ============================================
    // HTML — Correo código 2FA
    // ============================================

    private String buildEmailHtml(String codigo, String titulo, String descripcion) {
        return """
            <!DOCTYPE html>
            <html lang="es">
            <head>
            <meta charset="UTF-8"/>
            <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
            </head>
            <body style="margin:0;padding:0;background:#f4f6fb;
                        font-family:'Segoe UI',Arial,sans-serif;">
            <table width="100%%" cellpadding="0" cellspacing="0"
                    style="background:#f4f6fb;padding:40px 0;">
                <tr><td align="center">
                    <table width="540" cellpadding="0" cellspacing="0"
                        style="background:#ffffff;border-radius:16px;overflow:hidden;
                                box-shadow:0 2px 16px rgba(0,0,0,0.08);">
                    <tr>
                        <td style="background:#ffffff;padding:30px 40px 24px;
                                text-align:center;border-bottom:1px solid #eef2f7;">
                        <img src="https://corredorazul.pe/wp-content/uploads/2022/04/cropped-logo_corredor_azul_22.png"
                            alt="Corredor Azul"
                            style="max-width:220px;width:100%%;height:auto;display:block;margin:0 auto 12px;"/>
                        <p style="margin:0;font-size:13px;color:#6b7280;letter-spacing:0.4px;">
                            Sistema de Transporte Público
                        </p>
                        </td>
                    </tr>
                    <tr>
                        <td style="padding:40px 40px 32px;">
                        <h1 style="margin:0 0 8px;font-size:22px;font-weight:700;color:#1a2b4a;">%s</h1>
                        <p style="margin:0 0 28px;font-size:14px;color:#5a6a80;line-height:1.7;">%s</p>
                        <div style="text-align:center;margin:0 0 28px;">
                            <div style="display:inline-block;background:#f0f5ff;
                                        border:2px dashed #2366CE;border-radius:14px;padding:18px 40px;">
                            <span style="font-size:40px;font-weight:700;letter-spacing:12px;
                                        color:#2366CE;font-family:monospace;">%s</span>
                            </div>
                        </div>
                        <p style="margin:0;font-size:12px;color:#8a9ab0;line-height:1.6;">
                            Este código expirará en 5 minutos.<br>
                            Si no solicitaste este acceso, puedes ignorar este correo.
                        </p>
                        </td>
                    </tr>
                    <tr>
                        <td style="background:#f8faff;border-top:1px solid #e8edf6;
                                padding:20px 40px;text-align:center;">
                        <p style="margin:0;font-size:12px;color:#a0aec0;">
                            © 2026 Corredor Azul · Todos los derechos reservados
                        </p>
                        </td>
                    </tr>
                    </table>
                </td></tr>
            </table>
            </body>
            </html>
            """.formatted(titulo, descripcion, codigo);
    }

    // ============================================
    // HTML — Correo recuperación de contraseña
    // ============================================

    private String buildEmailRecuperacionHtml(String link) {
        return """
            <!DOCTYPE html>
            <html lang="es">
            <head>
            <meta charset="UTF-8"/>
            <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
            </head>
            <body style="margin:0;padding:0;background:#f4f6fb;
                        font-family:'Segoe UI',Arial,sans-serif;">
            <table width="100%%" cellpadding="0" cellspacing="0"
                    style="background:#f4f6fb;padding:40px 0;">
                <tr><td align="center">
                    <table width="540" cellpadding="0" cellspacing="0"
                        style="background:#ffffff;border-radius:16px;overflow:hidden;
                                box-shadow:0 2px 16px rgba(0,0,0,0.08);">
                    <tr>
                        <td style="background:#ffffff;padding:30px 40px 24px;
                                text-align:center;border-bottom:1px solid #eef2f7;">
                        <img src="https://corredorazul.pe/wp-content/uploads/2022/04/cropped-logo_corredor_azul_22.png"
                            alt="Corredor Azul"
                            style="max-width:220px;width:100%%;height:auto;display:block;margin:0 auto 12px;"/>
                        <p style="margin:0;font-size:13px;color:#6b7280;letter-spacing:0.4px;">
                            Sistema de Transporte Público
                        </p>
                        </td>
                    </tr>
                    <tr>
                        <td style="padding:40px 40px 32px;">
                        <h1 style="margin:0 0 8px;font-size:22px;font-weight:700;color:#1a2b4a;">
                            Recupera tu contraseña
                        </h1>
                        <p style="margin:0 0 28px;font-size:14px;color:#5a6a80;line-height:1.7;">
                            Recibimos una solicitud para restablecer la contraseña de tu cuenta.<br>
                            Haz clic en el botón de abajo. El enlace expira en 15 minutos.
                        </p>
                        <div style="text-align:center;margin:0 0 28px;">
                            <a href="%s"
                            style="display:inline-block;background:#2366CE;color:#ffffff;
                                    font-size:15px;font-weight:600;padding:14px 36px;
                                    border-radius:10px;text-decoration:none;letter-spacing:0.3px;">
                            Restablecer contraseña
                            </a>
                        </div>
                        <p style="margin:0;font-size:12px;color:#8a9ab0;line-height:1.6;">
                            Si no solicitaste este cambio, puedes ignorar este correo.<br>
                            Tu contraseña actual seguirá siendo la misma.
                        </p>
                        </td>
                    </tr>
                    <tr>
                        <td style="background:#f8faff;border-top:1px solid #e8edf6;
                                padding:20px 40px;text-align:center;">
                        <p style="margin:0;font-size:12px;color:#a0aec0;">
                            © 2026 Corredor Azul · Todos los derechos reservados
                        </p>
                        </td>
                    </tr>
                    </table>
                </td></tr>
            </table>
            </body>
            </html>
            """.formatted(link);
    }

    // ============================================
    // HELPERS
    // ============================================

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return 99;
    }

    private long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al leer datos del usuario.");
    }
}