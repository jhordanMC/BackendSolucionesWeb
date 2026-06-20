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
public class UsuarioAdminRepository {

    private final JdbcTemplate jdbc;

    public UsuarioAdminRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ============================================================
    //  SP_LISTAR_USUARIOS_ADMIN
    // ============================================================
    public Map<String, Object> listarUsuariosAdmin(String busqueda, int pagina, int tamPagina) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_USUARIOS_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_BUSQUEDA",         Types.VARCHAR),
                        new SqlParameter   ("P_PAGINA",           Types.NUMERIC),
                        new SqlParameter   ("P_TAM_PAGINA",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_TOTAL_REGISTROS",  Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",           OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_BUSQUEDA",   busqueda == null ? "" : busqueda,
                        "P_PAGINA",     pagina,
                        "P_TAM_PAGINA", tamPagina
                ));
    }

    // ============================================================
    //  SP_OBTENER_USUARIO_ADMIN
    // ============================================================
    public Map<String, Object> obtenerUsuarioAdmin(Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_USUARIO_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_NOMBRES",          Types.VARCHAR),
                        new SqlOutParameter("P_APELLIDOS",        Types.VARCHAR),
                        new SqlOutParameter("P_CORREO",           Types.VARCHAR),
                        new SqlOutParameter("P_TELEFONO",         Types.VARCHAR),
                        new SqlOutParameter("P_TIPO_DOCUMENTO",   Types.VARCHAR),
                        new SqlOutParameter("P_NRO_DOCUMENTO",    Types.VARCHAR),
                        new SqlOutParameter("P_FECHA_REGISTRO",   Types.DATE),
                        new SqlOutParameter("P_ESTADO",           Types.NUMERIC),
                        new SqlOutParameter("P_ID_ROL",           Types.NUMERIC),
                        new SqlOutParameter("P_NOMBRE_ROL",       Types.VARCHAR),
                        new SqlOutParameter("P_SALDO",            Types.NUMERIC)
                )
                .execute(Map.of("P_ID_USUARIO", idUsuario));
    }

    // ============================================================
    //  SP_EDITAR_USUARIO_ADMIN
    // ============================================================
    public Map<String, Object> editarUsuarioAdmin(Long idUsuario, String nombres, String apellidos,
                                                    String correo, String telefono, String tipoDocumento,
                                                    String nroDocumento, Long idRol, int estado) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_EDITAR_USUARIO_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",       Types.NUMERIC),
                        new SqlParameter   ("P_NOMBRES",          Types.VARCHAR),
                        new SqlParameter   ("P_APELLIDOS",        Types.VARCHAR),
                        new SqlParameter   ("P_CORREO",           Types.VARCHAR),
                        new SqlParameter   ("P_TELEFONO",         Types.VARCHAR),
                        new SqlParameter   ("P_TIPO_DOCUMENTO",   Types.VARCHAR),
                        new SqlParameter   ("P_NRO_DOCUMENTO",    Types.VARCHAR),
                        new SqlParameter   ("P_ID_ROL",           Types.NUMERIC),
                        new SqlParameter   ("P_ESTADO",           Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",     idUsuario,
                        "P_NOMBRES",        nombres,
                        "P_APELLIDOS",      apellidos,
                        "P_CORREO",         correo,
                        "P_TELEFONO",       telefono == null ? "" : telefono,
                        "P_TIPO_DOCUMENTO", tipoDocumento == null ? "" : tipoDocumento,
                        "P_NRO_DOCUMENTO",  nroDocumento == null ? "" : nroDocumento,
                        "P_ID_ROL",         idRol,
                        "P_ESTADO",         estado
                ));
    }

    // ============================================================
    //  SP_CAMBIAR_ESTADO_USUARIO_ADMIN
    // ============================================================
    public Map<String, Object> cambiarEstadoUsuarioAdmin(Long idUsuario, int nuevoEstado) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_CAMBIAR_ESTADO_USUARIO_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",       Types.NUMERIC),
                        new SqlParameter   ("P_NUEVO_ESTADO",     Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",   idUsuario,
                        "P_NUEVO_ESTADO", nuevoEstado
                ));
    }

    // ============================================================
    //  SP_ELIMINAR_USUARIO_ADMIN
    // ============================================================
    public Map<String, Object> eliminarUsuarioAdmin(Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ELIMINAR_USUARIO_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR)
                )
                .execute(Map.of("P_ID_USUARIO", idUsuario));
    }

    // ============================================================
    //  SP_LISTAR_ROLES
    // ============================================================
    public Map<String, Object> listarRoles() {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_ROLES")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",           OracleTypes.CURSOR)
                )
                .execute(Map.of());
    }
}