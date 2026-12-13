package ec.edu.uce.comercial.prisma_iq.auth.application.dto;

import java.util.UUID;

/**
 * DTO de salida que devuelve los datos de sesión y contexto del negocio al frontend.
 */
public record AuthResponseDto(
    String mensaje,
    UUID userId,
    String username,
    String rol,
    UUID businessId,
    UUID branchId
) {}