package ec.edu.uce.comercial.prisma_iq.inventory.infraestructure.persistence.repository;

import ec.edu.uce.comercial.prisma_iq.inventory.domain.model.Inventario;
import ec.edu.uce.comercial.prisma_iq.inventory.domain.repository.InventarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Adaptador JPA que ejecuta las consultas de existencias sobre PostgreSQL.
 */
@Repository
public class InventarioRepositoryImpl implements InventarioRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Inventario inventario) {
        entityManager.persist(inventario);
    }

    @Override
    public void actualizar(Inventario inventario) {
        entityManager.merge(inventario);
    }

    @Override
    public Optional<Inventario> buscarPorSucursalYProducto(UUID branchId, UUID productId) {
        List<Inventario> resultados = entityManager.createQuery(
                "SELECT i FROM Inventario i WHERE i.branchId = :branchId AND i.productId = :productId",
                Inventario.class)
                .setParameter("branchId", branchId)
                .setParameter("productId", productId)
                .getResultList();
        return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
    }

    @Override
    public List<Inventario> listarPorSucursal(UUID branchId) {
        return entityManager.createQuery(
                "SELECT i FROM Inventario i WHERE i.branchId = :branchId",
                Inventario.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }
}
