package com.solwebp.upn.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;
import oracle.jdbc.OracleTypes;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.Map;

/**
 * Acceso a los SPs de Tarjeta vía SimpleJdbcCall (0 riesgo SQL-injection).
 *
 * SYS_REFCURSOR se declara como Types.OTHER — funciona con el driver JDBC
 * de Oracle incluido en spring-boot-starter-data-jpa sin necesidad de
 * importar oracle.jdbc.OracleTypes directamente.
 */
@Repository
public class TarjetaRepository {

    private final JdbcTemplate jdbc;

    public TarjetaRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ── Helper simple (sin cursor ni params especiales) ───────────────────────

    private SimpleJdbcCall sp(String nombre) {
        return new SimpleJdbcCall(jdbc).withProcedureName(nombre);
    }

    // ── 1. SP_OBTENER_TARJETAS_USUARIO ────────────────────────────────────────
    // Devuelve SYS_REFCURSOR → hay que declarar params manualmente

    public Map<String, Object> obtenerTarjetasUsuario(Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_TARJETAS_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR", OracleTypes.CURSOR)
                )
                .execute(Map.of("P_ID_USUARIO", idUsuario));
    }

    // ── 2. SP_AGREGAR_TARJETA_USUARIO ─────────────────────────────────────────

    public Map<String, Object> agregarTarjeta(Long idUsuario,
                                               String codigoTarjeta,
                                               String alias) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_AGREGAR_TARJETA_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",          Types.NUMERIC),
                        new SqlParameter   ("P_CODIGO_TARJETA",      Types.VARCHAR),
                        new SqlParameter   ("P_ALIAS",               Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",           Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",             Types.VARCHAR),
                        new SqlOutParameter("P_ID_TARJETA_USUARIO",  Types.NUMERIC)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",     idUsuario,
                        "P_CODIGO_TARJETA", codigoTarjeta,
                        "P_ALIAS",          alias
                ));
    }

    // ── 3. SP_EDITAR_TARJETA_USUARIO ──────────────────────────────────────────

    public Map<String, Object> editarTarjeta(Long idTarjetaUsuario,
                                              Long idUsuario,
                                              String nuevoAlias) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_EDITAR_TARJETA_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TARJETA_USUARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",         Types.NUMERIC),
                        new SqlParameter   ("P_NUEVO_ALIAS",        Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_TARJETA_USUARIO", idTarjetaUsuario,
                        "P_ID_USUARIO",         idUsuario,
                        "P_NUEVO_ALIAS",        nuevoAlias
                ));
    }

    // ── 4. SP_ELIMINAR_TARJETA_USUARIO ────────────────────────────────────────

    public Map<String, Object> eliminarTarjeta(Long idTarjetaUsuario,
                                                Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ELIMINAR_TARJETA_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TARJETA_USUARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",         Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_TARJETA_USUARIO", idTarjetaUsuario,
                        "P_ID_USUARIO",         idUsuario
                ));
    }

    // ── 5. SP_OBTENER_SALDO_TARJETA ───────────────────────────────────────────

    public Map<String, Object> obtenerSaldo(Long idTarjetaUsuario,
                                             Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_SALDO_TARJETA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_TARJETA_USUARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",         Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR),
                        new SqlOutParameter("P_SALDO",              Types.NUMERIC),
                        new SqlOutParameter("P_CODIGO_TARJETA",     Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_TARJETA_USUARIO", idTarjetaUsuario,
                        "P_ID_USUARIO",         idUsuario
                ));
    }
}