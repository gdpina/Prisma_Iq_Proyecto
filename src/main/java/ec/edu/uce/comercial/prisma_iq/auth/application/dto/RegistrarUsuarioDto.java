package ec.edu.uce.comercial.prisma_iq.auth.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Rol;

/**
 * DTO de entrada con los datos necesarios para crear una cuenta nueva.
 */
public record RegistrarUsuarioDto(
@NotNull(message = "El Business ID es obligatorio")
    UUID businessId,

    UUID branchId,

    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    @Size(min = 4, max = 30, message = "El usuario debe tener entre 4 y 30 caracteres")
    @Pattern(
        regexp = "^(?=(?:.*[a-zA-Z]){3,})[a-zA-Z](?:[a-zA-Z0-9]|[._-](?=[a-zA-Z0-9])){2,28}[a-zA-Z0-9]$",
        message = "El usuario debe iniciar con letra, tener al menos 3 letras y no repetir puntos o guiones seguidos"
    )
    String username,

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
        message = "La contraseña debe incluir al menos una mayúscula, una minúscula y un número"
    )
    String password,

    @NotNull(message = "Debe seleccionar un rol operativo")
    Rol rol
) {}