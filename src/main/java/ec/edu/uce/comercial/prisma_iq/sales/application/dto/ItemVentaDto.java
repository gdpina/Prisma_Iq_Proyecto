package ec.edu.uce.comercial.prisma_iq.sales.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO que representa cada producto incluido en una venta.
 */
public record ItemVentaDto(
    @NotNull UUID productId,
    @NotNull @Positive Integer cantidad,
    @NotNull @Positive BigDecimal precioUnitario
) {}