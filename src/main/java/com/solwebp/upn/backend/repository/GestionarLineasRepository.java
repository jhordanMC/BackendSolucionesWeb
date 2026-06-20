package com.solwebp.upn.backend.repository;

import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

@Repository
public class GestionarLineasRepository {

    private final JdbcTemplate jdbc;

    public GestionarLineasRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    /* ════════════════════════ LÍNEAS ════════════════════════ */

    // ── 1. SP_ADMIN_LISTAR_LINEAS ──────────────────────────────
    public Map<String, Object> listarLineas() {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_LISTAR_LINEAS")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of());
    }

    // ── 2. SP_ADMIN_CREAR_LINEA ────────────────────────────────
    public Map<String, Object> crearLinea(String nombre, Long idEmpresa) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_CREAR_LINEA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_NOMBRE",     Types.VARCHAR),
                        new SqlParameter   ("P_ID_EMPRESA", Types.NUMERIC),
                        new SqlOutParameter("P_ID_LINEA",   Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_NOMBRE",     nombre,
                        "P_ID_EMPRESA", idEmpresa
                ));
    }

    // ── 3. SP_ADMIN_ACTUALIZAR_LINEA ───────────────────────────
    public Map<String, Object> actualizarLinea(Long idLinea, String nombre, Long idEmpresa) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_ACTUALIZAR_LINEA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_LINEA",   Types.NUMERIC),
                        new SqlParameter   ("P_NOMBRE",     Types.VARCHAR),
                        new SqlParameter   ("P_ID_EMPRESA", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_LINEA",   idLinea,
                        "P_NOMBRE",     nombre,
                        "P_ID_EMPRESA", idEmpresa
                ));
    }

    // ── 4. SP_ADMIN_ELIMINAR_LINEA ─────────────────────────────
    public Map<String, Object> eliminarLinea(Long idLinea) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_ELIMINAR_LINEA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_LINEA",  Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR)
                )
                .execute(Map.of("P_ID_LINEA", idLinea));
    }

    /* ════════════════════════ RUTAS ════════════════════════ */

    // ── 5. SP_ADMIN_LISTAR_RUTAS_LINEA ─────────────────────────
    public Map<String, Object> listarRutasLinea(Long idLinea) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_LISTAR_RUTAS_LINEA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_LINEA",  Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of("P_ID_LINEA", idLinea));
    }

    // ── 6. SP_ADMIN_CREAR_RUTA ─────────────────────────────────
    public Map<String, Object> crearRuta(Long idLinea, String idaVuelta) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_CREAR_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_LINEA",   Types.NUMERIC),
                        new SqlParameter   ("P_IDA_VUELTA", Types.VARCHAR),
                        new SqlOutParameter("P_ID_RUTA",    Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_LINEA",   idLinea,
                        "P_IDA_VUELTA", idaVuelta
                ));
    }

    // ── 7. SP_ADMIN_ELIMINAR_RUTA ──────────────────────────────
    public Map<String, Object> eliminarRuta(Long idRuta) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_ELIMINAR_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",   Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR)
                )
                .execute(Map.of("P_ID_RUTA", idRuta));
    }

    /* ════════════════════════ PARADEROS ════════════════════════ */

    // ── 8. SP_ADMIN_LISTAR_PARADEROS_RUTA ──────────────────────
    public Map<String, Object> listarParaderosRuta(Long idRuta) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_LISTAR_PARADEROS_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",   Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of("P_ID_RUTA", idRuta));
    }

    // ── 9. SP_ADMIN_AGREGAR_PARADERO_RUTA ──────────────────────
    // HashMap (no Map.of) porque direccion puede llegar null.
    public Map<String, Object> agregarParaderoRuta(Long idRuta, String nombre, String direccion,
                                                     Double latitud, Double longitud, Double km) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_RUTA",   idRuta);
        params.put("P_NOMBRE",    nombre);
        params.put("P_DIRECCION", direccion == null ? "" : direccion);
        params.put("P_LATITUD",   latitud);
        params.put("P_LONGITUD",  longitud);
        params.put("P_KM",        km == null ? 0 : km);

        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_AGREGAR_PARADERO_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",     Types.NUMERIC),
                        new SqlParameter   ("P_NOMBRE",      Types.VARCHAR),
                        new SqlParameter   ("P_DIRECCION",   Types.VARCHAR),
                        new SqlParameter   ("P_LATITUD",     Types.NUMERIC),
                        new SqlParameter   ("P_LONGITUD",    Types.NUMERIC),
                        new SqlParameter   ("P_KM",          Types.NUMERIC),
                        new SqlOutParameter("P_ID_PARADERO", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",   Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",     Types.VARCHAR)
                )
                .execute(params);
    }

    // ── 10. SP_ADMIN_EDITAR_PARADERO_RUTA ──────────────────────
    // Requiere el fix que agrega P_LATITUD / P_LONGITUD (ver fix_editar_paradero_sp.sql).
    public Map<String, Object> editarParaderoRuta(Long idRuta, Long idParadero, String nombre, String direccion,
                                                    Double latitud, Double longitud, Double km) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_RUTA",     idRuta);
        params.put("P_ID_PARADERO", idParadero);
        params.put("P_NOMBRE",      nombre);
        params.put("P_DIRECCION",   direccion == null ? "" : direccion);
        params.put("P_LATITUD",     latitud);
        params.put("P_LONGITUD",    longitud);
        params.put("P_KM",          km == null ? 0 : km);

        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_EDITAR_PARADERO_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",     Types.NUMERIC),
                        new SqlParameter   ("P_ID_PARADERO", Types.NUMERIC),
                        new SqlParameter   ("P_NOMBRE",      Types.VARCHAR),
                        new SqlParameter   ("P_DIRECCION",   Types.VARCHAR),
                        new SqlParameter   ("P_LATITUD",     Types.NUMERIC),
                        new SqlParameter   ("P_LONGITUD",    Types.NUMERIC),
                        new SqlParameter   ("P_KM",          Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",   Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",     Types.VARCHAR)
                )
                .execute(params);
    }

    // ── 11. SP_ADMIN_ELIMINAR_PARADERO_RUTA ────────────────────
    public Map<String, Object> eliminarParaderoRuta(Long idRuta, Long idParadero) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_ELIMINAR_PARADERO_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",     Types.NUMERIC),
                        new SqlParameter   ("P_ID_PARADERO", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",   Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",     Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_RUTA",     idRuta,
                        "P_ID_PARADERO", idParadero
                ));
    }

    // ── 12. SP_ADMIN_REORDENAR_PARADEROS_RUTA ──────────────────
    // p_orden_paraderos: CSV de id_paradero en el nuevo orden, ej "15,9,22,3"
    public Map<String, Object> reordenarParaderosRuta(Long idRuta, String ordenParaderosCsv) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_REORDENAR_PARADEROS_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",         Types.NUMERIC),
                        new SqlParameter   ("P_ORDEN_PARADEROS", Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",       Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",         Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_RUTA",         idRuta,
                        "P_ORDEN_PARADEROS", ordenParaderosCsv
                ));
    }

    /* ════════════════════════ HORARIOS ════════════════════════ */

    // ── 13. SP_ADMIN_LISTAR_HORARIOS_RUTA ──────────────────────
    public Map<String, Object> listarHorariosRuta(Long idRuta) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_LISTAR_HORARIOS_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",   Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of("P_ID_RUTA", idRuta));
    }

    // ── 14. SP_ADMIN_ASIGNAR_HORARIO ───────────────────────────
    public Map<String, Object> asignarHorario(Long idRuta, boolean lunes, boolean martes, boolean miercoles,
                                               boolean jueves, boolean viernes, boolean sabado, boolean domingo,
                                               String horaInicio, String horaFin) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_ASIGNAR_HORARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_RUTA",     Types.NUMERIC),
                        new SqlParameter   ("P_LUNES",       Types.NUMERIC),
                        new SqlParameter   ("P_MARTES",      Types.NUMERIC),
                        new SqlParameter   ("P_MIERCOLES",   Types.NUMERIC),
                        new SqlParameter   ("P_JUEVES",      Types.NUMERIC),
                        new SqlParameter   ("P_VIERNES",     Types.NUMERIC),
                        new SqlParameter   ("P_SABADO",      Types.NUMERIC),
                        new SqlParameter   ("P_DOMINGO",     Types.NUMERIC),
                        new SqlParameter   ("P_HORA_INICIO", Types.VARCHAR),
                        new SqlParameter   ("P_HORA_FIN",    Types.VARCHAR),
                        new SqlOutParameter("P_ID_HORARIO",  Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",   Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",     Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_RUTA",     idRuta,
                        "P_LUNES",       bit(lunes),
                        "P_MARTES",      bit(martes),
                        "P_MIERCOLES",   bit(miercoles),
                        "P_JUEVES",      bit(jueves),
                        "P_VIERNES",     bit(viernes),
                        "P_SABADO",      bit(sabado),
                        "P_DOMINGO",     bit(domingo),
                        "P_HORA_INICIO", horaInicio,
                        "P_HORA_FIN",    horaFin
                ));
    }

    // ── 15. SP_ADMIN_EDITAR_HORARIO ────────────────────────────
    public Map<String, Object> editarHorario(Long idHorario, boolean lunes, boolean martes, boolean miercoles,
                                              boolean jueves, boolean viernes, boolean sabado, boolean domingo,
                                              String horaInicio, String horaFin) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_EDITAR_HORARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_HORARIO",   Types.NUMERIC),
                        new SqlParameter   ("P_LUNES",        Types.NUMERIC),
                        new SqlParameter   ("P_MARTES",       Types.NUMERIC),
                        new SqlParameter   ("P_MIERCOLES",    Types.NUMERIC),
                        new SqlParameter   ("P_JUEVES",       Types.NUMERIC),
                        new SqlParameter   ("P_VIERNES",      Types.NUMERIC),
                        new SqlParameter   ("P_SABADO",       Types.NUMERIC),
                        new SqlParameter   ("P_DOMINGO",      Types.NUMERIC),
                        new SqlParameter   ("P_HORA_INICIO",  Types.VARCHAR),
                        new SqlParameter   ("P_HORA_FIN",     Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",    Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",      Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_HORARIO",  idHorario,
                        "P_LUNES",       bit(lunes),
                        "P_MARTES",      bit(martes),
                        "P_MIERCOLES",   bit(miercoles),
                        "P_JUEVES",      bit(jueves),
                        "P_VIERNES",     bit(viernes),
                        "P_SABADO",      bit(sabado),
                        "P_DOMINGO",     bit(domingo),
                        "P_HORA_INICIO", horaInicio,
                        "P_HORA_FIN",    horaFin
                ));
    }

    // ── 16. SP_ADMIN_ELIMINAR_HORARIO ──────────────────────────
    public Map<String, Object> eliminarHorario(Long idHorario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ADMIN_ELIMINAR_HORARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_HORARIO", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of("P_ID_HORARIO", idHorario));
    }

    /* ── Helpers ── */
    private int bit(boolean b) { return b ? 1 : 0; }
}