package ec.edu.uce.comercial.prisma_iq.chat.domain.repository;

import java.util.List;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.chat.domain.model.ConsultaAsesor;

/**
 * Puerto del dominio para guardar y listar el historial del chat comercial.
 */
public interface ConsultaAsesorRepository {
    
    void guardar(ConsultaAsesor consulta);
    List<ConsultaAsesor> listarPorSucursal(UUID branchId);
    List<ConsultaAsesor> listarDemandaInsatisfecha(UUID businessId);
}