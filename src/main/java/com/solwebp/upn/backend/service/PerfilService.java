package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.PerfilRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class PerfilService {

    private final PerfilRepository perfilRepository;
    private final PasswordEncoder  passwordEncoder;

    public PerfilService(PerfilRepository perfilRepository,
                         PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.passwordEncoder  = passwordEncoder;
    }

    // ── Obtener perfil ───────────────────────────────────────────────
    public Map<String, Object> obtenerPerfil(Long idUsuario) {
        Map<String, Object> res = perfilRepository.obtenerPerfil(idUsuario);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el perfil.");

        return Map.of(
            "nombres",       str(res.get("P_NOMBRES")),
            "apellidos",     str(res.get("P_APELLIDOS")),
            "tipoDocumento", str(res.get("P_TIPO_DOCUMENTO")),
            "nroDocumento",  str(res.get("P_NRO_DOCUMENTO")),
            "correo",        str(res.get("P_CORREO")),
            "telefono",      str(res.get("P_TELEFONO")),           // puede llegar null
            "tipoTarjeta",   str(res.get("P_TIPO_TARJETA"), "Sin tarjeta asignada") // LEFT JOIN puede no encontrar
        );
    }
    private String str(Object val) {
        return val != null ? val.toString() : "";
    }

    private String str(Object val, String fallback) {
        return val != null ? val.toString() : fallback;
    }
    // ── Editar perfil ────────────────────────────────────────────────
    public void editarPerfil(Long idUsuario, String nombres, String apellidos,
                              String tipoDocumento, String nroDocumento, String telefono) {

        Map<String, Object> res = perfilRepository.editarPerfil(
                idUsuario, nombres, apellidos, tipoDocumento, nroDocumento, telefono
        );
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El documento ya está registrado por otro usuario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al actualizar el perfil.");
    }

    // ── Cambiar contraseña ───────────────────────────────────────────
    public void cambiarContrasena(Long idUsuario, String contrasenaActual,
                                   String contrasenaNueva) {

        // 1. Obtener el hash actual desde la BD
        Map<String, Object> res = perfilRepository.cambiarContrasena(idUsuario, "");
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al cambiar la contraseña.");

        // 2. Validar contraseña actual con BCrypt
        String hashActual = (String) res.get("P_HASH_ACTUAL");
        if (!passwordEncoder.matches(contrasenaActual, hashActual))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La contraseña actual es incorrecta.");

        // 3. Guardar nuevo hash
        String nuevoHash = passwordEncoder.encode(contrasenaNueva);
        perfilRepository.cambiarContrasena(idUsuario, nuevoHash);
    }
}