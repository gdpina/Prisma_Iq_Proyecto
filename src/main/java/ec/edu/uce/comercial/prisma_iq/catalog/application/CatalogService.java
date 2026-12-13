package ec.edu.uce.comercial.prisma_iq.catalog.application;

import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.CrearProductoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Servicio de aplicación que gestiona el catálogo de productos.
 */
@Service
public class CatalogService {

    private final ProductoRepository productoRepository;

    public CatalogService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Transactional
    public ProductoResponseDto crearProducto(CrearProductoDto dto) {
        Producto producto = new Producto();
        producto.setBusinessId(dto.businessId());
        producto.setSku(dto.sku());
        producto.setNombre(dto.nombre());
        producto.setCategoria(dto.categoria());
        producto.setDescripcion(dto.descripcion());
        producto.setPrecioVenta(dto.precioVenta());
        producto.setCostoUnitario(dto.costoUnitario());
        producto.setUnidadMedida(dto.unidadMedida());
        producto.setCaracteristicas(dto.caracteristicas());
        producto.setActivo(true);
        producto.setFechaRegistro(OffsetDateTime.now(ZoneId.of("America/Guayaquil")));

        productoRepository.guardar(producto);
        return mapearADto(producto);
    }

    public List<ProductoResponseDto> listarPorNegocio(UUID businessId) {
        return productoRepository.listarPorNegocio(businessId)
                .stream()
                .map(this::mapearADto)
                .toList();
    }

    public List<ProductoResponseDto> buscar(UUID businessId, String termino) {
        return productoRepository.buscarPorTexto(businessId, termino)
                .stream()
                .map(this::mapearADto)
                .toList();
    }

    private ProductoResponseDto mapearADto(Producto p) {
        return new ProductoResponseDto(
                p.getId(),
                p.getBusinessId(),
                p.getSku(),
                p.getNombre(),
                p.getCategoria(),
                p.getDescripcion(),
                p.getPrecioVenta(),
                p.getCostoUnitario(),
                p.getUnidadMedida(),
                p.getCaracteristicas());
    }
}