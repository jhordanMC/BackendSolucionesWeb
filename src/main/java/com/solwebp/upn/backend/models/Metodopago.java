package com.solwebp.upn.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.*;
@Entity
@Table(name = "METODO_PAGO")
public class Metodopago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_METODO_PAGO")
    private Long idMetodoPago;
 
    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;
 
    @Column(name = "DESCRIPCION", length = 255)
    private String descripcion;
 
    @Column(name = "IMAGEN_URL", length = 500)
    private String imagenUrl;
 
    @Column(name = "ESTADO", nullable = false)
    private Integer estado = 1;
 
    @PrePersist
    public void prePersist() {
        if (this.estado == null) this.estado = 1;
    }
 
    // ── Getters / Setters ──────────────────────────────────
 
    public Long getIdMetodoPago()                  { return idMetodoPago; }
 
    public String getNombre()                      { return nombre; }
    public void   setNombre(String v)              { this.nombre = v; }
 
    public String getDescripcion()                 { return descripcion; }
    public void   setDescripcion(String v)         { this.descripcion = v; }
 
    public String getImagenUrl()                   { return imagenUrl; }
    public void   setImagenUrl(String v)           { this.imagenUrl = v; }
 
    public Integer getEstado()                     { return estado; }
    public void    setEstado(Integer v)            { this.estado = v; }

}
