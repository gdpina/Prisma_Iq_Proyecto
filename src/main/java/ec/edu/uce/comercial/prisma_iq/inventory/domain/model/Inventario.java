package ec.edu.uce.comercial.prisma_iq.inventory.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA que almacena las existencias actuales de un producto en una sucursal específica.
 * Corresponde a la entidad 'Inventario' del Modelo de Datos Compartido.
 */
@Entity
@Table(name = "inventarios")
public class Inventario {

    // Identificador único del registro de inventario
    @Id
    @Column(name = "inve_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Negocio propietario (aislamiento multi-empresa)
    @Column(name = "inve_business_id", nullable = false)
    private UUID businessId;

    // Sucursal donde se encuentra físicamente el stock (branchId)
    @Column(name = "inve_branch_id", nullable = false)
    private UUID branchId;

    // Producto asociado (productId)
    @Column(name = "inve_product_id", nullable = false)
    private UUID productId;

    // Cantidad física disponible actualmente en la sucursal
    @Column(name = "inve_stock_actual", nullable = false)
    private Integer stockActual;

    // Umbral mínimo de seguridad para alertas de reposición y cálculo de IA
    @Column(name = "inve_stock_minimo", nullable = false)
    private Integer stockMinimo;

    // Fecha y hora de la última actualización de existencias (updatedAt)
    @Column(name = "inve_updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Override
    public String toString() {
        return "Inventario [id=" + id + ", branchId=" + branchId + ", productId=" + productId
                + ", stockActual=" + stockActual + ", stockMinimo=" + stockMinimo + "]";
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

    public Integer getStockActual() {
        return stockActual;
    }

    public void setStockActual(Integer stockActual) {
        this.stockActual = stockActual;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}