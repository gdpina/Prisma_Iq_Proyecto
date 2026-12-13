package ec.edu.uce.comercial.prisma_iq.sales.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * DTO de entrada para adjuntar una evidencia comercial a una venta u operación.
 */
public record RegistrarEvidenciaDto(
    @NotNull UUID businessId,
    @NotNull UUID referenciaId,
    @NotBlank String tipo,
    String descripcion,
    String archivoUrl
) {}