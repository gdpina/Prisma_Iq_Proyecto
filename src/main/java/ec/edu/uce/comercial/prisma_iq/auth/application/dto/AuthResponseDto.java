package ec.edu.uce.comercial.prisma_iq.auth.application.dto;

import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Rol;

/**
 * DTO de salida que devuelve los datos de sesión y contexto del negocio al frontend.
 */
public record AuthResponseDto(
    String token,
    String tipoToken,
    UUID userId,
    UUID businessId,
    UUID branchId,
    String username,
    Rol rol
) {}