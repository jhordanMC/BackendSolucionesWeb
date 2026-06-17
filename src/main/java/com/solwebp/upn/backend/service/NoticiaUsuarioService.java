package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.NoticiaUsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Clob;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NoticiaUsuarioService {

    private final NoticiaUsuarioRepository repo;

    public NoticiaUsuarioService(NoticiaUsuarioRepository repo) {
        this.repo = repo;
    }

    // ── Feed paginado ────────────────────────────────────────────────
    public Map<String, Object> listarNoticias(String categoria, int pagina, int tamPagina) {
        Map<String, Object> res = repo.listarNoticiasUsuario(categoria, pagina, tamPagina);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar noticias.");

        List<Map<String, Object>> filas = NoticiaUsuarioRepository.extraerFilas(res, "P_CURSOR");

        return Map.of(
                "total",    toInt(res.get("P_TOTAL_REGISTROS")),
                "pagina",   pagina,
                "noticias", filas.stream().map(this::mapFilaLista).toList()
        );
    }

    private Map<String, Object> mapFilaLista(Map<String, Object> fila) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",        toLong(fila.get("ID_NOTICIA")));
        m.put("titulo",    str(fila.get("TITULO")));
        m.put("resumen",   str(fila.get("LEAD")));
        m.put("categoria", str(fila.get("CATEGORIA")));
        m.put("imagen",    str(fila.get("IMAGEN_URL")));
        m.put("vistas",    toInt(fila.get("VISTAS")));
        m.put("destacada", toInt(fila.get("DESTACADA")) == 1);
        m.put("fecha",     mapFecha(fila.get("FECHA_CREACION")));
        m.put("autor",     str(fila.get("AUTOR")));
        return m;
    }

    // ── Detalle completo ─────────────────────────────────────────────
    public Map<String, Object> obtenerDetalle(Long idNoticia) {
        Map<String, Object> res = repo.obtenerNoticiaDetalle(idNoticia);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada o no publicada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener la noticia.");

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("titulo",        str(res.get("P_TITULO")));
        m.put("contenidoHtml", str(res.get("P_CONTENIDO_HTML")));
        m.put("lead",          str(res.get("P_LEAD")));
        m.put("categoria",     str(res.get("P_CATEGORIA")));
        m.put("imagenUrl",     str(res.get("P_IMAGEN_URL")));
        m.put("vistas",        toInt(res.get("P_VISTAS")));
        m.put("fecha",         mapFecha(res.get("P_FECHA_CREACION")));
        m.put("autor",         str(res.get("P_AUTOR")));
        return m;
    }

    // ── Registrar vista ──────────────────────────────────────────────
    // resultado 2 = ya visto antes → no es error, simplemente no suma
    public int registrarVista(Long idNoticia, Long idUsuario) {
        Map<String, Object> res = repo.registrarVistaNoticia(idNoticia, idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al registrar la vista.");

        return toInt(res.get("P_VISTAS_ACTUALES"));
    }

    // ── Relacionadas ─────────────────────────────────────────────────
    public List<Map<String, Object>> listarRelacionadas(Long idNoticia, String categoria, int max) {
        Map<String, Object> res = repo.listarNoticiasRelacionadas(idNoticia, categoria, max);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar relacionadas.");

        List<Map<String, Object>> filas = NoticiaUsuarioRepository.extraerFilas(res, "P_CURSOR");

        return filas.stream().map(f -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",        toLong(f.get("ID_NOTICIA")));
            m.put("titulo",    str(f.get("TITULO")));
            m.put("categoria", str(f.get("CATEGORIA")));
            m.put("imagen",    str(f.get("IMAGEN_URL")));
            m.put("vistas",    toInt(f.get("VISTAS")));
            return m;
        }).toList();
    }

    // ── Comentarios raíz ─────────────────────────────────────────────
    public Map<String, Object> listarComentarios(Long idNoticia, Long idUsuario) {
        Map<String, Object> res = repo.listarComentariosNoticia(idNoticia, idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar comentarios.");

        List<Map<String, Object>> filas = NoticiaUsuarioRepository.extraerFilas(res, "P_CURSOR");

        return Map.of(
                "total",       toInt(res.get("P_TOTAL")),
                "comentarios", filas.stream().map(this::mapComentario).toList()
        );
    }

    // ── Respuestas de un comentario ──────────────────────────────────
    public List<Map<String, Object>> listarRespuestas(Long idComentarioPadre, Long idUsuario) {
        Map<String, Object> res = repo.listarRespuestasComentario(idComentarioPadre, idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar respuestas.");

        List<Map<String, Object>> filas = NoticiaUsuarioRepository.extraerFilas(res, "P_CURSOR");
        return filas.stream().map(this::mapComentario).toList();
    }

    private Map<String, Object> mapComentario(Map<String, Object> f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",              toLong(f.get("ID_COMENTARIO")));
        m.put("idUsuario",       toLong(f.get("ID_USUARIO")));
        m.put("autor",           str(f.get("AUTOR")));
        m.put("contenido",       str(f.get("CONTENIDO")));
        m.put("fecha",           mapFecha(f.get("FECHA_CREACION")));
        m.put("totalLikes",      toInt(f.get("TOTAL_LIKES")));
        m.put("leDioLike",       toInt(f.get("LE_DIO_LIKE")) == 1);
        m.put("totalRespuestas", toInt(f.getOrDefault("TOTAL_RESPUESTAS", 0)));
        return m;
    }

    // ── Crear comentario / respuesta ─────────────────────────────────
    public Long crearComentario(Long idNoticia, Long idUsuario,
                                Long idComentarioPadre, String contenido) {
        Map<String, Object> res = repo.crearComentario(idNoticia, idUsuario, idComentarioPadre, contenido);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El comentario al que intenta responder no existe.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al publicar el comentario.");

        return toLong(res.get("P_ID_COMENTARIO"));
    }

    // ── Eliminar comentario ──────────────────────────────────────────
    public void eliminarComentario(Long idComentario, Long idUsuario) {
        Map<String, Object> res = repo.eliminarComentario(idComentario, idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentario no encontrado.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No autorizado para eliminar este comentario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar el comentario.");
    }

    // ── Toggle like ──────────────────────────────────────────────────
    public Map<String, Object> toggleLike(Long idComentario, Long idUsuario) {
        Map<String, Object> res = repo.toggleLikeComentario(idComentario, idUsuario);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentario no encontrado.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al procesar el like.");

        return Map.of(
                "leDioLike",  toInt(res.get("P_LE_DIO_LIKE")) == 1,
                "totalLikes", toInt(res.get("P_TOTAL_LIKES"))
        );
    }

    // ── Helpers ──────────────────────────────────────────────────────
    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return 0;
    }

    private long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al leer un identificador.");
    }

    private String str(Object val) {
        if (val == null) return "";
        if (val instanceof Clob clob) {
            try { return clob.getSubString(1, (int) clob.length()); }
            catch (SQLException e) { return ""; }
        }
        return val.toString();
    }

    private Object mapFecha(Object val) {
        if (val instanceof Timestamp t) return t.toLocalDateTime();
        if (val instanceof Date d)     return d.toLocalDate();
        return val;
    }
}