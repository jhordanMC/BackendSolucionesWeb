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
public class TicketRepository {

    private final JdbcTemplate jdbc;

    public TicketRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ── SP_CREAR_TICKET ───────────────────────────────────────────
    public Map<String, Object> crearTicket(Long idUsuario, String tipo,
                                            String descripcion,
                                            String imagenBase64, String imagenNombre) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_CREAR_TICKET")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",    Types.NUMERIC),
                        new SqlParameter   ("P_TIPO",          Types.VARCHAR),
                        new SqlParameter   ("P_DESCRIPCION",   Types.VARCHAR),
                        new SqlParameter   ("P_IMAGEN_BASE64", Types.CLOB),
                        new SqlParameter   ("P_IMAGEN_NOMBRE", Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",     Types.NUMERIC),
                        new SqlOutParameter("P_ID_TICKET",     Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",       Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",    idUsuario,
                        "P_TIPO",          tipo,
                        "P_DESCRIPCION",   descripcion,
                        "P_IMAGEN_BASE64", imagenBase64 != null ? imagenBase64 : "",
                        "P_IMAGEN_NOMBRE", imagenNombre != null ? imagenNombre : ""
                ));
    }

    // ── SP_STATS_TICKETS_ADMIN ────────────────────────────────────
    public Map<String, Object> statsTicketsAdmin() {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_STATS_TICKETS_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlOutParameter("P_TOTAL",       Types.NUMERIC),
                        new SqlOutParameter("P_PENDIENTES",  Types.NUMERIC),
                        new SqlOutParameter("P_RESPONDIDOS", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",   Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",     Types.VARCHAR)
                )
                .execute();
    }

    // ── SP_LISTAR_TICKETS_ADMIN (sin IMAGEN_URL) ──────────────────
    public Map<String, Object> listarTicketsAdmin(String estado, String busqueda) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ESTADO",   estado   != null ? estado   : "");
        params.put("P_BUSQUEDA", busqueda != null ? busqueda : "");

        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_TICKETS_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ESTADO",    Types.VARCHAR),
                        new SqlParameter   ("P_BUSQUEDA",  Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR)
                )
                .execute(params);
    }

    // ── SP_OBTENER_TICKET_ADMIN (con IMAGEN_URL, para el detalle) ─
    public Map<String, Object> obtenerTicketAdmin(Long idTicket) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_TICKET_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TICKET",  Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",     OracleTypes.CURSOR),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of("P_ID_TICKET", idTicket));
    }

    // ── SP_RESPONDER_TICKET ───────────────────────────────────────
    public Map<String, Object> responderTicket(Long idTicket, Long idAdmin,
                                                String respuesta) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_RESPONDER_TICKET")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TICKET",  Types.NUMERIC),
                        new SqlParameter   ("P_ID_ADMIN",   Types.NUMERIC),
                        new SqlParameter   ("P_RESPUESTA",  Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_TICKET", idTicket,
                        "P_ID_ADMIN",  idAdmin,
                        "P_RESPUESTA", respuesta
                ));
    }

    // ── SP_ELIMINAR_TICKET ────────────────────────────────────────
    public Map<String, Object> eliminarTicket(Long idTicket) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ELIMINAR_TICKET")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TICKET",  Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR)
                )
                .execute(Map.of("P_ID_TICKET", idTicket));
    }
}