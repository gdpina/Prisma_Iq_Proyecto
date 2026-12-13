package ec.edu.uce.comercial.prisma_iq.sales.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA que representa la cabecera de una operación comercial en la tabla 'ventas'.
 * No usa @GeneratedValue porque el UUID puede venir generado desde IndexedDB (PWA offline)
 * o asignarse en el servicio si la venta se hizo en línea.
 */
@Entity
@Table(name = "ventas")
public class Venta {

    // Identificador único UUID de la venta (saleId en contratos JSON e IndexedDB)
    @Id
    @Column(name = "vent_id")
    private UUID id;

    // Negocio al que pertenece la venta
    @Column(name = "vent_business_id", nullable = false)
    private UUID businessId;

    // Sucursal o caja donde se realizó la venta
    @Column(name = "vent_branch_id", nullable = false)
    private UUID branchId;

    // Fecha y hora exacta de la venta con zona horaria (America/Guayaquil)
    @Column(name = "vent_fecha_hora", nullable = false)
    private OffsetDateTime fechaHora;

    // Estado de la venta (COMPLETADA o ANULADA)
    @Enumerated(EnumType.STRING)
    @Column(name = "vent_estado", nullable = false)
    private EstadoVenta estado;

    // Monto total de la venta en USD
    @Column(name = "vent_total", precision = 12, scale = 2, nullable = false)
    private BigDecimal total;

    // Indica si esta venta fue creada sin internet y sincronizada después
    @Column(name = "vent_origen_offline", nullable = false)
    private Boolean origenOffline = false;

    @Override
    public String toString() {
        return "Venta [id=" + id + ", branchId=" + branchId + ", fechaHora=" + fechaHora
                + ", estado=" + estado + ", total=" + total + "]";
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

    public UUID getBranchId() {
        return branchId;
    }

    public void setBranchId(UUID branchId) {
        this.branchId = branchId;
    }

    public OffsetDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(OffsetDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoVenta estado) {
        this.estado = estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Boolean getOrigenOffline() {
        return origenOffline;
    }

    public void setOrigenOffline(Boolean origenOffline) {
        this.origenOffline = origenOffline;
    }
}