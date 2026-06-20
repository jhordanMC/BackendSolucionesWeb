package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.AuditoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    // ── Listar auditorías paginadas ───────────────────────────────────────────
    // Retorna { data: [...], totalRegistros: N } para alimentar la tabla del admin
    @SuppressWarnings("unchecked")
    public Map<String, Object> listarAuditorias(String tabla,
                                                  Date fechaIni,
                                                  Date fechaFin,
                                                  String usuario,
                                                  int pagina,
                                                  int tamPagina) {

        Map<String, Object> res = auditoriaRepository.listarAuditorias(
                tabla, fechaIni, fechaFin, usuario, pagina, tamPagina);

        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 99)
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error interno al listar auditorías: " + str(res.get("P_MENSAJE")));

        long totalRegistros = res.get("P_TOTAL_REGISTROS") != null
                ? ((Number) res.get("P_TOTAL_REGISTROS")).longValue()
                : 0L;

        List<Map<String, Object>> filas =
                (List<Map<String, Object>>) res.get("P_CURSOR");

        List<Map<String, Object>> data = filas == null
                ? List.of()
                : filas.stream().map(fila -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id",                  fila.get("ID"));
                    item.put("usuario",              str(fila.get("USUARIO")));
                    item.put("correo",               str(fila.get("CORREO")));
                    item.put("rol",                  str(fila.get("ROL")));
                    item.put("tablaAfectada",        str(fila.get("TABLA_AFECTADA")));
                    item.put("operacion",            str(fila.get("OPERACION")));
                    item.put("idRegistro",           fila.get("ID_REGISTRO"));
                    item.put("accion",               str(fila.get("ACCION")));
                    item.put("valorAnterior",        str(fila.get("VALOR_ANTERIOR")));
                    item.put("valorNuevo",           str(fila.get("VALOR_NUEVO")));
                    item.put("fechaDeModificacion",  str(fila.get("FECHA_DE_MODIFICACION")));
                    return item;
                }).toList();

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("data",             data);
        respuesta.put("totalRegistros",   totalRegistros);
        respuesta.put("pagina",           pagina);
        respuesta.put("tamPagina",        tamPagina);
        respuesta.put("totalPaginas",
                tamPagina > 0 ? (int) Math.ceil((double) totalRegistros / tamPagina) : 0);

        return respuesta;
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    private String str(Object val) {
        return val != null ? val.toString() : "";
    }
}