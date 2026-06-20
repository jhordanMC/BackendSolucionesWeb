package com.solwebp.upn.backend.repository;

import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Repository
public class AuditoriaRepository {

    private final JdbcTemplate jdbc;

    public AuditoriaRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ── SP_LISTAR_AUDITORIAS ──────────────────────────────────────────────────
    // Lista auditorías con filtros: tabla, rango de fechas, usuario (nombre/correo)
    // Devuelve página + total de registros para paginación en el frontend

    public Map<String, Object> listarAuditorias(String tabla,
                                                  Date fechaIni,
                                                  Date fechaFin,
                                                  String usuario,
                                                  int pagina,
                                                  int tamPagina) {

        Map<String, Object> params = new HashMap<>();
        params.put("P_TABLA",       tabla);
        params.put("P_FECHA_INI",   fechaIni);
        params.put("P_FECHA_FIN",   fechaFin);
        params.put("P_USUARIO",     usuario);
        params.put("P_PAGINA",      pagina);
        params.put("P_TAM_PAGINA",  tamPagina);

        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_AUDITORIAS")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_TABLA",            Types.VARCHAR),
                        new SqlParameter   ("P_FECHA_INI",        Types.DATE),
                        new SqlParameter   ("P_FECHA_FIN",        Types.DATE),
                        new SqlParameter   ("P_USUARIO",          Types.VARCHAR),
                        new SqlParameter   ("P_PAGINA",           Types.NUMERIC),
                        new SqlParameter   ("P_TAM_PAGINA",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_TOTAL_REGISTROS",  Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",           OracleTypes.CURSOR)
                )
                .execute(params);
    }
}