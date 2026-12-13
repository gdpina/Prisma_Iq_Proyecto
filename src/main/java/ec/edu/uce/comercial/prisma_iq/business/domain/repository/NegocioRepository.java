package ec.edu.uce.comercial.prisma_iq.business.domain.repository;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto del dominio para gestionar la persistencia de Negocio.
 */
public interface NegocioRepository {

    void guardar(Negocio negocio);

    Optional<Negocio> buscarPorId(UUID id);
    
    List<Negocio> listarActivos();
}