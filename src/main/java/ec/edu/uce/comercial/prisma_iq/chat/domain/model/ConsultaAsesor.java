package ec.edu.uce.comercial.prisma_iq.chat.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entidad JPA que guarda el historial de consultas al Asesor IA (tabla 'consultas_asesor').
 * Permite auditar recomendaciones y detectar demanda insatisfecha (productos pedidos sin stock).
 */
@Entity
@Table(name = "consultas_asesor")
public class ConsultaAsesor {

    // Identificador único de la conversación (conversationId en los contratos JSON)
    @Id
    @Column(name = "coas_id")
    private UUID id;

    @Column(name = "coas_business_id", nullable = false)
    private UUID businessId;

    @Column(name = "coas_branch_id", nullable = false)
    private UUID branchId;

    // Canal de origen: "staff" (vendedor/propietario) o "public" (cliente)
    @Column(name = "coas_canal", nullable = false)
    private String canal;

    // Pregunta o necesidad escrita por el usuario
    @Column(name = "coas_consulta", columnDefinition = "TEXT", nullable = false)
    private String consulta;

    // Respuesta devuelta por el Asesor IA
    @Column(name = "coas_respuesta", columnDefinition = "TEXT")
    private String respuesta;

    // IDs o nombres de los productos recomendados
    @Column(name = "coas_productos_recomendados", columnDefinition = "TEXT")
    private String productosRecomendados;

    // Fuentes o reglas usadas por la IA para justificar la recomendación
    @Column(name = "coas_fuentes", columnDefinition = "TEXT")
    private String fuentes;

    // Marca si hubo evidencia insuficiente o falta de producto (demanda insatisfecha)
    @Column(name = "coas_demanda_insatisfecha", nullable = false)
    private Boolean demandaInsatisfecha = false;

    @Column(name = "coas_fecha", nullable = false)
    private OffsetDateTime fecha;

    @Override
    public String toString() {
        return "ConsultaAsesor [id=" + id + ", canal=" + canal + ", demandaInsatisfecha=" + demandaInsatisfecha + "]";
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

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    public String getConsulta() {
        return consulta;
    }

    public void setConsulta(String consulta) {
        this.consulta = consulta;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    public String getProductosRecomendados() {
        return productosRecomendados;
    }

    public void setProductosRecomendados(String productosRecomendados) {
        this.productosRecomendados = productosRecomendados;
    }

    public String getFuentes() {
        return fuentes;
    }

    public void setFuentes(String fuentes) {
        this.fuentes = fuentes;
    }

    public Boolean getDemandaInsatisfecha() {
        return demandaInsatisfecha;
    }

    public void setDemandaInsatisfecha(Boolean demandaInsatisfecha) {
        this.demandaInsatisfecha = demandaInsatisfecha;
    }

    public OffsetDateTime getFecha() {
        return fecha;
    }

    public void setFecha(OffsetDateTime fecha) {
        this.fecha = fecha;
    }
}