package ec.edu.uce.comercial.prisma_iq.sales.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entidad JPA que almacena cada línea o producto vendido dentro de una venta.
 * Constituye el dataset histórico principal para entrenar el predictor de demanda.
 */
@Entity
@Table(name = "detalles_venta")
public class DetalleVenta {

    @Id
    @Column(name = "deve_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Relación con la cabecera de venta (saleId)
    @Column(name = "deve_sale_id", nullable = false)
    private UUID saleId;

    // Producto vendido (productId)
    @Column(name = "deve_product_id", nullable = false)
    private UUID productId;

    // Cantidad de unidades vendidas
    @Column(name = "deve_cantidad", nullable = false)
    private Integer cantidad;

    // Precio unitario cobrado al momento de la venta en USD
    @Column(name = "deve_precio_unitario", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    @Override
    public String toString() {
        return "DetalleVenta [id=" + id + ", saleId=" + saleId + ", productId=" + productId
                + ", cantidad=" + cantidad + ", precioUnitario=" + precioUnitario + "]";
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSaleId() {
        return saleId;
    }

    public void setSaleId(UUID saleId) {
        this.saleId = saleId;
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}