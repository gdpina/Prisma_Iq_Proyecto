package ec.edu.uce.comercial.prisma_iq.chat.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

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
    String contextoNegocio,
    List<ProductoCatalogoAsesorDto> allowedCatalog
) {
    public record ProductoCatalogoAsesorDto(
        UUID productId,
        String sku,
        String nombre,
        String categoria,
        String descripcion,
        String marca,
        String modeloVariante,
        String unidadMedida,
        BigDecimal precioVenta,
        int stockActual,
        int stockMinimo,
        boolean activo
    ) {}
}