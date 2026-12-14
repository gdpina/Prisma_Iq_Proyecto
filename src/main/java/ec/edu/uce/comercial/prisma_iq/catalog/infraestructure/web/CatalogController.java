package ec.edu.uce.comercial.prisma_iq.catalog.infraestructure.web;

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

import ec.edu.uce.comercial.prisma_iq.catalog.application.CatalogService;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.CrearProductoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;

/**
 * Controlador REST del catálogo comercial de productos.
 * Soporta creación individual, carga de inventario inicial y consulta por negocio.
 */
@RestController
@RequestMapping("/api/v1/productos")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Endpoint POST /api/v1/productos (alta individual o desde importador CSV)
    @PostMapping
    public ResponseEntity<ProductoResponseDto> crearProducto(@Valid @RequestBody CrearProductoDto dto) {
        ProductoResponseDto creado = catalogService.crearProducto(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // Endpoint GET /api/v1/productos/negocio/{businessId} (lista catálogo completo)
    @GetMapping("/negocio/{businessId}")
    public ResponseEntity<List<ProductoResponseDto>> listarPorNegocio(@PathVariable UUID businessId) {
        return ResponseEntity.ok(catalogService.listarPorNegocio(businessId));
    }
}