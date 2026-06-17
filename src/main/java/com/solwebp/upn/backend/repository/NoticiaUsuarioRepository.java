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
import java.util.List;
import java.util.Map;

@Repository
public class NoticiaUsuarioRepository {

    private final JdbcTemplate jdbc;

    public NoticiaUsuarioRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ============================================================
    //  SP_LISTAR_NOTICIAS_USUARIO
    // ============================================================
    public Map<String, Object> listarNoticiasUsuario(String categoria, int pagina, int tamPagina) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_NOTICIAS_USUARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_CATEGORIA",       Types.VARCHAR),
                        new SqlParameter   ("P_PAGINA",          Types.NUMERIC),
                        new SqlParameter   ("P_TAM_PAGINA",      Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",       Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",         Types.VARCHAR),
                        new SqlOutParameter("P_TOTAL_REGISTROS", Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",          OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_CATEGORIA",  categoria,
                        "P_PAGINA",     pagina,
                        "P_TAM_PAGINA", tamPagina
                ));
    }

    // ============================================================
    //  SP_OBTENER_NOTICIA_DETALLE
    // ============================================================
    public Map<String, Object> obtenerNoticiaDetalle(Long idNoticia) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_NOTICIA_DETALLE")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",     Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",      Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",        Types.VARCHAR),
                        new SqlOutParameter("P_TITULO",         Types.VARCHAR),
                        new SqlOutParameter("P_CONTENIDO_HTML", Types.CLOB),
                        new SqlOutParameter("P_LEAD",           Types.VARCHAR),
                        new SqlOutParameter("P_CATEGORIA",      Types.VARCHAR),
                        new SqlOutParameter("P_IMAGEN_URL",     Types.CLOB),
                        new SqlOutParameter("P_VISTAS",         Types.NUMERIC),
                        new SqlOutParameter("P_FECHA_CREACION", Types.DATE),
                        new SqlOutParameter("P_AUTOR",          Types.VARCHAR)
                )
                .execute(Map.of("P_ID_NOTICIA", idNoticia));
    }

    // ============================================================
    //  SP_REGISTRAR_VISTA_NOTICIA
    // ============================================================
    public Map<String, Object> registrarVistaNoticia(Long idNoticia, Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_REGISTRAR_VISTA_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",       Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_VISTAS_ACTUALES",  Types.NUMERIC)
                )
                .execute(Map.of(
                        "P_ID_NOTICIA", idNoticia,
                        "P_ID_USUARIO", idUsuario
                ));
    }

    // ============================================================
    //  SP_LISTAR_NOTICIAS_RELACIONADAS
    // ============================================================
    public Map<String, Object> listarNoticiasRelacionadas(Long idNoticia, String categoria, int maxResultados) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_NOTICIAS_RELACIONADAS")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",     Types.NUMERIC),
                        new SqlParameter   ("P_CATEGORIA",      Types.VARCHAR),
                        new SqlParameter   ("P_MAX_RESULTADOS", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",      Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",        Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",         OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_ID_NOTICIA",     idNoticia,
                        "P_CATEGORIA",      categoria,
                        "P_MAX_RESULTADOS", maxResultados
                ));
    }

    // ============================================================
    //  SP_LISTAR_COMENTARIOS_NOTICIA
    // ============================================================
    public Map<String, Object> listarComentariosNoticia(Long idNoticia, Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_COMENTARIOS_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO", Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",  Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",    Types.VARCHAR),
                        new SqlOutParameter("P_TOTAL",      Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",     OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_ID_NOTICIA", idNoticia,
                        "P_ID_USUARIO", idUsuario
                ));
    }

    // ============================================================
    //  SP_LISTAR_RESPUESTAS_COMENTARIO
    // ============================================================
    public Map<String, Object> listarRespuestasComentario(Long idComentarioPadre, Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_RESPUESTAS_COMENTARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_COMENTARIO_PADRE", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",          Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",           Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",             Types.VARCHAR),
                        new SqlOutParameter("P_CURSOR",              OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_ID_COMENTARIO_PADRE", idComentarioPadre,
                        "P_ID_USUARIO",          idUsuario
                ));
    }

    // ============================================================
    //  SP_CREAR_COMENTARIO
    // ============================================================
    public Map<String, Object> crearComentario(Long idNoticia, Long idUsuario,
                                                Long idComentarioPadre, String contenido) {
        // idComentarioPadre puede ser NULL (comentario raíz)
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_NOTICIA",          idNoticia);
        params.put("P_ID_USUARIO",          idUsuario);
        params.put("P_ID_COMENTARIO_PADRE", idComentarioPadre);   // null permitido
        params.put("P_CONTENIDO",           contenido);

        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_CREAR_COMENTARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",          Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",          Types.NUMERIC),
                        new SqlParameter   ("P_ID_COMENTARIO_PADRE", Types.NUMERIC),
                        new SqlParameter   ("P_CONTENIDO",           Types.CLOB),
                        new SqlOutParameter("P_RESULTADO",           Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",             Types.VARCHAR),
                        new SqlOutParameter("P_ID_COMENTARIO",       Types.NUMERIC)
                )
                .execute(params);
    }

    // ============================================================
    //  SP_ELIMINAR_COMENTARIO
    // ============================================================
    public Map<String, Object> eliminarComentario(Long idComentario, Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ELIMINAR_COMENTARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_COMENTARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",    Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",     Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",       Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_COMENTARIO", idComentario,
                        "P_ID_USUARIO",    idUsuario
                ));
    }

    // ============================================================
    //  SP_TOGGLE_LIKE_COMENTARIO
    // ============================================================
    public Map<String, Object> toggleLikeComentario(Long idComentario, Long idUsuario) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_TOGGLE_LIKE_COMENTARIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_COMENTARIO", Types.NUMERIC),
                        new SqlParameter   ("P_ID_USUARIO",    Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",     Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",       Types.VARCHAR),
                        new SqlOutParameter("P_LE_DIO_LIKE",   Types.NUMERIC),
                        new SqlOutParameter("P_TOTAL_LIKES",   Types.NUMERIC)
                )
                .execute(Map.of(
                        "P_ID_COMENTARIO", idComentario,
                        "P_ID_USUARIO",    idUsuario
                ));
    }

    // ============================================================
    //  Helper — igual que en NoticiaRepository
    // ============================================================
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> extraerFilas(Map<String, Object> resultado, String key) {
        Object filas = resultado.get(key);
        if (filas == null) filas = resultado.get("#result-set-1");
        if (filas instanceof List<?> lista) {
            return (List<Map<String, Object>>) lista;
        }
        return List.of();
    }
}