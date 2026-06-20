package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.NoticiaRepository;
import com.solwebp.upn.backend.repository.UsuarioAdminRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class UsuarioAdminService {

    // Convención de estado en Usuario.estado (ver SQL):
    // 1 = Activo, 0 = Baja, 2 = Suspendido
    private static final DateTimeFormatter FECHA_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("es", "ES"));

    private final UsuarioAdminRepository usuarioAdminRepository;

    public UsuarioAdminService(UsuarioAdminRepository usuarioAdminRepository) {
        this.usuarioAdminRepository = usuarioAdminRepository;
    }

    // ── Listar ───────────────────────────────────────────────────────
    public Map<String, Object> listarUsuariosAdmin(String busqueda, int pagina, int tamPagina) {
        Map<String, Object> res = usuarioAdminRepository.listarUsuariosAdmin(busqueda, pagina, tamPagina);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar usuarios.");

        List<Map<String, Object>> filas = NoticiaRepository.extraerFilas(res, "P_CURSOR");

        return Map.of(
                "total",    toInt(res.get("P_TOTAL_REGISTROS")),
                "pagina",   pagina,
                "usuarios", filas.stream().map(this::mapFilaListado).toList()
        );
    }

    private Map<String, Object> mapFilaListado(Map<String, Object> fila) {
        int estado = toInt(fila.get("ESTADO"));
        return Map.ofEntries(
                Map.entry("id",            toLong(fila.get("ID_USUARIO"))),
                Map.entry("nombres",       str(fila.get("NOMBRES"))),
                Map.entry("apellidos",     str(fila.get("APELLIDOS"))),
                Map.entry("nombreCompleto", (str(fila.get("NOMBRES")) + " " + str(fila.get("APELLIDOS"))).trim()),
                Map.entry("correo",        str(fila.get("CORREO_ELECTRONICO"))),
                Map.entry("telefono",      str(fila.get("TELEFONO"))),
                Map.entry("tipoDocumento", str(fila.get("TIPO_DOCUMENTO"))),
                Map.entry("nroDocumento",  str(fila.get("NRO_DOCUMENTO"))),
                Map.entry("fechaRegistro", formatFecha(fila.get("FECHA_REGISTRO"))),
                Map.entry("estado",        estado),
                Map.entry("estadoLabel",   estadoLabel(estado)),
                Map.entry("idRol",         toLong(fila.get("ID_ROL"))),
                Map.entry("nombreRol",     str(fila.get("NOMBRE_ROL"))),
                Map.entry("saldo",         toDouble(fila.get("SALDO")))
        );
    }

    // ── Obtener detalle ──────────────────────────────────────────────
    public Map<String, Object> obtenerUsuarioAdmin(Long idUsuario) {
        Map<String, Object> res = usuarioAdminRepository.obtenerUsuarioAdmin(idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el usuario.");

        int estado = toInt(res.get("P_ESTADO"));
        return Map.ofEntries(
                Map.entry("nombres",       str(res.get("P_NOMBRES"))),
                Map.entry("apellidos",     str(res.get("P_APELLIDOS"))),
                Map.entry("correo",        str(res.get("P_CORREO"))),
                Map.entry("telefono",      str(res.get("P_TELEFONO"))),
                Map.entry("tipoDocumento", str(res.get("P_TIPO_DOCUMENTO"))),
                Map.entry("nroDocumento",  str(res.get("P_NRO_DOCUMENTO"))),
                Map.entry("fechaRegistro", formatFecha(res.get("P_FECHA_REGISTRO"))),
                Map.entry("estado",        estado),
                Map.entry("estadoLabel",   estadoLabel(estado)),
                Map.entry("idRol",         toLong(res.get("P_ID_ROL"))),
                Map.entry("nombreRol",     str(res.get("P_NOMBRE_ROL"))),
                Map.entry("saldo",         toDouble(res.get("P_SALDO")))
        );
    }

    // ── Editar ───────────────────────────────────────────────────────
    public void editarUsuarioAdmin(Long idUsuario, String nombres, String apellidos, String correo,
                                    String telefono, String tipoDocumento, String nroDocumento,
                                    Long idRol, int estado) {
        Map<String, Object> res = usuarioAdminRepository.editarUsuarioAdmin(
                idUsuario, nombres, apellidos, correo, telefono, tipoDocumento, nroDocumento, idRol, estado
        );
        int resultado = toInt(res.get("P_RESULTADO"));

        switch (resultado) {
            case 0 -> { /* OK */ }
            case 1 -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
            case 2 -> throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese correo.");
            case 3 -> throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese número de documento.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al actualizar el usuario.");
        }
    }

    // ── Cambiar estado ───────────────────────────────────────────────
    public void cambiarEstadoUsuarioAdmin(Long idUsuario, int nuevoEstado) {
        Map<String, Object> res = usuarioAdminRepository.cambiarEstadoUsuarioAdmin(idUsuario, nuevoEstado);
        int resultado = toInt(res.get("P_RESULTADO"));

        switch (resultado) {
            case 0 -> { /* OK */ }
            case 1 -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
            case 4 -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado inválido.");
            default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al cambiar el estado.");
        }
    }

    // ── Eliminar (baja lógica) ───────────────────────────────────────
    public void eliminarUsuarioAdmin(Long idUsuario) {
        Map<String, Object> res = usuarioAdminRepository.eliminarUsuarioAdmin(idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar el usuario.");
    }

    // ── Listar roles (para el <select> del modal editar) ─────────────
    public List<Map<String, Object>> listarRoles() {
        Map<String, Object> res = usuarioAdminRepository.listarRoles();
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar roles.");

        List<Map<String, Object>> filas = NoticiaRepository.extraerFilas(res, "P_CURSOR");
        return filas.stream()
                .map(f -> Map.<String, Object>of(
                        "id",     toLong(f.get("ID_ROL")),
                        "nombre", str(f.get("NOMBRE_ROL"))
                ))
                .toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────
    private String estadoLabel(int estado) {
        return switch (estado) {
            case 1 -> "Activo";
            case 0 -> "Baja";
            case 2 -> "Suspendido";
            default -> "Desconocido";
        };
    }

    private String formatFecha(Object val) {
        if (val == null) return "";
        try {
            if (val instanceof Date d) {
                return d.toLocalDate().format(FECHA_FMT);
            }
            if (val instanceof java.sql.Timestamp t) {
                return t.toLocalDateTime().toLocalDate().format(FECHA_FMT);
            }
        } catch (Exception ignored) { }
        return val.toString();
    }

    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return 0;
    }

    private long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        return 0L;
    }

    private double toDouble(Object val) {
        if (val instanceof Number n) return n.doubleValue();
        return 0d;
    }

    private String str(Object val) {
        return val == null ? "" : val.toString();
    }
}