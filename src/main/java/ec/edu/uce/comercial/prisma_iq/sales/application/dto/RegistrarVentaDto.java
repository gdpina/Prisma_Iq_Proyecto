package ec.edu.uce.comercial.prisma_iq.sales.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO de entrada para registrar una venta en línea o sincronizada desde la cola offline.
 * Si saleId viene nulo (venta en línea), el backend genera uno nuevo.
 */
public record RegistrarVentaDto(
    UUID saleId,
    @NotNull UUID businessId,
    @NotNull UUID branchId,
    OffsetDateTime fechaHora,
    Boolean origenOffline,
    @NotEmpty @Valid List<ItemVentaDto> items
) {}