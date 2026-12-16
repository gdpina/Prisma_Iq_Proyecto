package ec.edu.uce.comercial.prisma_iq.backup.application.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO de salida que resume cuántos registros fueron verificados y restaurados
 * sin duplicar información existente.
 */
public record ResultadoRestauracionDto(
    UUID businessId,
    int sucursalesRestauradas,
    int productosRestaurados,
    int inventariosRestaurados,
    int movimientosRestaurados,
    int ventasRestauradas,
    int detallesVentaRestaurados,
    OffsetDateTime fechaRestauracion
) {}