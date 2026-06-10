package com.solwebp.upn.backend.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.Map;

@Repository
public class PerfilRepository {

    private final JdbcTemplate jdbc;

    public PerfilRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    private SimpleJdbcCall sp(String nombre) {
        return new SimpleJdbcCall(jdbc).withProcedureName(nombre);
    }

    public Map<String, Object> obtenerPerfil(Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_PERFIL_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",     Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",      Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",        Types.VARCHAR),
                        new SqlOutParameter("P_NOMBRES",        Types.VARCHAR),
                        new SqlOutParameter("P_APELLIDOS",      Types.VARCHAR),
                        new SqlOutParameter("P_TIPO_DOCUMENTO", Types.VARCHAR),
                        new SqlOutParameter("P_NRO_DOCUMENTO",  Types.VARCHAR),
                        new SqlOutParameter("P_CORREO",         Types.VARCHAR),
                        new SqlOutParameter("P_TELEFONO",       Types.VARCHAR),
                        new SqlOutParameter("P_TIPO_TARJETA",   Types.VARCHAR)
                )
                .execute(Map.of("P_ID_USUARIO", idUsuario));
    }

    public Map<String, Object> editarPerfil(Long idUsuario, String nombres, String apellidos,
                                             String tipoDocumento, String nroDocumento,
                                             String telefono) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_EDITAR_PERFIL_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",     Types.NUMERIC),
                        new SqlParameter   ("P_NOMBRES",        Types.VARCHAR),
                        new SqlParameter   ("P_APELLIDOS",      Types.VARCHAR),
                        new SqlParameter   ("P_TIPO_DOCUMENTO", Types.VARCHAR),
                        new SqlParameter   ("P_NRO_DOCUMENTO",  Types.VARCHAR),
                        new SqlParameter   ("P_TELEFONO",       Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",      Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",        Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",     idUsuario,
                        "P_NOMBRES",        nombres,
                        "P_APELLIDOS",      apellidos,
                        "P_TIPO_DOCUMENTO", tipoDocumento,
                        "P_NRO_DOCUMENTO",  nroDocumento,
                        "P_TELEFONO",       telefono
                ));
    }

    public Map<String, Object> cambiarContrasena(Long idUsuario, String contrasenaNuevaHash) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_CAMBIAR_CONTRASENA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",         Types.NUMERIC),
                        new SqlParameter   ("P_CONTRASENA_ACTUAL",  Types.VARCHAR),
                        new SqlParameter   ("P_CONTRASENA_NUEVA",   Types.VARCHAR),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR),
                        new SqlOutParameter("P_HASH_ACTUAL",        Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",        idUsuario,
                        "P_CONTRASENA_ACTUAL", "",           // el backend compara con BCrypt
                        "P_CONTRASENA_NUEVA",  contrasenaNuevaHash
                ));
    }
}