package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.VerbusesRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class VerbusesService {

    private final VerbusesRepository verbusesRepository;

    public VerbusesService(VerbusesRepository verbusesRepository) {
        this.verbusesRepository = verbusesRepository;
    }

    // ── 1. Obtener todas las líneas ──────────────────────────────────
    // resultado=1 → sin líneas disponibles
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerLineas() {
        Map<String, Object> res = verbusesRepository.obtenerLineas();
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay líneas disponibles.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las líneas.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> Map.<String, Object>of(
                "idLinea",        fila.get("ID_LINEA"),
                "nombreLinea",    str(fila.get("NOMBRE_LINEA")),
                "empresa",        str(fila.get("EMPRESA")),
                "totalParaderos", fila.get("TOTAL_PARADEROS") != null
                                      ? ((Number) fila.get("TOTAL_PARADEROS")).intValue()
                                      : 0,
                "horaInicio",     str(fila.get("HORA_INICIO")),
                "horaFin",        str(fila.get("HORA_FIN")),
                "diasOperacion",  Map.of(
                        "lunes",     num1(fila.get("LUNES")),
                        "martes",    num1(fila.get("MARTES")),
                        "miercoles", num1(fila.get("MIERCOLES")),
                        "jueves",    num1(fila.get("JUEVES")),
                        "viernes",   num1(fila.get("VIERNES")),
                        "sabado",    num1(fila.get("SABADO")),
                        "domingo",   num1(fila.get("DOMINGO"))
                )
        )).toList();
    }

    // ── 2. Obtener paraderos de una ruta (ida o vuelta) ──────────────
    // resultado=1 → línea no encontrada
    // resultado=2 → sin paraderos para esa ruta
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerParaderosRuta(Long idLinea, String idaVuelta) {
        if (!idaVuelta.equals("ida") && !idaVuelta.equals("vuelta"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El parámetro idaVuelta debe ser 'ida' o 'vuelta'.");

        Map<String, Object> res = verbusesRepository.obtenerParaderosRuta(idLinea, idaVuelta);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Línea no encontrada.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No hay paraderos registrados para esta ruta.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error interno al obtener los paraderos.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("idParadero", fila.get("ID_PARADERO"));
            m.put("nombre",     str(fila.get("NOMBRE")));
            m.put("direccion",  str(fila.get("DIRECCION")));
            m.put("latitud",    fila.get("LATITUD")  != null ? ((Number) fila.get("LATITUD")).doubleValue()  : null);
            m.put("longitud",   fila.get("LONGITUD") != null ? ((Number) fila.get("LONGITUD")).doubleValue() : null);
            m.put("orden",      fila.get("ORDEN")    != null ? ((Number) fila.get("ORDEN")).intValue() : 0);
            return m;
        }).toList();
    }

    // ── 3. Obtener buses activos de una línea ────────────────────────
    // resultado=1 → línea no encontrada
    // resultado=2 → sin buses activos
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerBusesLinea(Long idLinea) {
        Map<String, Object> res = verbusesRepository.obtenerBusesLinea(idLinea);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Línea no encontrada.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No hay buses activos en esta línea.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error interno al obtener los buses.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("idBus",       fila.get("ID_BUS"));
            m.put("placa",       str(fila.get("PLACA")));
            m.put("capacidad",   fila.get("CAPACIDAD") != null ? ((Number) fila.get("CAPACIDAD")).intValue() : 0);
            m.put("estado",      num1(fila.get("ESTADO")));
            m.put("conductor",   str(fila.get("CONDUCTOR")));
            m.put("turno",       str(fila.get("TURNO")));
            m.put("turnoInicio", str(fila.get("TURNO_INICIO")));
            m.put("turnoFin",    str(fila.get("TURNO_FIN")));
            return m;
        }).toList();
    }

    // ── Helpers ──────────────────────────────────────────────────────
    private String str(Object val) {
        return val != null ? val.toString() : "";
    }

    private boolean num1(Object val) {
        return val != null && ((Number) val).intValue() == 1;
    }
}