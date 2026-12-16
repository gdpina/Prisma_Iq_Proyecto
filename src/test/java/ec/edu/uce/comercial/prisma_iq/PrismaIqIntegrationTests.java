package ec.edu.uce.comercial.prisma_iq;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.uce.comercial.prisma_iq.ai.application.AiForecastService;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.PedirPronosticoPublicoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.AuthService;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.AuthResponseDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.RegistrarUsuarioDto;
import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Rol;
import ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security.TenantAccessGuard;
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
import ec.edu.uce.comercial.prisma_iq.sync.application.SyncService;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.LoteSincronizacionDto;
import ec.edu.uce.comercial.prisma_iq.sync.application.dto.ResultadoSincronizacionDto;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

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
    private SyncService syncService;

    @Autowired
    private BackupService backupService;

    @Autowired
    private AiForecastService aiForecastService;

    @Autowired
    private ChatAdvisorService chatAdvisorService;

    @Autowired
    private AuthService authService;

    @Autowired
    private TenantAccessGuard tenantAccessGuard;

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
        assertEquals(8, invActual.getStockActual());

        // 4. Exportar respaldo lógico JSON y probar restauración idempotente
        RespaldoNegocioDto respaldo = backupService.exportarRespaldo(ctx.businessId());
        assertEquals(1, respaldo.productos().size());
        assertEquals(1, respaldo.ventas().size());
        assertEquals(1, respaldo.detallesVenta().size());
        assertTrue(respaldo.movimientos().size() >= 2);

        ResultadoRestauracionDto restauracion = backupService.restaurarRespaldo(respaldo);
        assertEquals(0, restauracion.productosRestaurados());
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

        @Test
        void aislamientoMultiNegocioPermisosConsultaYLoteOfflineParcial() {
        NegocioCreadoDto negocioA = businessService.crearNegocioConMatriz(
                new CrearNegocioDto("Tienda A", "Retail", "Desc A", "Quito", "Sucursal A"));
        NegocioCreadoDto negocioB = businessService.crearNegocioConMatriz(
                new CrearNegocioDto("Tienda B", "Retail", "Desc B", "Guayaquil", "Sucursal B"));

        String sufijo = UUID.randomUUID().toString().substring(0, 6);
        MockHttpServletRequest reqSinToken = new MockHttpServletRequest();

        AuthResponseDto adminA = authService.registrar(
                new RegistrarUsuarioDto(negocioA.businessId(), negocioA.branchId(), "adminA_" + sufijo, "Clave1234", Rol.ADMIN),
                reqSinToken);

        MockHttpServletRequest reqAdminA = new MockHttpServletRequest();
        reqAdminA.addHeader("Authorization", "Bearer " + adminA.token());

        // 1. Segundo usuario en Negocio A sin token ADMIN debe ser rechazado (403)
        ResponseStatusException exRegistroSinPermiso = assertThrows(ResponseStatusException.class, () ->
                authService.registrar(
                        new RegistrarUsuarioDto(negocioA.businessId(), negocioA.branchId(), "intruso_" + sufijo, "Clave1234", Rol.ADMIN),
                        reqSinToken));
        assertEquals(HttpStatus.FORBIDDEN, exRegistroSinPermiso.getStatusCode());

        // 2. Usuario con rol CONSULTA creado por Admin A no puede escribir ni acceder a Negocio B
        AuthResponseDto consultaA = authService.registrar(
                new RegistrarUsuarioDto(negocioA.businessId(), negocioA.branchId(), "consultaA_" + sufijo, "Clave1234", Rol.CONSULTA),
                reqAdminA);

        MockHttpServletRequest reqConsultaA = new MockHttpServletRequest();
        reqConsultaA.addHeader("Authorization", "Bearer " + consultaA.token());

        assertThrows(ResponseStatusException.class, () ->
                tenantAccessGuard.validarAccesoNegocio(reqConsultaA, negocioA.businessId(), true));
        assertThrows(ResponseStatusException.class, () ->
                tenantAccessGuard.validarAccesoSucursal(reqConsultaA, negocioB.branchId(), false));

        // 3. Lote offline con una venta válida y otra sin stock confirma la válida sin bloquear la cola
        ProductoResponseDto prod = catalogService.crearProducto(new CrearProductoDto(
                negocioA.businessId(), negocioA.branchId(), "SKU-LOTE-01", "Batería 12V", "Eléctrico",
                "Batería", "Bosch", "S4", "12V", "UNIDAD",
                new BigDecimal("40.00"), new BigDecimal("65.00"), true, 3, 1));

        UUID ventaValidaId = UUID.randomUUID();
        UUID ventaSinStockId = UUID.randomUUID();

        ResultadoSincronizacionDto resLote = syncService.sincronizarVentasOffline(new LoteSincronizacionDto(
                negocioA.businessId(),
                negocioA.branchId(),
                List.of(
                        new RegistrarVentaDto(ventaValidaId, negocioA.businessId(), negocioA.branchId(), OffsetDateTime.now(), true,
                                List.of(new ItemVentaDto(prod.productId(), 2, new BigDecimal("65.00")))),
                        new RegistrarVentaDto(ventaSinStockId, negocioA.businessId(), negocioA.branchId(), OffsetDateTime.now(), true,
                                List.of(new ItemVentaDto(prod.productId(), 10, new BigDecimal("65.00")))))));

        assertEquals(2, resLote.totalRecibidas());
        assertEquals(1, resLote.totalConfirmadas());
        assertEquals(1, resLote.totalRechazadas());
        assertTrue(resLote.saleIdsConfirmados().contains(ventaValidaId));
    }
}