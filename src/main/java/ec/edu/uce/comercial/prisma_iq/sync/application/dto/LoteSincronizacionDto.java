package ec.edu.uce.comercial.prisma_iq.sync.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarVentaDto;

/**
 * DTO de entrada enviado por la PWA cuando recupera conexión a internet.
 * Contiene todas las ventas pendientes guardadas en IndexedDB durante el corte de red.
 */
public record LoteSincronizacionDto(
    @NotNull UUID businessId,
    @NotNull UUID branchId,
    @NotEmpty @Valid List<RegistrarVentaDto> ventasPendientes
) {}