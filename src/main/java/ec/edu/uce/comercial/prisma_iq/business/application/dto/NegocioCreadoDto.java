package ec.edu.uce.comercial.prisma_iq.business.application.dto;

import java.util.UUID;

/**
 * DTO de salida con los UUID generados del negocio y su sucursal inicial.
 */
public record NegocioCreadoDto(
    UUID businessId,
    UUID branchId,
    String nombreNegocio,
    String nombreSucursal
) {}