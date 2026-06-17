package com.solwebp.upn.backend.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name = "RECARGA")
public class Recarga {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RECARGA")
    private Long idRecarga;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_TARJETA", nullable = false)
    private Tarjeta tarjeta;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_METODO_PAGO")
    private Metodopago metodoPago;
 
    @Column(name = "MONTO", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;
 
    @Column(name = "FECHA_RECARGA", updatable = false)
    private LocalDateTime fechaRecarga;
 
    @Column(name = "CANAL", length = 100)
    private String canal;
 
    @Column(name = "ESTADO", nullable = false)
    private Integer estado = 1;
 
    @PrePersist
    public void prePersist() {
        this.fechaRecarga = LocalDateTime.now();
        if (this.estado == null) this.estado = 1;
    }
 
    // ── Getters / Setters ──────────────────────────────────
 
    public Long getIdRecarga()                     { return idRecarga; }
 
    public Tarjeta getTarjeta()                    { return tarjeta; }
    public void    setTarjeta(Tarjeta v)           { this.tarjeta = v; }
 
    public Metodopago getMetodoPago()              { return metodoPago; }
    public void       setMetodoPago(Metodopago v)  { this.metodoPago = v; }
 
    public BigDecimal getMonto()                   { return monto; }
    public void       setMonto(BigDecimal v)       { this.monto = v; }
 
    public LocalDateTime getFechaRecarga()         { return fechaRecarga; }
 
    public String getCanal()                       { return canal; }
    public void   setCanal(String v)               { this.canal = v; }
 
    public Integer getEstado()                     { return estado; }
    public void    setEstado(Integer v)            { this.estado = v; }

}
