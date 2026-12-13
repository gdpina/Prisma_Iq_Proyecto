package ec.edu.uce.comercial.prisma_iq.ai.application.dto;

import java.util.List;
import java.util.UUID;

/**
 * Contrato JSON exacto que Spring Boot envía al endpoint privado /ai/v1/predecir-demanda de Fabricio.
 */
public record SolicitudFastApiPronosticoDto(
    UUID businessId,
    UUID branchId,
    UUID productId,
    int horizonDays,
    int stockOnHand,
    int minimumStock,
    List<VentaDiariaIaDto> dailySales
) {}