package ec.edu.uce.comercial.prisma_iq.catalog.application;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.CrearProductoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.repository.ProductoRepository;
import ec.edu.uce.comercial.prisma_iq.inventory.application.InventoryService;
import ec.edu.uce.comercial.prisma_iq.inventory.application.dto.RegistrarMovimientoDto;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.TipoMovimiento;

@Service
public class CatalogService {

    private final ProductoRepository productoRepository;
    private final InventoryService inventoryService;

    public CatalogService(ProductoRepository productoRepository, InventoryService inventoryService) {
        this.productoRepository = productoRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public ProductoResponseDto crearProducto(CrearProductoDto dto) {
        Producto p = new Producto();
        p.setBusinessId(dto.businessId());
        p.setSku(dto.sku());
        p.setNombre(dto.nombre());
        p.setCategoria(dto.categoria());
        p.setDescripcion(dto.descripcion());
        p.setMarca(dto.marca());
        p.setModeloVariante(dto.modeloVariante());
        p.setCaracteristicas(dto.caracteristicas() != null ? dto.caracteristicas() : dto.descripcion());
        p.setUnidadMedida(dto.unidadMedida());
        p.setCostoUnitario(dto.costoUnitario() != null ? dto.costoUnitario() : BigDecimal.ZERO);
        p.setPrecioVenta(dto.precioVenta());
        p.setActivo(dto.activo() != null ? dto.activo() : true);
        p.setFechaRegistro(OffsetDateTime.now(ZoneId.of("America/Guayaquil")));

        productoRepository.guardar(p);

        if (dto.branchId() != null && dto.stockInicial() != null && dto.stockInicial() > 0) {
            inventoryService.registrarMovimiento(new RegistrarMovimientoDto(
                    dto.businessId(),
                    dto.branchId(),
                    p.getId(),
                    TipoMovimiento.ENTRADA,
                    dto.stockInicial(),
                    dto.stockMinimo() != null ? dto.stockMinimo() : 5,
                    "Carga inicial de catálogo"));
        }

        return toResponse(p);
    }

    @Transactional
    public List<ProductoResponseDto> crearProductosEnLote(List<CrearProductoDto> dtos) {
        Set<String> skusVistos = new HashSet<>();
        for (CrearProductoDto dto : dtos) {
            String skuNormalizado = dto.sku().trim().toUpperCase();
            if (!skusVistos.add(skuNormalizado)) {
                throw new IllegalArgumentException("SKU duplicado dentro del archivo: " + dto.sku());
            }
        }
        return dtos.stream()
                .map(this::crearProducto)
                .toList();
    }

    public List<ProductoResponseDto> listarPorNegocio(UUID businessId) {
        return productoRepository.listarPorNegocio(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ProductoResponseDto toResponse(Producto p) {
        return new ProductoResponseDto(
                p.getId(),
                p.getSku(),
                p.getNombre(),
                p.getCategoria(),
                p.getDescripcion(),
                p.getMarca(),
                p.getModeloVariante(),
                p.getCaracteristicas(),
                p.getUnidadMedida(),
                p.getCostoUnitario(),
                p.getPrecioVenta(),
                p.isActivo());
    }
}