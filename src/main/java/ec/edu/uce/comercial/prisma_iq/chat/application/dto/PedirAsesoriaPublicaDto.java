package ec.edu.uce.comercial.prisma_iq.chat.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * DTO de entrada que envía la PWA cuando un vendedor o cliente escribe en el chat.
 */
public record PedirAsesoriaPublicaDto(
    @NotNull UUID businessId,
    @NotNull UUID branchId,
    UUID conversationId,
    @NotBlank String channel,
    @NotBlank String question
) {}