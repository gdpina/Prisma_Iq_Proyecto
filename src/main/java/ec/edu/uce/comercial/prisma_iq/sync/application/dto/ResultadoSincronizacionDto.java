package ec.edu.uce.comercial.prisma_iq.sync.application.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO de salida que informa a la PWA qué UUIDs de venta quedaron guardados en PostgreSQL
 * y cuáles fueron rechazados individualmente sin bloquear el lote completo.
 */
public record ResultadoSincronizacionDto(
    int totalRecibidas,
    int totalConfirmadas,
    int totalRechazadas,
    List<UUID> saleIdsConfirmados,
    List<VentaRechazadaDto> ventasRechazadas,
    OffsetDateTime fechaSincronizacion
) {
    public record VentaRechazadaDto(UUID saleId, String motivo) {}
}