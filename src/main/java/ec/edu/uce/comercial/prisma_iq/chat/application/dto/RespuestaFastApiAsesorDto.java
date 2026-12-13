package ec.edu.uce.comercial.prisma_iq.chat.application.dto;

import java.util.List;
import java.util.UUID;

/**
 * Contrato JSON devuelto por el Asesor IA de Fabricio y enviado a la interfaz de chat de la PWA.
 */
public record RespuestaFastApiAsesorDto(
    UUID conversationId,
    String status,
    String message,
    List<String> followUpQuestions,
    List<UUID> recommendedProducts,
    String compatibilityStatus,
    List<String> reasons,
    List<String> sources,
    List<String> warnings
) {}