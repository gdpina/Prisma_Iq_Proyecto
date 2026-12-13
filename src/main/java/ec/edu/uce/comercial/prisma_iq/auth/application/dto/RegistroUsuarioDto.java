package ec.edu.uce.comercial.prisma_iq.auth.application.dto;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * DTO de entrada con los datos necesarios para crear una cuenta nueva.
 */
public record RegistroUsuarioDto(
    @NotBlank String username,
    @NotBlank String password,
    @NotNull Rol rol,
    @NotNull UUID businessId,
    UUID branchId
) {}