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
 * Entidad JPA que representa un comercio o empresa en la tabla 'negocios'.
 * Provee el contexto general para el aislamiento de datos y el asesor de IA.
 */
@Entity
@Table(name = "negocios")
public class Negocio {

    // Identificador único UUID del negocio (businessId en los contratos JSON)
    @Id
    @Column(name = "nego_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Nombre comercial del negocio
    @Column(name = "nego_nombre", nullable = false)
    private String nombre;

    // Actividad económica o giro del negocio (ej. "Autolujos y accesorios", "Ferretería")
    @Column(name = "nego_actividad", nullable = false)
    private String actividad;

    // Descripción general que el asesor IA usará como contexto del negocio
    @Column(name = "nego_descripcion", columnDefinition = "TEXT")
    private String descripcion;

    // Ubicación principal (ciudad, provincia o dirección base)
    @Column(name = "nego_ubicacion", nullable = false)
    private String ubicacion;

    @Column(name = "nego_activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "nego_fecha_registro")
    private OffsetDateTime fechaRegistro;

    @Override
    public String toString() {
        return "Negocio [id=" + id + ", nombre=" + nombre + ", actividad=" + actividad
                + ", ubicacion=" + ubicacion + ", activo=" + activo + "]";
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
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