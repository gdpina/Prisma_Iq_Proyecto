package ec.edu.uce.comercial.prisma_iq.sync.application.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO de salida que confirma a la PWA qué UUIDs de venta ya quedaron guardados en PostgreSQL
 * para que el navegador pueda eliminarlos de la cola local de IndexedDB.
 */
public record ResultadoSincronizacionDto(
    int totalRecibidas,
    int totalConfirmadas,
    List<UUID> saleIdsConfirmados,
    OffsetDateTime fechaSincronizacion
) {}