package com.solwebp.upn.backend.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "TARJETA",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_tarjeta_codigo", columnNames = "CODIGO_TARJETA")
    }
)
public class Tarjeta {

    // GENERATED ALWAYS AS IDENTITY → GenerationType.IDENTITY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_TARJETA")
    private Long idTarjeta;

    @Column(name = "CODIGO_TARJETA", nullable = false, unique = true, length = 100)
    private String codigoTarjeta;

    @Column(name = "SALDO", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Column(name = "TIPO_TARJETA", length = 50)
    private String tipoTarjeta;

    @Column(name = "ESTADO", nullable = false)
    private Integer estado = 1;

    // La tabla usa DATE (no TIMESTAMP) → LocalDate
    @Column(name = "FECHA_EMISION", updatable = false)
    private LocalDate fechaEmision;

    @PrePersist
    public void prePersist() {
        this.fechaEmision = LocalDate.now();
        if (this.saldo  == null) this.saldo  = BigDecimal.ZERO;
        if (this.estado == null) this.estado = 1;
    }

    // ── Getters / Setters ──────────────────────────────────

    public Long getIdTarjeta()                        { return idTarjeta; }

    public String getCodigoTarjeta()                  { return codigoTarjeta; }
    public void   setCodigoTarjeta(String v)          { this.codigoTarjeta = v; }

    public BigDecimal getSaldo()                      { return saldo; }
    public void       setSaldo(BigDecimal v)          { this.saldo = v; }

    public String getTipoTarjeta()                    { return tipoTarjeta; }
    public void   setTipoTarjeta(String v)            { this.tipoTarjeta = v; }

    public Integer getEstado()                        { return estado; }
    public void    setEstado(Integer v)               { this.estado = v; }

    public LocalDate getFechaEmision()                { return fechaEmision; }
}