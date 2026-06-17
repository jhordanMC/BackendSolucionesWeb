package com.solwebp.upn.backend.models;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "TARJETA_USUARIO")
public class TarjetaUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_TARJETA_USUARIO")
    private Long idTarjetaUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_TARJETA", nullable = false)
    private Tarjeta tarjeta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    @Column(name = "ALIAS", length = 100)
    private String alias;

    @Column(name = "FECHA_ASIGNACION", updatable = false)
    private LocalDate fechaAsignacion;

    @Column(name = "FECHA_FIN")
    private LocalDate fechaFin;

    @Column(name = "ESTADO", nullable = false)
    private Integer estado = 1;

    @PrePersist
    public void prePersist() {
        this.fechaAsignacion = LocalDate.now();
        if (this.estado == null) this.estado = 1;
    }

    // ── Getters / Setters ──────────────────────────────────

    public Long getIdTarjetaUsuario()                { return idTarjetaUsuario; }

    public Tarjeta getTarjeta()                      { return tarjeta; }
    public void    setTarjeta(Tarjeta v)             { this.tarjeta = v; }

    public Usuario getUsuario()                      { return usuario; }
    public void    setUsuario(Usuario v)             { this.usuario = v; }

    public String getAlias()                         { return alias; }
    public void   setAlias(String v)                 { this.alias = v; }

    public LocalDate getFechaAsignacion()            { return fechaAsignacion; }

    public LocalDate getFechaFin()                   { return fechaFin; }
    public void      setFechaFin(LocalDate v)        { this.fechaFin = v; }

    public Integer getEstado()                       { return estado; }
    public void    setEstado(Integer v)              { this.estado = v; }
}