package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TicketService {

    private final TicketRepository repo;

    public TicketService(TicketRepository repo) {
        this.repo = repo;
    }

    private int num(Object v) { return v == null ? 0 : ((Number) v).intValue(); }
    private String str(Object v) { return v == null ? "" : v.toString(); }

    // ── Crear ticket ──────────────────────────────────────────────
    public Long crearTicket(Long idUsuario, String tipo, String descripcion,
                             String imagenBase64, String imagenNombre) {
        Map<String, Object> res = repo.crearTicket(idUsuario, tipo, descripcion,
                imagenBase64, imagenNombre);
        int resultado = num(res.get("P_RESULTADO"));
        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Ya enviaste un reporte hoy. Puedes enviar uno nuevo mañana.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno al crear el ticket.");
        return ((Number) res.get("P_ID_TICKET")).longValue();
    }

    // ── Stats globales ────────────────────────────────────────────
    public Map<String, Object> statsTicketsAdmin() {
        Map<String, Object> res = repo.statsTicketsAdmin();
        if (num(res.get("P_RESULTADO")) == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error interno al obtener estadísticas.");
        Map<String, Object> stats = new HashMap<>();
        stats.put("total",       num(res.get("P_TOTAL")));
        stats.put("pendientes",  num(res.get("P_PENDIENTES")));
        stats.put("respondidos", num(res.get("P_RESPONDIDOS")));
        return stats;
    }

    // ── Listar tickets (sin imagen) ───────────────────────────────
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listarTicketsAdmin(String estado, String busqueda) {
        Map<String, Object> res = repo.listarTicketsAdmin(estado, busqueda);
        if (num(res.get("P_RESULTADO")) == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error interno al listar los tickets.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> {
            Map<String, Object> m = new HashMap<>();
            m.put("idTicket",       fila.get("ID_TICKET"));
            m.put("idUsuario",      fila.get("ID_USUARIO"));
            m.put("nombreUsuario",  str(fila.get("NOMBRE_USUARIO")));
            m.put("correo",         str(fila.get("CORREO_ELECTRONICO")));
            m.put("tipo",           str(fila.get("TIPO")));
            m.put("descripcion",    str(fila.get("DESCRIPCION")));
            m.put("tieneImagen",    num(fila.get("TIENE_IMAGEN")) == 1);
            m.put("estado",         str(fila.get("ESTADO")));
            m.put("respuesta",      fila.get("RESPUESTA"));
            m.put("fechaCreacion",  str(fila.get("FECHA_CREACION")));
            m.put("fechaRespuesta", fila.get("FECHA_RESPUESTA"));
            return m;
        }).toList();
    }

    // ── Obtener ticket individual (con imagen) ────────────────────
    @SuppressWarnings("unchecked")
    public Map<String, Object> obtenerTicketAdmin(Long idTicket) {
        Map<String, Object> res = repo.obtenerTicketAdmin(idTicket);
        int resultado = num(res.get("P_RESULTADO"));
        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno al obtener el ticket.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null || filas.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado.");

        Map<String, Object> fila = filas.get(0);
        Map<String, Object> m = new HashMap<>();
        m.put("idTicket",       fila.get("ID_TICKET"));
        m.put("idUsuario",      fila.get("ID_USUARIO"));
        m.put("nombreUsuario",  str(fila.get("NOMBRE_USUARIO")));
        m.put("correo",         str(fila.get("CORREO_ELECTRONICO")));
        m.put("tipo",           str(fila.get("TIPO")));
        m.put("descripcion",    str(fila.get("DESCRIPCION")));
        m.put("imagenUrl",      fila.get("IMAGEN_URL"));
        m.put("estado",         str(fila.get("ESTADO")));
        m.put("respuesta",      fila.get("RESPUESTA"));
        m.put("fechaCreacion",  str(fila.get("FECHA_CREACION")));
        m.put("fechaRespuesta", fila.get("FECHA_RESPUESTA"));
        return m;
    }

    // ── Responder ticket ──────────────────────────────────────────
    public void responderTicket(Long idTicket, Long idAdmin, String respuesta) {
        Map<String, Object> res = repo.responderTicket(idTicket, idAdmin, respuesta);
        int resultado = num(res.get("P_RESULTADO"));
        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.CONFLICT, "Este ticket ya fue respondido.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno al responder el ticket.");
    }

    // ── Eliminar ticket ───────────────────────────────────────────
    public void eliminarTicket(Long idTicket) {
        Map<String, Object> res = repo.eliminarTicket(idTicket);
        int resultado = num(res.get("P_RESULTADO"));
        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno al eliminar el ticket.");
    }
}