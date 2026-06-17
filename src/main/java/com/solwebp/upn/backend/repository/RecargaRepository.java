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
public class RecargaRepository {

    private final JdbcTemplate jdbc;

    public RecargaRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ── 1. SP_OBTENER_TARJETAS_PARA_RECARGA ──────────────────────────────────
    // Valida si el usuario tiene tarjetas — si no, el guard bloquea /recargas

    public Map<String, Object> obtenerTarjetasParaRecarga(Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_TARJETAS_PARA_RECARGA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",     OracleTypes.CURSOR)
                )
                .execute(Map.of("P_ID_USUARIO", idUsuario));
    }

    // ── 2. SP_REGISTRAR_RECARGA ───────────────────────────────────────────────
    // Inserta recarga y actualiza saldo en una sola transacción

    public Map<String, Object> registrarRecarga(Long idTarjetaUsuario,
                                                 Long idUsuario,
                                                 Long idMetodoPago,
                                                 Double monto,
                                                 String canal) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_REGISTRAR_RECARGA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TARJETA_USUARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",         Types.NUMERIC),
                        new SqlParameter   ("P_ID_METODO_PAGO",     Types.NUMERIC),
                        new SqlParameter   ("P_MONTO",              Types.NUMERIC),
                        new SqlParameter   ("P_CANAL",              Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR),
                        new SqlOutParameter("P_ID_RECARGA",         Types.NUMERIC),
                        new SqlOutParameter("P_SALDO_NUEVO",        Types.NUMERIC)
                )
                .execute(Map.of(
                        "P_ID_TARJETA_USUARIO", idTarjetaUsuario,
                        "P_ID_USUARIO",         idUsuario,
                        "P_ID_METODO_PAGO",     idMetodoPago,
                        "P_MONTO",              monto,
                        "P_CANAL",              canal
                ));
    }

    // ── 3. SP_OBTENER_HISTORIAL_RECARGAS ──────────────────────────────────────
    // Historial de una tarjeta con nombre e imagen del método de pago

    public Map<String, Object> obtenerHistorialRecargas(Long idTarjetaUsuario,
                                                          Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_HISTORIAL_RECARGAS")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TARJETA_USUARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",         Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",             OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_ID_TARJETA_USUARIO", idTarjetaUsuario,
                        "P_ID_USUARIO",         idUsuario
                ));
    }
    // ── 4. SP_OBTENER_METODOS_PAGO ────────────────────────────────────────────
    // Lista de métodos de pago activos para el selector

    public Map<String, Object> obtenerMetodosPago() {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_METODOS_PAGO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlOutParameter("P_RESULTADO", Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",   Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",    OracleTypes.CURSOR)
                )
                .execute(Map.of());
    }
}