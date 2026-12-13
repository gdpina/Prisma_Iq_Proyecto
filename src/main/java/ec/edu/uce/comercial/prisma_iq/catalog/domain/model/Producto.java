package ec.edu.uce.comercial.prisma_iq.catalog.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA que representa un producto comercializable en la tabla 'productos'.
 * Cumple con los criterios del Plan Técnico: UUID para evitar colisiones offline
 * y BigDecimal para importes exactos en USD.
 */
@Entity
@Table(name = "productos")
public class Producto {

    // Identificador único UUID del producto (productId en los contratos JSON)
    @Id
    @Column(name = "prod_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Negocio al que pertenece este producto (aislamiento de datos)
    @Column(name = "prod_business_id", nullable = false)
    private UUID businessId;

    // Código interno o código de barras del producto
    @Column(name = "prod_sku", nullable = false)
    private String sku;

    // Nombre comercial del producto
    @Column(name = "prod_nombre", nullable = false)
    private String nombre;

    // Categoría o línea del producto (ej. "Iluminación", "Audio", "Frenos")
    @Column(name = "prod_categoria")
    private String categoria;

    // Descripción detallada para el catálogo y el asesor IA
    @Column(name = "prod_descripcion", columnDefinition = "TEXT")
    private String descripcion;

    // Precio de venta al público en USD (exacto con 2 decimales)
    @Column(name = "prod_precio_venta", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioVenta;

    // Costo unitario de compra en USD (para calcular márgenes y ganancias)
    @Column(name = "prod_costo_unitario", precision = 12, scale = 2)
    private BigDecimal costoUnitario;

    // Unidad explícita de medida (ej. "UNIDAD", "PAR", "KIT", "LITRO")
    @Column(name = "prod_unidad_medida", nullable = false)
    private String unidadMedida;

    // Especificaciones técnicas o de compatibilidad (ej. "Voltaje: 12V, Conector: H4")
    @Column(name = "prod_caracteristicas", columnDefinition = "TEXT")
    private String caracteristicas;

    @Column(name = "prod_activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "prod_fecha_registro")
    private OffsetDateTime fechaRegistro;

    @Override
    public String toString() {
        return "Producto [id=" + id + ", sku=" + sku + ", nombre=" + nombre + ", categoria=" + categoria
                + ", precioVenta=" + precioVenta + ", unidadMedida=" + unidadMedida + "]";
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

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(BigDecimal costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public String getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(String caracteristicas) {
        this.caracteristicas = caracteristicas;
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
