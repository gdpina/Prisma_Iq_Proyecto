package ec.edu.uce.comercial.prisma_iq.catalog.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO de entrada para registrar un producto desde el módulo comercial o importación Excel.
 */
public record CrearProductoDto(
    @NotNull UUID businessId,
    @NotBlank String sku,
    @NotBlank String nombre,
    String categoria,
    String descripcion,
    @NotNull @Positive BigDecimal precioVenta,
    @PositiveOrZero BigDecimal costoUnitario,
    @NotBlank String unidadMedida,
    String caracteristicas
) {}