package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.GestionarLineasRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GestionarLineasService {

    private final GestionarLineasRepository repo;

    public GestionarLineasService(GestionarLineasRepository repo) {
        this.repo = repo;
    }

    /* ════════════════════════ LÍNEAS ════════════════════════ */

    // resultado=1 → sin líneas registradas (no es error, panel vacío)
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listarLineas() {
        Map<String, Object> res = repo.listarLineas();
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) return List.of();
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las líneas.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> {
            Map<String, Object> m = new HashMap<>();
            m.put("idLinea",    fila.get("ID_LINEA"));
            m.put("nombre",     str(fila.get("NOMBRE_LINEA")));
            m.put("idEmpresa",  fila.get("ID_EMPRESA"));
            m.put("empresa",    str(fila.get("EMPRESA")));
            m.put("origen",     str(fila.get("ORIGEN")));
            m.put("destino",    str(fila.get("DESTINO")));
            return m;
        }).toList();
    }

    public Long crearLinea(String nombre, Long idEmpresa) {
        Map<String, Object> res = repo.crearLinea(nombre, idEmpresa);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa no encontrada.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una línea con ese nombre.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al crear la línea.");

        return ((Number) res.get("P_ID_LINEA")).longValue();
    }

    public void actualizarLinea(Long idLinea, String nombre, Long idEmpresa) {
        Map<String, Object> res = repo.actualizarLinea(idLinea, nombre, idEmpresa);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Línea no encontrada.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa no encontrada.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al actualizar la línea.");
    }

    public void eliminarLinea(Long idLinea) {
        Map<String, Object> res = repo.eliminarLinea(idLinea);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Línea no encontrada.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar la línea.");
    }

    /* ════════════════════════ RUTAS ════════════════════════ */

    // resultado=2 → sin rutas registradas (no es error, lista vacía)
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listarRutasLinea(Long idLinea) {
        Map<String, Object> res = repo.listarRutasLinea(idLinea);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Línea no encontrada.");
        if (resultado == 2) return List.of();
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las rutas.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> {
            Map<String, Object> m = new HashMap<>();
            m.put("idRuta",         fila.get("ID_RUTA"));
            m.put("idLinea",        fila.get("ID_LINEA"));
            m.put("idaVuelta",      str(fila.get("IDA_VUELTA")));
            m.put("tieneTrafico",   bool1(fila.get("TIENE_TRAFICO")));
            m.put("totalParaderos", fila.get("TOTAL_PARADEROS") != null ? num(fila.get("TOTAL_PARADEROS")) : 0);
            return m;
        }).toList();
    }

    public Long crearRuta(Long idLinea, String idaVuelta) {
        if (!idaVuelta.equals("ida") && !idaVuelta.equals("vuelta"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idaVuelta debe ser 'ida' o 'vuelta'.");

        Map<String, Object> res = repo.crearRuta(idLinea, idaVuelta);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Línea no encontrada.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una ruta de " + idaVuelta + " para esta línea.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al crear la ruta.");

        return ((Number) res.get("P_ID_RUTA")).longValue();
    }

    public void eliminarRuta(Long idRuta) {
        Map<String, Object> res = repo.eliminarRuta(idRuta);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ruta no encontrada.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar la ruta.");
    }

    /* ════════════════════════ PARADEROS ════════════════════════ */

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listarParaderosRuta(Long idRuta) {
        Map<String, Object> res = repo.listarParaderosRuta(idRuta);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ruta no encontrada.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener los paraderos.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(this::mapearParadero).toList();
    }

    public Long agregarParaderoRuta(Long idRuta, String nombre, String direccion, Double latitud, Double longitud, Double km) {
        if (latitud == null || longitud == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe seleccionar una ubicación en el mapa.");

        Map<String, Object> res = repo.agregarParaderoRuta(idRuta, nombre, direccion, latitud, longitud, km);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ruta no encontrada.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al agregar el paradero.");

        return ((Number) res.get("P_ID_PARADERO")).longValue();
    }

    public void editarParaderoRuta(Long idRuta, Long idParadero, String nombre, String direccion,
                                    Double latitud, Double longitud, Double km) {
        if (latitud == null || longitud == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe seleccionar una ubicación en el mapa.");

        Map<String, Object> res = repo.editarParaderoRuta(idRuta, idParadero, nombre, direccion, latitud, longitud, km);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El paradero no pertenece a esta ruta.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al editar el paradero.");
    }

    public void eliminarParaderoRuta(Long idRuta, Long idParadero) {
        Map<String, Object> res = repo.eliminarParaderoRuta(idRuta, idParadero);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El paradero no pertenece a esta ruta.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar el paradero.");
    }

    // idsEnOrden: lista de id_paradero ya en el orden deseado (igual que queda el drag&drop del front)
    public void reordenarParaderosRuta(Long idRuta, List<Long> idsEnOrden) {
        if (idsEnOrden == null || idsEnOrden.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe enviar al menos un paradero.");

        String csv = idsEnOrden.stream().map(String::valueOf).collect(Collectors.joining(","));
        Map<String, Object> res = repo.reordenarParaderosRuta(idRuta, csv);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ruta no encontrada.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La cantidad de paraderos enviados no coincide con la ruta.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al reordenar los paraderos.");
    }

    /* ════════════════════════ HORARIOS ════════════════════════ */

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listarHorariosRuta(Long idRuta) {
        Map<String, Object> res = repo.listarHorariosRuta(idRuta);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ruta no encontrada.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener los horarios.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(this::mapearHorario).toList();
    }

    public Long asignarHorario(Long idRuta, boolean lunes, boolean martes, boolean miercoles, boolean jueves,
                                boolean viernes, boolean sabado, boolean domingo, String horaInicio, String horaFin) {
        validarHorario(lunes, martes, miercoles, jueves, viernes, sabado, domingo, horaInicio, horaFin);

        Map<String, Object> res = repo.asignarHorario(idRuta, lunes, martes, miercoles, jueves, viernes, sabado, domingo, horaInicio, horaFin);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ruta no encontrada.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tienes el máximo de 7 horarios para esta ruta.");
        if (resultado == 3) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe marcar al menos un día de operación.");
        if (resultado == 4) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de inicio debe ser menor a la hora fin.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al asignar el horario.");

        return ((Number) res.get("P_ID_HORARIO")).longValue();
    }

    public void editarHorario(Long idHorario, boolean lunes, boolean martes, boolean miercoles, boolean jueves,
                               boolean viernes, boolean sabado, boolean domingo, String horaInicio, String horaFin) {
        validarHorario(lunes, martes, miercoles, jueves, viernes, sabado, domingo, horaInicio, horaFin);

        Map<String, Object> res = repo.editarHorario(idHorario, lunes, martes, miercoles, jueves, viernes, sabado, domingo, horaInicio, horaFin);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Horario no encontrado.");
        if (resultado == 2) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe marcar al menos un día de operación.");
        if (resultado == 3) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de inicio debe ser menor a la hora fin.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al editar el horario.");
    }

    public void eliminarHorario(Long idHorario) {
        Map<String, Object> res = repo.eliminarHorario(idHorario);
        int resultado = num(res.get("P_RESULTADO"));

        if (resultado == 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Horario no encontrado.");
        if (resultado == 99) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar el horario.");
    }

    // Misma regla que el modal del front: al menos un día + horaInicio < horaFin
    private void validarHorario(boolean lunes, boolean martes, boolean miercoles, boolean jueves,
                                 boolean viernes, boolean sabado, boolean domingo, String horaInicio, String horaFin) {
        boolean hayDia = lunes || martes || miercoles || jueves || viernes || sabado || domingo;
        if (!hayDia)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe marcar al menos un día de operación.");
        if (horaInicio == null || horaFin == null || horaInicio.isBlank() || horaFin.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar hora de inicio y fin.");
        if (horaInicio.compareTo(horaFin) >= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de inicio debe ser menor a la hora fin.");
    }

    /* ── Helpers de mapeo ── */

    private Map<String, Object> mapearParadero(Map<String, Object> fila) {
        Map<String, Object> m = new HashMap<>();
        m.put("idParadero", fila.get("ID_PARADERO"));
        m.put("nombre",     str(fila.get("NOMBRE")));
        m.put("direccion",  str(fila.get("DIRECCION")));
        m.put("latitud",    fila.get("LATITUD")  != null ? ((Number) fila.get("LATITUD")).doubleValue()  : null);
        m.put("longitud",   fila.get("LONGITUD") != null ? ((Number) fila.get("LONGITUD")).doubleValue() : null);
        m.put("orden",      fila.get("ORDEN") != null ? num(fila.get("ORDEN")) : 0);
        m.put("km",         fila.get("KM")    != null ? ((Number) fila.get("KM")).doubleValue() : 0.0);
        return m;
    }

    private Map<String, Object> mapearHorario(Map<String, Object> fila) {
        Map<String, Object> m = new HashMap<>();
        m.put("idHorario",   fila.get("ID_HORARIO"));
        m.put("lunes",       bool1(fila.get("LUNES")));
        m.put("martes",      bool1(fila.get("MARTES")));
        m.put("miercoles",   bool1(fila.get("MIERCOLES")));
        m.put("jueves",      bool1(fila.get("JUEVES")));
        m.put("viernes",     bool1(fila.get("VIERNES")));
        m.put("sabado",      bool1(fila.get("SABADO")));
        m.put("domingo",     bool1(fila.get("DOMINGO")));
        m.put("horaInicio",  str(fila.get("HORA_INICIO")));
        m.put("horaFin",     str(fila.get("HORA_FIN")));
        return m;
    }

    private String str(Object val) { return val != null ? val.toString() : ""; }

    private int num(Object val) { return val != null ? ((Number) val).intValue() : 0; }

    private boolean bool1(Object val) { return val != null && ((Number) val).intValue() == 1; }
}