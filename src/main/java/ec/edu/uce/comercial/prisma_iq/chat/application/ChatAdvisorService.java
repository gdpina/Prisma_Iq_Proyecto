package ec.edu.uce.comercial.prisma_iq.chat.application;

import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.NegocioRepository;
import ec.edu.uce.comercial.prisma_iq.catalog.application.CatalogService;
import ec.edu.uce.comercial.prisma_iq.catalog.application.dto.ProductoResponseDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.PedirAsesoriaPublicaDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.RespuestaFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.SolicitudFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.SolicitudFastApiAsesorDto.ProductoCatalogoAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.domain.model.ConsultaAsesor;
import ec.edu.uce.comercial.prisma_iq.chat.domain.port.AiAdvisorClientPort;
import ec.edu.uce.comercial.prisma_iq.chat.domain.repository.ConsultaAsesorRepository;
import ec.edu.uce.comercial.prisma_iq.inventory.application.InventoryService;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;

/**
 * Coordina el envío de consultas al Asesor IA con el catálogo verificado del negocio
 * y guarda cada interacción en PostgreSQL para auditoría y demanda insatisfecha.
 */
@Service
public class ChatAdvisorService {

    private final NegocioRepository negocioRepository;
    private final CatalogService catalogService;
    private final InventoryService inventoryService;
    private final AiAdvisorClientPort aiAdvisorClient;
    private final ConsultaAsesorRepository consultaRepository;

    public ChatAdvisorService(
            NegocioRepository negocioRepository,
            CatalogService catalogService,
            InventoryService inventoryService,
            AiAdvisorClientPort aiAdvisorClient,
            ConsultaAsesorRepository consultaRepository) {
        this.negocioRepository = negocioRepository;
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
        this.aiAdvisorClient = aiAdvisorClient;
        this.consultaRepository = consultaRepository;
    }

    @Transactional
    public RespuestaFastApiAsesorDto procesarConsulta(PedirAsesoriaPublicaDto req) {
        UUID conversationId = (req.conversationId() != null) ? req.conversationId() : UUID.randomUUID();

        // 1. Obtener contexto del negocio y su catálogo real (regla: la IA no inventa productos)
        String contextoNegocio = negocioRepository.buscarPorId(req.businessId())
                .map(Negocio::getActividad)
                .orElse("Comercio general");

        List<ProductoResponseDto> catalogo = catalogService.listarPorNegocio(req.businessId());
        Map<UUID, Inventario> stockPorProducto = (req.branchId() != null)
                ? inventoryService.listarStockPorSucursal(req.branchId()).stream()
                        .collect(Collectors.toMap(Inventario::getProductId, inv -> inv, (a, b) -> a))
                : Map.of();

        // Incluye stock real de la sucursal para evitar que la IA invente existencias
        List<ProductoCatalogoAsesorDto> catalogoVerificado = catalogo.stream()
                .map(p -> {
                    Inventario inv = stockPorProducto.get(p.productId());
                    int stockActual = (inv != null) ? inv.getStockActual() : 0;
                    int stockMinimo = (inv != null) ? inv.getStockMinimo() : 0;
                    return new ProductoCatalogoAsesorDto(
                            p.productId(),
                            p.sku(),
                            p.nombre(),
                            p.categoria(),
                            p.descripcion(),
                            p.marca(),
                            p.modeloVariante(),
                            p.unidadMedida(),
                            p.precioVenta(),
                            stockActual,
                            stockMinimo,
                            Boolean.TRUE.equals(p.activo()));
                })
                .toList();
        
        // 2. Llamar al servicio FastAPI de Fabricio
        SolicitudFastApiAsesorDto solicitudIa = new SolicitudFastApiAsesorDto(
                req.businessId(),
                req.branchId(),
                conversationId,
                req.channel(),
                req.question(),
                contextoNegocio,
                catalogoVerificado);

        RespuestaFastApiAsesorDto respuestaIa = aiAdvisorClient.consultarAsesor(solicitudIa);

        // 3. Registrar la consulta y detectar si hubo demanda insatisfecha (sin productos recomendados)
        boolean sinProductos = respuestaIa.recommendedProducts() == null || respuestaIa.recommendedProducts().isEmpty();

        ConsultaAsesor registro = new ConsultaAsesor();
        registro.setId(UUID.randomUUID());
        registro.setBusinessId(req.businessId());
        registro.setBranchId(req.branchId());
        registro.setCanal(req.channel());
        registro.setConsulta(req.question());
        registro.setRespuesta(respuestaIa.message());
        registro.setProductosRecomendados(sinProductos ? "" : respuestaIa.recommendedProducts().toString());
        registro.setFuentes(respuestaIa.sources() != null ? respuestaIa.sources().toString() : "");
        registro.setDemandaInsatisfecha(sinProductos);
        registro.setFecha(OffsetDateTime.now(ZoneId.of("America/Guayaquil")));
        consultaRepository.guardar(registro);

        return respuestaIa;
    }

    public List<ConsultaAsesor> listarHistorial(UUID branchId) {
        return consultaRepository.listarPorSucursal(branchId);
    }

    public List<ConsultaAsesor> listarDemandaInsatisfecha(UUID businessId) {
        return consultaRepository.listarDemandaInsatisfecha(businessId);
    }
}