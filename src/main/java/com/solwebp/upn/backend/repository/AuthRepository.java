package com.solwebp.upn.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;
import java.sql.Types;
import javax.sql.DataSource;
import java.util.Map;

/**
 * Llama los Stored Procedures via SimpleJdbcCall.
 * Parámetros nombrados → 0 riesgo de SQL injection.
 */
@Repository
public class AuthRepository {

    private final JdbcTemplate jdbc;

    public AuthRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    private SimpleJdbcCall sp(String nombre) {
        return new SimpleJdbcCall(jdbc).withProcedureName(nombre);
    }

    public Map<String, Object> registrar(String nombres, String apellidos,
            String tipoDoc, String nroDoc, String correo,
            String contrasenaHash, String telefono) {
        return sp("SP_REGISTRAR_USUARIO").execute(Map.of(
                "P_NOMBRES",     nombres,
                "P_APELLIDOS",   apellidos,
                "P_TIPO_DOC",    tipoDoc,
                "P_NRO_DOC",     nroDoc,
                "P_CORREO",      correo,
                "P_CONTRASENA",  contrasenaHash,
                "P_TELEFONO",    telefono
        ));
    }

    public Map<String, Object> login(String correo, String contrasena) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LOGIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_CORREO",     Types.VARCHAR),
                        new SqlParameter   ("P_CONTRASENA", Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR),
                        new SqlOutParameter("P_HASH",       Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_CORREO",     correo,
                        "P_CONTRASENA", contrasena
                ));
    }

    // SP unificado: valida usuario + genera código 2FA en un solo viaje a Oracle
    public Map<String, Object> loginYGenerarCodigo(String correo) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LOGIN_Y_GENERAR_CODIGO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_CORREO",     Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR),
                        new SqlOutParameter("P_HASH",       Types.VARCHAR),
                        new SqlOutParameter("P_CODIGO",     Types.VARCHAR)
                )
                .execute(Map.of("P_CORREO", correo));
    }

    public Map<String, Object> verificar2FA(String correo, String codigo) {
        return sp("SP_VERIFICAR_2FA").execute(Map.of(
                "P_CORREO", correo,
                "P_CODIGO", codigo
        ));
    }

    public Map<String, Object> reenviarCodigo(String correo) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_REENVIAR_CODIGO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                    new SqlParameter("P_CORREO",     java.sql.Types.VARCHAR),
                    new SqlOutParameter("P_RESULTADO", java.sql.Types.NUMERIC),
                    new SqlOutParameter("P_MENSAJE",   java.sql.Types.VARCHAR)
                )
                .execute(Map.of("P_CORREO", correo));
    }

    public Map<String, Object> recuperarContrasena(String correo) {
        return sp("SP_RECUPERAR_CONTRASENA").execute(Map.of(
                "P_CORREO", correo
        ));
    }

    public Map<String, Object> validarTokenRecuperacion(String token) {
        return sp("SP_VALIDAR_TOKEN_RECUPERACION").execute(Map.of(
                "P_TOKEN", token
        ));
    }

    public Map<String, Object> resetPassword(String token, String contrasenaHash) {
        return sp("SP_RESET_PASSWORD").execute(Map.of(
                "P_TOKEN",            token,
                "P_NUEVA_CONTRASENA", contrasenaHash
        ));
    }
}