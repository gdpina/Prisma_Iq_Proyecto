package ec.edu.uce.comercial.prisma_iq.catalog.infraestructure.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security.TenantAccessGuard;
import ec.edu.uce.comercial.prisma_iq.catalog.application.CatalogService;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.CrearProductoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;

/**
 * Controlador REST del catálogo comercial de productos.
 * Soporta creación individual, carga masiva (Excel) y consulta por negocio.
 */
@RestController
@RequestMapping("/api/v1/productos")
public class CatalogController {

    private final CatalogService catalogService;
    private final TenantAccessGuard tenantAccessGuard;

    public CatalogController(CatalogService catalogService, TenantAccessGuard tenantAccessGuard) {
        this.catalogService = catalogService;
        this.tenantAccessGuard = tenantAccessGuard;
    }

    // Endpoint POST /api/v1/productos (alta individual o desde importador)
    @PostMapping
    public ResponseEntity<ProductoResponseDto> crearProducto(
            @Valid @RequestBody CrearProductoDto dto,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoNegocio(request, dto.businessId(), true);
        ProductoResponseDto creado = catalogService.crearProducto(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Endpoint POST /api/v1/productos/lote (importación masiva desde Excel)
    @PostMapping("/lote")
    public ResponseEntity<List<ProductoResponseDto>> crearProductosEnLote(
            @Valid @RequestBody List<@Valid CrearProductoDto> dtos,
            HttpServletRequest request) {
        if (!dtos.isEmpty()) {
            tenantAccessGuard.validarAccesoNegocio(request, dtos.getFirst().businessId(), true);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.crearProductosEnLote(dtos));
    }

    // Endpoint GET /api/v1/productos/negocio/{businessId} (lista catálogo completo)
    @GetMapping("/negocio/{businessId}")
    public ResponseEntity<List<ProductoResponseDto>> listarPorNegocio(
            @PathVariable UUID businessId,
            HttpServletRequest request) {
        tenantAccessGuard.validarAccesoNegocio(request, businessId, false);
        return ResponseEntity.ok(catalogService.listarPorNegocio(businessId));
    }
}