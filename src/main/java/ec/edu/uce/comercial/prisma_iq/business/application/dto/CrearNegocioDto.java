package ec.edu.uce.comercial.prisma_iq.business.application.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para registrar un nuevo negocio y su sucursal matriz inicial.
 */
public record CrearNegocioDto(
    @NotBlank String nombre,
    @NotBlank String actividad,
    String descripcion,
    @NotBlank String ubicacion,
    @NotBlank String nombreSucursalMatriz
) {}