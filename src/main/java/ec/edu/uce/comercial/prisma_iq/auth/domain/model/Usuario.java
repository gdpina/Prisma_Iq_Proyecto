package ec.edu.uce.comercial.prisma_iq.auth.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA que representa a un usuario del sistema en la tabla 'usuarios'.
 * Incluye businessId y branchId para aislar la información de cada negocio y sucursal.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    // Identificador único UUID generado automáticamente para evitar colisiones
    @Id
    @Column(name = "usua_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Nombre de usuario único para iniciar sesión
    @Column(name = "usua_username", nullable = false, unique = true)
    private String username;

    // Contraseña encriptada con BCrypt (nunca se guarda en texto plano)
    @Column(name = "usua_password_hash", nullable = false)
    private String passwordHash;

    // Rol asignado que determina los permisos en la API y la PWA
    @Enumerated(EnumType.STRING)
    @Column(name = "usua_rol", nullable = false)
    private Rol rol;

    // ID del negocio al que pertenece el usuario (aislamiento multi-negocio)
    @Column(name = "usua_business_id", nullable = false)
    private UUID businessId;

    // ID de la sucursal específica asignada (opcional para propietarios globales)
    @Column(name = "usua_branch_id")
    private UUID branchId;

    // Indica si la cuenta está habilitada para operar
    @Column(name = "usua_activo", nullable = false)
    private Boolean activo = true;

    // Fecha y hora de creación con zona horaria de Ecuador
    @Column(name = "usua_fecha_registro")
    private OffsetDateTime fechaRegistro;

    @Override
    public String toString() {
        return "Usuario [id=" + id + ", username=" + username + ", rol=" + rol
                + ", businessId=" + businessId + ", branchId=" + branchId + ", activo=" + activo + "]";
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public UUID getBusinessId() {
        return businessId;
    }

    public void setBusinessId(UUID businessId) {
        this.businessId = businessId;
    }

    public UUID getBranchId() {
        return branchId;
    }

    public void setBranchId(UUID branchId) {
        this.branchId = branchId;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public OffsetDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(OffsetDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}