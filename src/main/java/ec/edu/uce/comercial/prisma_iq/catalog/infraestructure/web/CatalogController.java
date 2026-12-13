package ec.edu.uce.comercial.prisma_iq.catalog.infraestructure.web;

import ec.edu.uce.comercial.prisma_iq.catalog.application.CatalogService;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.CrearProductoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST del catálogo de productos.
 * Provee los endpoints que consumirá la interfaz de Joselyn y la sincronización offline de la PWA.
 */
@RestController
@RequestMapping("/api/v1/productos")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping
    public ResponseEntity<ProductoResponseDto> crear(@Valid @RequestBody CrearProductoDto dto) {
        return ResponseEntity.ok(catalogService.crearProducto(dto));
    }

    @GetMapping("/negocio/{businessId}")
    public ResponseEntity<List<ProductoResponseDto>> listarPorNegocio(@PathVariable UUID businessId) {
        return ResponseEntity.ok(catalogService.listarPorNegocio(businessId));
    }

    @GetMapping("/negocio/{businessId}/buscar")
    public ResponseEntity<List<ProductoResponseDto>> buscar(
            @PathVariable UUID businessId,
            @RequestParam String q) {
        return ResponseEntity.ok(catalogService.buscar(businessId, q));
    }
}