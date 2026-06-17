package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.NoticiaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Clob;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Service
public class NoticiaService {

    private final NoticiaRepository noticiaRepository;

    public NoticiaService(NoticiaRepository noticiaRepository) {
        this.noticiaRepository = noticiaRepository;
    }

    // ── Listar (admin) ───────────────────────────────────────────────
    public Map<String, Object> listarNoticiasAdmin(String categoria, String busqueda,
                                                     int pagina, int tamPagina) {
        Map<String, Object> res = noticiaRepository.listarNoticiasAdmin(categoria, busqueda, pagina, tamPagina);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al listar noticias.");

        List<Map<String, Object>> filas = NoticiaRepository.extraerFilas(res, "P_CURSOR");

        return Map.of(
                "total",     toInt(res.get("P_TOTAL_REGISTROS")),
                "pagina",    pagina,
                "noticias",  filas.stream().map(this::mapFilaListado).toList()
        );
    }

    private Map<String, Object> mapFilaListado(Map<String, Object> fila) {
        return Map.of(
                "id",         toLong(fila.get("ID_NOTICIA")),
                "titulo",     str(fila.get("TITULO")),
                "resumen",    str(fila.get("LEAD")),
                "categoria",  str(fila.get("CATEGORIA")),
                "imagen",     str(fila.get("IMAGEN_URL")),
                "vistas",     toInt(fila.get("VISTAS")),
                "publicada",  toInt(fila.get("PUBLICADA")) == 1,
                "destacada",  toInt(fila.get("DESTACADA")) == 1,
                "fecha",      fila.get("FECHA_CREACION") instanceof Timestamp t ? t.toLocalDateTime() : fila.get("FECHA_CREACION")
        );
    }

    // ── Obtener una (admin, para precargar el form) ─────────────────
    public Map<String, Object> obtenerNoticiaAdmin(Long idNoticia) {
        Map<String, Object> res = noticiaRepository.obtenerNoticiaAdmin(idNoticia);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener la noticia.");

        return Map.of(
                "titulo",        str(res.get("P_TITULO")),
                "contenidoHtml", str(res.get("P_CONTENIDO_HTML")),
                "lead",          str(res.get("P_LEAD")),
                "categoria",     str(res.get("P_CATEGORIA")),
                "imagenUrl",     str(res.get("P_IMAGEN_URL")),
                "publicada",     toInt(res.get("P_PUBLICADA")) == 1,
                "destacada",     toInt(res.get("P_DESTACADA")) == 1
        );
    }

    // ── Crear ─────────────────────────────────────────────────────────
    public Long crearNoticia(Long idUsuario, String titulo, String contenidoHtml, String lead,
                              String categoria, String imagenUrl, boolean publicada, boolean destacada) {
        Map<String, Object> res = noticiaRepository.crearNoticia(
                idUsuario, titulo, contenidoHtml, lead, categoria, imagenUrl,
                publicada ? 1 : 0, destacada ? 1 : 0
        );
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al crear la noticia.");

        return toLong(res.get("P_ID_NOTICIA"));
    }

    // ── Editar ────────────────────────────────────────────────────────
    public void editarNoticia(Long idNoticia, String titulo, String contenidoHtml, String lead,
                               String categoria, String imagenUrl, boolean publicada, boolean destacada) {
        Map<String, Object> res = noticiaRepository.editarNoticia(
                idNoticia, titulo, contenidoHtml, lead, categoria, imagenUrl,
                publicada ? 1 : 0, destacada ? 1 : 0
        );
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al actualizar la noticia.");
    }

    // ── Eliminar (lógico) ────────────────────────────────────────────
    public void eliminarNoticia(Long idNoticia) {
        Map<String, Object> res = noticiaRepository.eliminarNoticia(idNoticia);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar la noticia.");
    }

    // ── Cambiar publicación ──────────────────────────────────────────
    public boolean cambiarPublicacionNoticia(Long idNoticia) {
        Map<String, Object> res = noticiaRepository.cambiarPublicacionNoticia(idNoticia);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al cambiar la publicación.");

        return toInt(res.get("P_PUBLICADA_ACTUAL")) == 1;
    }

    // ── Toggle destacada ─────────────────────────────────────────────
    public boolean toggleDestacadaNoticia(Long idNoticia) {
        Map<String, Object> res = noticiaRepository.toggleDestacadaNoticia(idNoticia);
        int resultado = toInt(res.get("P_RESULTADO"));

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Noticia no encontrada.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al destacar la noticia.");

        return toInt(res.get("P_DESTACADA_ACTUAL")) == 1;
    }

    // ── Helpers ──────────────────────────────────────────────────────
    private int toInt(Object val) {
        if (val instanceof Number n) return n.intValue();
        return 0;
    }

    private long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al leer el id de la noticia.");
    }

    private String str(Object val) {
        if (val == null) return "";
        // Oracle devuelve columnas CLOB como java.sql.Clob — hay que leerlo con getSubString.
        // Llamar a .toString() sobre un oracle.sql.CLOB imprime la referencia del objeto, no el contenido.
        if (val instanceof Clob clob) {
            try {
                return clob.getSubString(1, (int) clob.length());
            } catch (SQLException e) {
                return "";
            }
        }
        return val.toString();
    }
}