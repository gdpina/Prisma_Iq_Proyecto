package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Valida el aislamiento por businessId y restringe operaciones de escritura
 * a dispositivos autorizados únicamente en modo CONSULTA.
 */
@Component
public class TenantAccessGuard {

    private final JwtService jwtService;

    public TenantAccessGuard(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public void validarAccesoNegocio(HttpServletRequest request, UUID businessIdSolicitado, boolean requiereEscritura) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return; // Permite transición gradual si el frontend aún opera sin header Bearer
        }

        Map<String, String> claims = jwtService.validarYExtraerClaims(authHeader.substring(7));
        if (claims == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token JWT inválido o expirado");
        }

        String rol = claims.getOrDefault("rol", "");
        if (requiereEscritura && "CONSULTA".equalsIgnoreCase(rol)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Dispositivo en modo CONSULTA: no tiene permisos de escritura");
        }

        String tokenBusinessId = claims.get("businessId");
        if (businessIdSolicitado != null
                && tokenBusinessId != null
                && !tokenBusinessId.isBlank()
                && !tokenBusinessId.equals(businessIdSolicitado.toString())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Acceso denegado: el recurso pertenece a otro negocio");
        }
    }
}