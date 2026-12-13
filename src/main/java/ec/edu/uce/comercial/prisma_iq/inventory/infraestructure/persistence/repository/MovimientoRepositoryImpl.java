package ec.edu.uce.comercial.prisma_iq.inventory.infraestructure.persistence.repository;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Movimiento;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.MovimientoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Adaptador JPA que registra y consulta los movimientos de auditoría en PostgreSQL.
 */
@Repository
public class MovimientoRepositoryImpl implements MovimientoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Movimiento movimiento) {
        entityManager.persist(movimiento);
    }

    @Override
    public List<Movimiento> listarPorSucursal(UUID branchId) {
        return entityManager.createQuery(
                "SELECT m FROM Movimiento m WHERE m.branchId = :branchId ORDER BY m.fecha DESC",
                Movimiento.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }
}