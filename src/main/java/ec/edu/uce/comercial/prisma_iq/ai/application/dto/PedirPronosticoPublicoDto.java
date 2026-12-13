package ec.edu.uce.comercial.prisma_iq.ai.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * DTO de entrada que envía la PWA al endpoint público /api/v1/ia/pronosticos.
 */
public record PedirPronosticoPublicoDto(
    @NotNull UUID businessId,
    @NotNull UUID branchId,
    @NotNull UUID productId,
    @Min(1) @Max(90) int horizonDays
) {}