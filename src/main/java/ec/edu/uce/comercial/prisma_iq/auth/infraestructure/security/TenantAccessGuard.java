package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.SucursalRepository;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;

/**
 * Valida el aislamiento por businessId y restringe operaciones de escritura
 * a dispositivos autorizados únicamente en modo CONSULTA.
 */
@Component
public class TenantAccessGuard {

    private final JwtService jwtService;
    private final SucursalRepository sucursalRepository;
    private final VentaRepository ventaRepository;

    public TenantAccessGuard(
            JwtService jwtService,
            SucursalRepository sucursalRepository,
            VentaRepository ventaRepository) {
        this.jwtService = jwtService;
        this.sucursalRepository = sucursalRepository;
        this.ventaRepository = ventaRepository;
    }

    public void validarAccesoNegocio(HttpServletRequest request, UUID businessIdSolicitado, boolean requiereEscritura) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token JWT requerido");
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
                && (tokenBusinessId == null || !tokenBusinessId.equals(businessIdSolicitado.toString()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Acceso denegado: el recurso pertenece a otro negocio");
        }
    }

    public void validarAccesoSucursal(HttpServletRequest request, UUID branchId, boolean requiereEscritura) {
        Sucursal sucursal = sucursalRepository.buscarPorId(branchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sucursal no encontrada"));
        validarAccesoNegocio(request, sucursal.getBusinessId(), requiereEscritura);
    }

    public void validarAccesoVenta(HttpServletRequest request, UUID saleId, boolean requiereEscritura) {
        Venta venta = ventaRepository.buscarPorId(saleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venta no encontrada"));
        validarAccesoNegocio(request, venta.getBusinessId(), requiereEscritura);
    }
}