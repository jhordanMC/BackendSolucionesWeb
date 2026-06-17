package com.solwebp.upn.backend.service;

import com.solwebp.upn.backend.repository.TarjetaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class TarjetaService {

    private final TarjetaRepository tarjetaRepository;

    public TarjetaService(TarjetaRepository tarjetaRepository) {
        this.tarjetaRepository = tarjetaRepository;
    }

    // ── 1. Obtener tarjetas del usuario ──────────────────────────────
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> obtenerTarjetas(Long idUsuario) {
        Map<String, Object> res = tarjetaRepository.obtenerTarjetasUsuario(idUsuario);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener las tarjetas.");

        // P_CURSOR llega como List<Map<String,Object>> gracias al RowMapper interno de SimpleJdbcCall
        List<Map<String, Object>> filas = (List<Map<String, Object>>) res.get("P_CURSOR");
        if (filas == null) return List.of();

        return filas.stream().map(fila -> Map.<String, Object>of(
                "idTarjetaUsuario", fila.get("ID_TARJETA_USUARIO"),
                "codigoTarjeta",   str(fila.get("CODIGO_TARJETA")),
                "alias",           str(fila.get("ALIAS")),
                "tipoTarjeta",     str(fila.get("TIPO_TARJETA")),
                "saldo",           fila.get("SALDO") != null
                                       ? ((Number) fila.get("SALDO")).doubleValue()
                                       : 0.0,
                "estado",          fila.get("ESTADO") != null
                                       ? ((Number) fila.get("ESTADO")).intValue()
                                       : 1
        )).toList();
    }

    // ── 2. Agregar tarjeta ───────────────────────────────────────────
    public Map<String, Object> agregarTarjeta(Long idUsuario,
                                            String codigoTarjeta,
                                            String alias) {
        Map<String, Object> res = tarjetaRepository.agregarTarjeta(idUsuario, codigoTarjeta, alias);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o inactiva.");
        if (resultado == 2)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarjeta ya está vinculada a tu cuenta.");
        if (resultado == 3)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La tarjeta ya está registrada por otro usuario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al agregar la tarjeta.");

        return Map.of(
                "mensaje",          str(res.get("P_MENSAJE")),
                "idTarjetaUsuario", res.get("P_ID_TARJETA_USUARIO")
        );
    }

    // ── 3. Editar alias de tarjeta ───────────────────────────────────
    public void editarTarjeta(Long idTarjetaUsuario,
                               Long idUsuario,
                               String nuevoAlias) {
        Map<String, Object> res = tarjetaRepository.editarTarjeta(idTarjetaUsuario, idUsuario, nuevoAlias);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al editar la tarjeta.");
    }

    // ── 4. Eliminar tarjeta ──────────────────────────────────────────
    public void eliminarTarjeta(Long idTarjetaUsuario, Long idUsuario) {
        Map<String, Object> res = tarjetaRepository.eliminarTarjeta(idTarjetaUsuario, idUsuario);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al eliminar la tarjeta.");
    }

    // ── 5. Obtener saldo ─────────────────────────────────────────────
    public Map<String, Object> obtenerSaldo(Long idTarjetaUsuario, Long idUsuario) {
        Map<String, Object> res = tarjetaRepository.obtenerSaldo(idTarjetaUsuario, idUsuario);
        int resultado = ((Number) res.get("P_RESULTADO")).intValue();

        if (resultado == 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarjeta no encontrada o no pertenece al usuario.");
        if (resultado == 99)
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno al obtener el saldo.");

        return Map.of(
                "codigoTarjeta", str(res.get("P_CODIGO_TARJETA")),
                "saldo",         res.get("P_SALDO") != null
                                     ? ((Number) res.get("P_SALDO")).doubleValue()
                                     : 0.0
        );
    }

    // ── Helper ───────────────────────────────────────────────────────
    private String str(Object val) {
        return val != null ? val.toString() : "";
    }
}