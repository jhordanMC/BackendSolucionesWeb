package com.solwebp.upn.backend.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TOKEN_RECUPERACION")
public class TokenRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_token_recu")
    @SequenceGenerator(name = "seq_token_recu", sequenceName = "seq_token_recu", allocationSize = 1)
    @Column(name = "ID_TOKEN_RECU")
    private Long idTokenRecu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    // Alineado con la BD: columna se llama CODIGO
    @Column(name = "CODIGO", nullable = false, length = 255)
    private String codigo;

    @Column(name = "EXPIRACION", nullable = false)
    private LocalDateTime expiracion;

    @Column(name = "USADO", nullable = false)
    private boolean usado = false;

    // ============================================
    // GETTERS Y SETTERS
    // ============================================

    public Long getIdTokenRecu() { return idTokenRecu; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public LocalDateTime getExpiracion() { return expiracion; }
    public void setExpiracion(LocalDateTime expiracion) { this.expiracion = expiracion; }

    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}