package com.solwebp.upn.backend.repository;

import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.Map;

@Repository
public class VerbusesRepository {

    private final JdbcTemplate jdbc;

    public VerbusesRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ── 1. SP_OBTENER_LINEAS ──────────────────────────────────────────────────
    // Retorna todas las líneas activas con info general (panel izquierdo verbuses)

    public Map<String, Object> obtenerLineas() {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_LINEAS")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of());
    }

    // ── 2. SP_OBTENER_PARADEROS_RUTA ──────────────────────────────────────────
    // Paraderos ordenados de la ruta ida o vuelta de una línea

    public Map<String, Object> obtenerParaderosRuta(Long idLinea, String idaVuelta) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_PARADEROS_RUTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_LINEA",   Types.NUMERIC),
                        new SqlParameter   ("P_IDA_VUELTA", Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",     OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_ID_LINEA",   idLinea,
                        "P_IDA_VUELTA", idaVuelta
                ));
    }

    // ── 3. SP_OBTENER_BUSES_LINEA ─────────────────────────────────────────────
    // Buses activos de una línea con conductor y turno asignado

    public Map<String, Object> obtenerBusesLinea(Long idLinea) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_BUSES_LINEA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_LINEA",  Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of("P_ID_LINEA", idLinea));
    }
}