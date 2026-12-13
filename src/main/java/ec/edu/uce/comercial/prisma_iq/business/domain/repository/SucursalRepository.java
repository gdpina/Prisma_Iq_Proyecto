package ec.edu.uce.comercial.prisma_iq.business.domain.repository;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto del dominio para gestionar la persistencia de Sucursal.
 */
public interface SucursalRepository {

    void guardar(Sucursal sucursal);

    Optional<Sucursal> buscarPorId(UUID id);

    List<Sucursal> listarPorNegocio(UUID businessId);
}