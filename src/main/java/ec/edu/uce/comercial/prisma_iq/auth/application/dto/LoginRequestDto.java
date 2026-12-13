package ec.edu.uce.comercial.prisma_iq.auth.application.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada con las credenciales enviadas desde el formulario de login de la PWA.
 */
public record LoginRequestDto(
    @NotBlank String username,
    @NotBlank String password
) {}