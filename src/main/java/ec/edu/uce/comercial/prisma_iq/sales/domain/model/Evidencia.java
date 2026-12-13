package ec.edu.uce.comercial.prisma_iq.sales.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA para el registro de evidencias comerciales (comprobantes de transferencia,
 * notas de entrega, fotos de respaldo o justificativos de anulación/ajuste).
 */
@Entity
@Table(name = "evidencias")
public class Evidencia {

    @Id
    @Column(name = "evid_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "evid_business_id", nullable = false)
    private UUID businessId;

    // ID de la venta o movimiento al que respalda esta evidencia
    @Column(name = "evid_referencia_id", nullable = false)
    private UUID referenciaId;

    // Tipo de evidencia (ej. "COMPROBANTE_PAGO", "NOTA_ENTREGA", "JUSTIFICATIVO_ANULACION")
    @Column(name = "evid_tipo", nullable = false)
    private String tipo;

    // Descripción o número de referencia del respaldo
    @Column(name = "evid_descripcion", columnDefinition = "TEXT")
    private String descripcion;

    // Ruta, URL o identificador del archivo adjunto si aplica
    @Column(name = "evid_archivo_url")
    private String archivoUrl;

    @Column(name = "evid_fecha_registro", nullable = false)
    private OffsetDateTime fechaRegistro;

    @Override
    public String toString() {
        return "Evidencia [id=" + id + ", referenciaId=" + referenciaId + ", tipo=" + tipo + "]";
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

    public UUID getReferenciaId() {
        return referenciaId;
    }

    public void setReferenciaId(UUID referenciaId) {
        this.referenciaId = referenciaId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getArchivoUrl() {
        return archivoUrl;
    }

    public void setArchivoUrl(String archivoUrl) {
        this.archivoUrl = archivoUrl;
    }

    public OffsetDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(OffsetDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}