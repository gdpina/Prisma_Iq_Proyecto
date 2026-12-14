package ec.edu.uce.comercial.prisma_iq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.uce.comercial.prisma_iq.ai.application.AiForecastService;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.PedirPronosticoPublicoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.backup.application.BackupService;
import ec.edu.uce.comercial.prisma_iq.backup.application.dto.RespaldoNegocioDto;
import ec.edu.uce.comercial.prisma_iq.backup.application.dto.ResultadoRestauracionDto;
import ec.edu.uce.comercial.prisma_iq.business.application.BusinessService;
import ec.edu.uce.comercial.prisma_iq.business.application.dto.CrearNegocioDto;
import ec.edu.uce.comercial.prisma_iq.business.application.dto.NegocioCreadoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.CatalogService;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.CrearProductoDto;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.ChatAdvisorService;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.PedirAsesoriaPublicaDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.RespuestaFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import ec.edu.uce.comercial.prisma_iq.sales.application.SalesService;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.ItemVentaDto;
import ec.edu.uce.comercial.prisma_iq.sales.application.dto.RegistrarVentaDto;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.EstadoVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Transactional
class PrismaIqIntegrationTests {

    @Autowired
    private BusinessService businessService;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private SalesService salesService;

    @Autowired
    private BackupService backupService;

    @Autowired
    private AiForecastService aiForecastService;

    @Autowired
    private ChatAdvisorService chatAdvisorService;

    @Test
    void flujoComercialOfflineIdempotenteYRespaldoCompleto() {
        // 1. Crear negocio y sucursal matriz
        NegocioCreadoDto ctx = businessService.crearNegocioConMatriz(
                new CrearNegocioDto("Autolujos Test UCE", "Accesorios", "Prueba integración", "Quito", "Matriz"));
        assertNotNull(ctx.businessId());
        assertNotNull(ctx.branchId());

        // 2. Registrar producto con SKU y stock inicial de 10 unidades
        ProductoResponseDto prod = catalogService.crearProducto(new CrearProductoDto(
                ctx.businessId(),
                ctx.branchId(),
                "SKU-TEST-001",
                "Kit Luces LED H4",
                "Iluminación",
                "Focos LED alta potencia 6000K",
                "Philips",
                "Ultinon Pro",
                "6000K 12V",
                "PAR",
                new BigDecimal("18.00"),
                new BigDecimal("35.00"),
                true,
                10,
                3));
        assertEquals("SKU-TEST-001", prod.sku());

        // 3. Simular venta offline con UUID fijo y verificar descuento único de stock
        UUID saleIdOffline = UUID.randomUUID();
        RegistrarVentaDto ventaDto = new RegistrarVentaDto(
                saleIdOffline,
                ctx.businessId(),
                ctx.branchId(),
                OffsetDateTime.now(),
                true,
                List.of(new ItemVentaDto(prod.productId(), 2, new BigDecimal("35.00"))));

        Venta primeraEjecucion = salesService.registrarVenta(ventaDto);
        assertEquals(EstadoVenta.COMPLETADA, primeraEjecucion.getEstado());
        assertEquals(0, new BigDecimal("70.00").compareTo(primeraEjecucion.getTotal()));

        // Reenvío duplicado del mismo saleId (idempotencia offline)
        Venta segundaEjecucion = salesService.registrarVenta(ventaDto);
        assertEquals(primeraEjecucion.getId(), segundaEjecucion.getId());

        Inventario invActual = inventarioRepository
                .buscarPorProductoYSucursal(prod.productId(), ctx.branchId())
                .orElseThrow();
        assertEquals(8, invActual.getStockActual(), "El stock debe descontarse una sola vez (10 - 2 = 8)");

        // 4. Exportar respaldo lógico JSON y probar restauración idempotente
        RespaldoNegocioDto respaldo = backupService.exportarRespaldo(ctx.businessId());
        assertEquals(1, respaldo.productos().size());
        assertEquals(1, respaldo.ventas().size());

        ResultadoRestauracionDto restauracion = backupService.restaurarRespaldo(respaldo);
        assertEquals(0, restauracion.productosRestaurados(), "No debe duplicar registros ya existentes");
    }

    @Test
    void resilienciaCuandoServicioFastApiEstaApagado() {
        NegocioCreadoDto ctx = businessService.crearNegocioConMatriz(
                new CrearNegocioDto("Comercial IA Test", "Retail", "Desc", "Quito", "Sucursal 1"));
        ProductoResponseDto prod = catalogService.crearProducto(new CrearProductoDto(
                ctx.businessId(), ctx.branchId(), "SKU-IA-01", "Producto Demo", "General",
                "Desc", "Marca", "Mod", "Carac", "UNIDAD",
                new BigDecimal("5.00"), new BigDecimal("10.00"), true, 5, 2));

        // Predicción debe devolver estado controlado sin lanzar excepción HTTP 500
        RespuestaPronosticoDto pronostico = aiForecastService.obtenerPronostico(
                new PedirPronosticoPublicoDto(ctx.businessId(), ctx.branchId(), prod.productId(), 7));
        assertNotNull(pronostico);
        assertFalse(pronostico.status().isBlank());

        // Asesor debe responder de forma controlada y persistir la consulta
        RespuestaFastApiAsesorDto asesoria = chatAdvisorService.procesarConsulta(
                new PedirAsesoriaPublicaDto(ctx.businessId(), ctx.branchId(), null, "staff", "¿Tienen luces LED?"));
        assertNotNull(asesoria);
        assertTrue(chatAdvisorService.listarHistorial(ctx.branchId()).size() >= 1);
    }
}