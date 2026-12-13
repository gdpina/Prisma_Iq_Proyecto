package ec.edu.uce.comercial.prisma_iq.business.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA que representa un punto de venta o sucursal en la tabla 'sucursales'.
 * Permite escalar a múltiples locales manteniendo separado su inventario y caja.
 */
@Entity
@Table(name = "sucursales")
public class Sucursal {

    // Identificador único UUID de la sucursal (branchId en los contratos JSON)
    @Id
    @Column(name = "sucu_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Relación con el negocio propietario
    @Column(name = "sucu_business_id", nullable = false)
    private UUID businessId;

    // Nombre de la sucursal (ej. "Matriz Quito Norte")
    @Column(name = "sucu_nombre", nullable = false)
    private String nombre;

    // Dirección o referencia geográfica de la sucursal
    @Column(name = "sucu_ubicacion", nullable = false)
    private String ubicacion;

    @Column(name = "sucu_activa", nullable = false)
    private Boolean activa = true;

    @Column(name = "sucu_fecha_registro")
    private OffsetDateTime fechaRegistro;

    @Override
    public String toString() {
        return "Sucursal [id=" + id + ", businessId=" + businessId + ", nombre=" + nombre
                + ", ubicacion=" + ubicacion + ", activa=" + activa + "]";
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getBusinessId() {
        return businessId;
    }

    public void setBusinessId(UUID businessId) {
        this.businessId = businessId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public OffsetDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(OffsetDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}