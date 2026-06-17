package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.RecargaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class RecargaService {

    private final RecargaRepository recargaRepository;

    public RecargaService(RecargaRepository recargaRepository) {
        this.recargaRepository = recargaRepository;
    }

    // ── 1. Obtener tarjetas para selector de recargas ────────────────
    // resultado=1 → sin tarjetas → el guard de Angular bloquea /recargas
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerTarjetasParaRecarga(Long idUsuario) {
        Map<String, Object> res = recargaRepository.obtenerTarjetasParaRecarga(idUsuario);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no tiene tarjetas registradas.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las tarjetas.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> Map.<String, Object>of(
                "idTarjetaUsuario", fila.get("ID_TARJETA_USUARIO"),
                "alias",            str(fila.get("ALIAS")),
                "codigoTarjeta",    str(fila.get("CODIGO_TARJETA")),
                "tipoTarjeta",      str(fila.get("TIPO_TARJETA")),
                "saldo",            fila.get("SALDO") != null
                                        ? ((Number) fila.get("SALDO")).doubleValue()
                                        : 0.0
        )).toList();
    }

    // ── 2. Registrar recarga ─────────────────────────────────────────
    public Map<String, Object> registrarRecarga(Long idTarjetaUsuario,
                                                 Long idUsuario,
                                                 Long idMetodoPago,
                                                 Double monto,
                                                 String canal) {
        Map<String, Object> res = recargaRepository.registrarRecarga(
                idTarjetaUsuario, idUsuario, idMetodoPago, monto, canal);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,   "Tarjeta no encontrada o no pertenece al usuario.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,  "El monto debe ser mayor a cero.");
        if (resultado == 3)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,   "Método de pago no encontrado o inactivo.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al registrar la recarga.");

        return Map.of(
                "mensaje",    str(res.get("P_MENSAJE")),
                "idRecarga",  res.get("P_ID_RECARGA"),
                "saldoNuevo", res.get("P_SALDO_NUEVO") != null
                                  ? ((Number) res.get("P_SALDO_NUEVO")).doubleValue()
                                  : 0.0
        );
    }

    // ── 3. Obtener historial de recargas ─────────────────────────────
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerHistorialRecargas(Long idTarjetaUsuario,
                                                               Long idUsuario) {
        Map<String, Object> res = recargaRepository.obtenerHistorialRecargas(
                idTarjetaUsuario, idUsuario);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el historial.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> Map.<String, Object>of(
                "idRecarga",     fila.get("ID_RECARGA"),
                "monto",         fila.get("MONTO") != null
                                     ? ((Number) fila.get("MONTO")).doubleValue()
                                     : 0.0,
                "fechaRecarga",  str(fila.get("FECHA_RECARGA")),
                "canal",         str(fila.get("CANAL")),
                "metodoPago",    str(fila.get("METODO_PAGO")),
                "metodoImagen",  str(fila.get("METODO_IMAGEN"))
        )).toList();
    }

    // ── Helper ───────────────────────────────────────────────────────
    private String str(Object val) {
        return val != null ? val.toString() : "";
    }
    // ── 4. Obtener métodos de pago activos ───────────────────────────
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerMetodosPago() {
        Map<String, Object> res = recargaRepository.obtenerMetodosPago();
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener los métodos de pago.");

        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> Map.<String, Object>of(
                "idMetodoPago", fila.get("ID_METODO_PAGO"),
                "nombre",       str(fila.get("NOMBRE")),
                "descripcion",  str(fila.get("DESCRIPCION")),
                "imagenUrl",    str(fila.get("IMAGEN_URL"))
        )).toList();
    }
}