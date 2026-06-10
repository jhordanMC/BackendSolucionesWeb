package com.solwebp.upn.backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "USUARIO",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_usuario_correo",    columnNames = "CORREO_ELECTRONICO"),
        @UniqueConstraint(name = "uk_usuario_documento", columnNames = {"TIPO_DOCUMENTO", "NRO_DOCUMENTO"})
    }
)
public class Usuario {

    // ============================================
    // IDENTIDAD
    // ============================================

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_usuario")
    @SequenceGenerator(name = "seq_usuario", sequenceName = "seq_usuario", allocationSize = 1)
    @Column(name = "ID_USUARIO")
    private Long idUsuario;

    // Relación con Rol — se carga solo cuando se necesita (LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ROL", nullable = false)
    private Rol rol;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
    @Column(name = "NOMBRES", nullable = false, length = 150)
    private String nombres;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 150, message = "El apellido debe tener entre 2 y 150 caracteres")
    @Column(name = "APELLIDOS", nullable = false, length = 150)
    private String apellidos;

    // ============================================
    // DOCUMENTO DE IDENTIDAD
    // ============================================

    @NotBlank(message = "El tipo de documento es obligatorio")
    @Pattern(
        regexp = "^(DNI|CE|Pasaporte)$",
        message = "El tipo de documento debe ser DNI, CE o Pasaporte"
    )
    @Column(name = "TIPO_DOCUMENTO", nullable = false, length = 50)
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 6, max = 30, message = "El número de documento debe tener entre 6 y 30 caracteres")
    @Column(name = "NRO_DOCUMENTO", nullable = false, length = 30)
    private String nroDocumento;

    // ============================================
    // CONTACTO
    // ============================================

    @NotBlank(message = "El correo es obligatorio")
    @Column(name = "CORREO_ELECTRONICO", nullable = false, length = 200)
    private String correoElectronico;

    @Pattern(
        regexp = "^[0-9]{9}$",
        message = "El teléfono debe tener exactamente 9 dígitos"
    )
    @Column(name = "TELEFONO", length = 20)
    private String telefono;

    // ============================================
    // SEGURIDAD
    // ============================================

    @NotBlank(message = "La contraseña es obligatoria")
    @Column(name = "CONTRASENA", nullable = false, length = 255)
    private String contrasena;

    @Column(name = "AUTH_PROVIDER", length = 50)
    private String authProvider;

    @Column(name = "PROVIDER_ID", length = 200)
    private String providerId;

    // ============================================
    // AUDITORÍA
    // ============================================

    @Column(name = "FECHA_REGISTRO", updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "ESTADO", nullable = false)
    private Integer estado = 1;

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
        if (this.estado == null) this.estado = 1;
    }

    // ============================================
    // GETTERS Y SETTERS
    // ============================================

    public Long getIdUsuario() { return idUsuario; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) { this.nroDocumento = nroDocumento; }

    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getAuthProvider() { return authProvider; }
    public void setAuthProvider(String authProvider) { this.authProvider = authProvider; }

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }

    public Integer getEstado() { return estado; }
    public void setEstado(Integer estado) { this.estado = estado; }
}