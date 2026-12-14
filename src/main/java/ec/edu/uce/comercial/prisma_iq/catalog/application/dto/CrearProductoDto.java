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
    UUID branchId,
    @NotBlank String codigo,
    @NotBlank String nombre,
    String categoria,
    String descripcion,
    String marca,
    String modeloVariante,
    String caracteristicas,
    @NotBlank String unidadMedida,
    @PositiveOrZero BigDecimal costoUnitario,
    @NotNull @Positive BigDecimal precioVenta,
    Boolean activo,
    @PositiveOrZero Integer stockInicial,
    @PositiveOrZero Integer stockMinimo
) {}