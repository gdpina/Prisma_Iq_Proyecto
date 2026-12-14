package ec.edu.uce.comercial.prisma_iq.business.application;

import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.business.application.dto.CrearNegocioDto;
import ec.edu.uce.comercial.prisma_iq.business.application.dto.NegocioCreadoDto;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.NegocioRepository;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.SucursalRepository;

/**
 * Servicio de aplicación que coordina la creación y consulta de negocios y sucursales.
 */
@Service
public class BusinessService {

    private final NegocioRepository negocioRepository;
    private final SucursalRepository sucursalRepository;

    public BusinessService(NegocioRepository negocioRepository, SucursalRepository sucursalRepository) {
        this.negocioRepository = negocioRepository;
        this.sucursalRepository = sucursalRepository;
    }

    // Crea el negocio y automáticamente su sucursal matriz en una misma transacción
    @Transactional
    public NegocioCreadoDto crearNegocioConMatriz(CrearNegocioDto dto) {
        OffsetDateTime ahora = OffsetDateTime.now(ZoneId.of("America/Guayaquil"));

        Negocio negocio = new Negocio();
        negocio.setNombre(dto.nombre());
        negocio.setActividad(dto.actividad());
        negocio.setDescripcion(dto.descripcion());
        negocio.setUbicacion(dto.ubicacion());
        negocio.setActivo(true);
        negocio.setFechaRegistro(ahora);
        negocioRepository.guardar(negocio);

        Sucursal sucursal = new Sucursal();
        sucursal.setBusinessId(negocio.getId());
        sucursal.setNombre(dto.nombreSucursalMatriz());
        sucursal.setUbicacion(dto.ubicacion());
        sucursal.setActiva(true);
        sucursal.setFechaRegistro(ahora);
        sucursalRepository.guardar(sucursal);

        return new NegocioCreadoDto(
                negocio.getId(),
                sucursal.getId(),
                negocio.getNombre(),
                sucursal.getNombre());
    }

    public List<Negocio> listarNegocios() {
        return negocioRepository.listarActivos();
    }

    public List<Sucursal> listarSucursales(UUID businessId) {
        return sucursalRepository.listarPorNegocio(businessId);
    }
}