package ec.edu.uce.comercial.prisma_iq.catalog.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO de salida con la información limpia del producto para la PWA y el Asesor IA.
 */
public record ProductoResponseDto(
    UUID productId,
    String codigo,
    String nombre,
    String categoria,
    String descripcion,
    String marca,
    String modeloVariante,
    String caracteristicas,
    String unidadMedida,
    BigDecimal costoUnitario,
    BigDecimal precioVenta,
    boolean activo
) {}