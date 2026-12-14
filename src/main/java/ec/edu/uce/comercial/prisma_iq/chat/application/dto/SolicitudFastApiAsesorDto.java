package ec.edu.uce.comercial.prisma_iq.chat.application.dto;

import java.util.List;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;

/**
 * Contrato JSON acordado en la Sección 06 que Spring Boot envía a FastAPI (/ai/v1/asesor).
 * Incluye el catálogo permitido para que la IA no invente existencias ni precios.
 */
public record SolicitudFastApiAsesorDto(
    UUID businessId,
    UUID branchId,
    UUID conversationId,
    String channel,
    String question,
    String businessContext,
    List<ProductoResponseDto> allowedCatalog
) {}