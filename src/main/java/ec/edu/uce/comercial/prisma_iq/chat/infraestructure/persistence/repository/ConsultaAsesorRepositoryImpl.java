package ec.edu.uce.comercial.prisma_iq.chat.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.chat.domain.model.ConsultaAsesor;
import ec.edu.uce.comercial.prisma_iq.chat.domain.repository.ConsultaAsesorRepository;

/**
 * Adaptador JPA que guarda y consulta las interacciones del chat en PostgreSQL.
 */
@Repository
public class ConsultaAsesorRepositoryImpl implements ConsultaAsesorRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(ConsultaAsesor consulta) {
        entityManager.persist(consulta);
    }

    @Override
    public List<ConsultaAsesor> listarPorSucursal(UUID branchId) {
        return entityManager.createQuery(
                "SELECT c FROM ConsultaAsesor c WHERE c.branchId = :branchId ORDER BY c.fecha DESC",
                ConsultaAsesor.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    @Override
    public List<ConsultaAsesor> listarDemandaInsatisfecha(UUID businessId) {
        return entityManager.createQuery(
                "SELECT c FROM ConsultaAsesor c WHERE c.businessId = :businessId AND c.demandaInsatisfecha = true ORDER BY c.fecha DESC",
                ConsultaAsesor.class)
                .setParameter("businessId", businessId)
                .getResultList();
    }
}