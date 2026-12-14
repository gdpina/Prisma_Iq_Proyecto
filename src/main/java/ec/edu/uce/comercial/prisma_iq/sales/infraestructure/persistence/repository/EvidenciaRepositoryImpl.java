package ec.edu.uce.comercial.prisma_iq.sales.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Evidencia;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.EvidenciaRepository;

/**
 * Adaptador JPA que persiste las evidencias comerciales en PostgreSQL.
 */
@Repository
public class EvidenciaRepositoryImpl implements EvidenciaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Evidencia evidencia) {
        entityManager.persist(evidencia);
    }

    @Override
    public List<Evidencia> listarPorReferencia(UUID referenciaId) {
        return entityManager.createQuery(
                "SELECT e FROM Evidencia e WHERE e.referenciaId = :referenciaId ORDER BY e.fechaRegistro DESC",
                Evidencia.class)
                .setParameter("referenciaId", referenciaId)
                .getResultList();
    }
}