package ec.edu.uce.comercial.prisma_iq.inventory.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.TipoMovimiento;

/**
 * DTO de entrada para registrar inventario inicial, compras, devoluciones o ajustes.
 */
public record RegistrarMovimientoDto(
    @NotNull UUID businessId,
    @NotNull UUID branchId,
    @NotNull UUID productId,
    @NotNull TipoMovimiento tipo,
    @NotNull @Positive Integer cantidad,
    @PositiveOrZero Integer stockMinimo,
    String observacion
) {}