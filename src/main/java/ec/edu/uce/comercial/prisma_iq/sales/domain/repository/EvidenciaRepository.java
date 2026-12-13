package ec.edu.uce.comercial.prisma_iq.sales.domain.repository;

import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Evidencia;
import java.util.List;
import java.util.UUID;

/**
 * Puerto del dominio para registrar y consultar evidencias comerciales.
 */
public interface EvidenciaRepository {
    
    void guardar(Evidencia evidencia);
    List<Evidencia> listarPorReferencia(UUID referenciaId);
}