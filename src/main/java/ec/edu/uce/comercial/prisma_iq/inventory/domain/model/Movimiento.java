package ec.edu.uce.comercial.prisma_iq.inventory.domain.model;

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
 * Entidad JPA de auditoría que registra cada entrada, venta, devolución o ajuste de stock.
 * Corresponde a la entidad 'Movimiento' del Modelo de Datos Compartido.
 */
@Entity
@Table(name = "movimientos")
public class Movimiento {

    // Identificador único UUID del movimiento (movementId)
    @Id
    @Column(name = "movi_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "movi_business_id", nullable = false)
    private UUID businessId;

    // Sucursal donde ocurrió el movimiento (branchId)
    @Column(name = "movi_branch_id", nullable = false)
    private UUID branchId;

    // Producto afectado (productId)
    @Column(name = "movi_product_id", nullable = false)
    private UUID productId;

    // Tipo de movimiento (ENTRADA, VENTA, DEVOLUCION, AJUSTE)
    @Enumerated(EnumType.STRING)
    @Column(name = "movi_tipo", nullable = false)
    private TipoMovimiento tipo;

    // Cantidad de unidades movidas (siempre positiva; el signo lo define el tipo)
    @Column(name = "movi_cantidad", nullable = false)
    private Integer cantidad;

    // Motivo o referencia opcional (ej. "Conteo inicial", "Factura proveedor #12")
    @Column(name = "movi_observacion")
    private String observacion;

    // Fecha y hora exacta del movimiento con zona horaria
    @Column(name = "movi_fecha", nullable = false)
    private OffsetDateTime fecha;

    @Override
    public String toString() {
        return "Movimiento [id=" + id + ", productId=" + productId + ", branchId=" + branchId
                + ", tipo=" + tipo + ", cantidad=" + cantidad + ", fecha=" + fecha + "]";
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

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public OffsetDateTime getFecha() {
        return fecha;
    }

    public void setFecha(OffsetDateTime fecha) {
        this.fecha = fecha;
    }
}
