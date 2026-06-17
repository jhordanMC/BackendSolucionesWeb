package com.solwebp.upn.backend.repository;

import oracle.jdbc.OracleTypes;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.util.List;
import java.util.Map;

@Repository
public class NoticiaRepository {

    private final JdbcTemplate jdbc;

    public NoticiaRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    // ============================================================
    //  SP_LISTAR_NOTICIAS_ADMIN
    //  Devuelve P_RESULTADO, P_MENSAJE, P_TOTAL_REGISTROS y la lista
    //  de filas del cursor bajo la key "P_CURSOR".
    // ============================================================
    public Map<String, Object> listarNoticiasAdmin(String categoria, String busqueda,
                                                     int pagina, int tamPagina) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_LISTAR_NOTICIAS_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_CATEGORIA",        Types.VARCHAR),
                        new SqlParameter   ("P_BUSQUEDA",         Types.VARCHAR),
                        new SqlParameter   ("P_PAGINA",           Types.NUMERIC),
                        new SqlParameter   ("P_TAM_PAGINA",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_TOTAL_REGISTROS",  Types.NUMERIC),
                        new SqlOutParameter("P_CURSOR",           OracleTypes.CURSOR)
                )
                .execute(Map.of(
                        "P_CATEGORIA",  categoria,
                        "P_BUSQUEDA",   busqueda == null ? "" : busqueda,
                        "P_PAGINA",     pagina,
                        "P_TAM_PAGINA", tamPagina
                ));
    }

    // ============================================================
    //  SP_OBTENER_NOTICIA_ADMIN
    // ============================================================
    public Map<String, Object> obtenerNoticiaAdmin(Long idNoticia) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_OBTENER_NOTICIA_ADMIN")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_TITULO",           Types.VARCHAR),
                        new SqlOutParameter("P_CONTENIDO_HTML",   Types.CLOB),
                        new SqlOutParameter("P_LEAD",             Types.VARCHAR),
                        new SqlOutParameter("P_CATEGORIA",        Types.VARCHAR),
                        new SqlOutParameter("P_IMAGEN_URL",       Types.CLOB),
                        new SqlOutParameter("P_PUBLICADA",        Types.NUMERIC),
                        new SqlOutParameter("P_DESTACADA",        Types.NUMERIC)
                )
                .execute(Map.of("P_ID_NOTICIA", idNoticia));
    }

    // ============================================================
    //  SP_CREAR_NOTICIA
    // ============================================================
    public Map<String, Object> crearNoticia(Long idUsuario, String titulo, String contenidoHtml,
                                              String lead, String categoria, String imagenUrl,
                                              int publicada, int destacada) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_CREAR_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_USUARIO",       Types.NUMERIC),
                        new SqlParameter   ("P_TITULO",           Types.VARCHAR),
                        new SqlParameter   ("P_CONTENIDO_HTML",   Types.CLOB),
                        new SqlParameter   ("P_LEAD",             Types.VARCHAR),
                        new SqlParameter   ("P_CATEGORIA",        Types.VARCHAR),
                        new SqlParameter   ("P_IMAGEN_URL",       Types.CLOB),
                        new SqlParameter   ("P_PUBLICADA",        Types.NUMERIC),
                        new SqlParameter   ("P_DESTACADA",        Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR),
                        new SqlOutParameter("P_ID_NOTICIA",       Types.NUMERIC)
                )
                .execute(Map.of(
                        "P_ID_USUARIO",     idUsuario,
                        "P_TITULO",         titulo,
                        "P_CONTENIDO_HTML", contenidoHtml,
                        "P_LEAD",           lead,
                        "P_CATEGORIA",      categoria,
                        "P_IMAGEN_URL",     imagenUrl,
                        "P_PUBLICADA",      publicada,
                        "P_DESTACADA",      destacada
                ));
    }

    // ============================================================
    //  SP_EDITAR_NOTICIA
    // ============================================================
    public Map<String, Object> editarNoticia(Long idNoticia, String titulo, String contenidoHtml,
                                               String lead, String categoria, String imagenUrl,
                                               int publicada, int destacada) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_EDITAR_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",       Types.NUMERIC),
                        new SqlParameter   ("P_TITULO",           Types.VARCHAR),
                        new SqlParameter   ("P_CONTENIDO_HTML",   Types.CLOB),
                        new SqlParameter   ("P_LEAD",             Types.VARCHAR),
                        new SqlParameter   ("P_CATEGORIA",        Types.VARCHAR),
                        new SqlParameter   ("P_IMAGEN_URL",       Types.CLOB),
                        new SqlParameter   ("P_PUBLICADA",        Types.NUMERIC),
                        new SqlParameter   ("P_DESTACADA",        Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR)
                )
                .execute(Map.of(
                        "P_ID_NOTICIA",     idNoticia,
                        "P_TITULO",         titulo,
                        "P_CONTENIDO_HTML", contenidoHtml,
                        "P_LEAD",           lead,
                        "P_CATEGORIA",      categoria,
                        "P_IMAGEN_URL",     imagenUrl,
                        "P_PUBLICADA",      publicada,
                        "P_DESTACADA",      destacada
                ));
    }

    // ============================================================
    //  SP_ELIMINAR_NOTICIA
    // ============================================================
    public Map<String, Object> eliminarNoticia(Long idNoticia) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_ELIMINAR_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",       Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",        Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",          Types.VARCHAR)
                )
                .execute(Map.of("P_ID_NOTICIA", idNoticia));
    }

    // ============================================================
    //  SP_CAMBIAR_PUBLICACION_NOTICIA
    // ============================================================
    public Map<String, Object> cambiarPublicacionNoticia(Long idNoticia) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_CAMBIAR_PUBLICACION_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",         Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR),
                        new SqlOutParameter("P_PUBLICADA_ACTUAL",   Types.NUMERIC)
                )
                .execute(Map.of("P_ID_NOTICIA", idNoticia));
    }

    // ============================================================
    //  SP_TOGGLE_DESTACADA_NOTICIA
    // ============================================================
    public Map<String, Object> toggleDestacadaNoticia(Long idNoticia) {
        return new SimpleJdbcCall(jdbc)
                .withProcedureName("SP_TOGGLE_DESTACADA_NOTICIA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter   ("P_ID_NOTICIA",         Types.NUMERIC),
                        new SqlOutParameter("P_RESULTADO",          Types.NUMERIC),
                        new SqlOutParameter("P_MENSAJE",            Types.VARCHAR),
                        new SqlOutParameter("P_DESTACADA_ACTUAL",   Types.NUMERIC)
                )
                .execute(Map.of("P_ID_NOTICIA", idNoticia));
    }

    // ============================================================
    //  Helper para extraer la lista de filas del cursor de forma
    //  segura, ya sea que SimpleJdbcCall lo devuelva bajo la key
    //  del parámetro ("P_CURSOR") o como "#result-set-1".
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