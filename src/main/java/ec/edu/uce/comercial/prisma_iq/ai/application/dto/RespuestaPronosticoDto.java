package ec.edu.uce.comercial.prisma_iq.ai.application.dto;

import java.util.UUID;

/**
 * Contrato JSON devuelto por FastAPI y entregado a los paneles de la PWA.
 * Si status es "insufficient_data", forecastUnits y suggestedPurchaseUnits pueden venir en 0 o null.
 */
public record RespuestaPronosticoDto(
    String status,
    UUID productId,
    int horizonDays,
    Integer forecastUnits,
    Integer suggestedPurchaseUnits,
    String modelVersion,
    String explanation
) {}