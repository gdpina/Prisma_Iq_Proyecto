package ec.edu.uce.comercial.prisma_iq.sales.domain.repository;

import java.util.List;
import java.util.UUID;

import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Evidencia;

/**
 * Puerto del dominio para registrar y consultar evidencias comerciales.
 */
public interface EvidenciaRepository {
    
    void guardar(Evidencia evidencia);
    List<Evidencia> listarPorReferencia(UUID referenciaId);
}