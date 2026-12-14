package ec.edu.uce.comercial.prisma_iq.business.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.SucursalRepository;

/**
 * Adaptador JPA que ejecuta las operaciones de Sucursal sobre PostgreSQL.
 */
@Repository
public class SucursalRepositoryImpl implements SucursalRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Sucursal sucursal) {
        entityManager.persist(sucursal);
    }

    @Override
    public Optional<Sucursal> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(Sucursal.class, id));
    }

    @Override
    public List<Sucursal> listarPorNegocio(UUID businessId) {
        return entityManager.createQuery(
                "SELECT s FROM Sucursal s WHERE s.businessId = :businessId AND s.activa = true",
                Sucursal.class)
                .setParameter("businessId", businessId)
                .getResultList();
    }
}