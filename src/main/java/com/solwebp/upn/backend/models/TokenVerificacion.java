package com.solwebp.upn.backend.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TOKEN_VERIFICACION")
public class TokenVerificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_token_veri")
    @SequenceGenerator(name = "seq_token_veri", sequenceName = "seq_token_veri", allocationSize = 1)
    @Column(name = "ID_TOKEN_VERI")
    private Long idTokenVeri;

    // FK a Usuario — consistente con TokenRecuperacion
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    @Column(name = "CODIGO", nullable = false, length = 6)
    private String codigo;

    @Column(name = "EXPIRACION", nullable = false)
    private LocalDateTime expiracion;

    @Column(name = "USADO", nullable = false)
    private boolean usado = false;

    // ============================================
    // GETTERS Y SETTERS
    // ============================================

    public Long getIdTokenVeri() { return idTokenVeri; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public LocalDateTime getExpiracion() { return expiracion; }
    public void setExpiracion(LocalDateTime expiracion) { this.expiracion = expiracion; }

    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}