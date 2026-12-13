package ec.edu.uce.comercial.prisma_iq.ai.application.dto;

import java.time.LocalDate;

/**
 * Representa un punto histórico diario enviado al modelo predictivo de Fabricio.
 * Distingue días con cero ventas de días sin stock (stockout), según exige el Plan Técnico.
 */
public record VentaDiariaIaDto(
    LocalDate date,
    int quantity,
    boolean stockout
) {}