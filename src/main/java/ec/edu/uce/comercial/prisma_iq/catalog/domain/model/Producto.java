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
 * Entidad JPA que representa un artículo comercializable en la tabla 'productos'.
 * Mapea las columnas maestras del catálogo y especificaciones para el Asesor IA.
 */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(name = "prod_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "prod_business_id", nullable = false)
    private UUID businessId;

    // Código único interno o de fábrica (columna CÓDIGO)
    @Column(name = "prod_codigo", nullable = false)
    private String codigo;

    @Column(name = "prod_nombre", nullable = false)
    private String nombre;

    @Column(name = "prod_categoria")
    private String categoria;

    @Column(name = "prod_descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "prod_marca")
    private String marca;

    @Column(name = "prod_modelo_variante")
    private String modeloVariante;

    @Column(name = "prod_caracteristicas", columnDefinition = "TEXT")
    private String caracteristicas;

    @Column(name = "prod_unidad_medida", nullable = false)
    private String unidadMedida;

    @Column(name = "prod_costo_unitario", precision = 12, scale = 2)
    private BigDecimal costoUnitario;

    @Column(name = "prod_precio_venta", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioVenta;

    @Column(name = "prod_activo", nullable = false)
    private boolean activo = true;

    @Column(name = "prod_fecha_registro")
    private OffsetDateTime fechaRegistro;

    @Override
    public String toString() {
        return "Producto [id=" + id + ", codigo=" + codigo + ", nombre=" + nombre
                + ", marca=" + marca + ", precioVenta=" + precioVenta + ", activo=" + activo + "]";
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

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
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

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModeloVariante() {
        return modeloVariante;
    }

    public void setModeloVariante(String modeloVariante) {
        this.modeloVariante = modeloVariante;
    }

    public String getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(String caracteristicas) {
        this.caracteristicas = caracteristicas;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(BigDecimal costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public OffsetDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(OffsetDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}