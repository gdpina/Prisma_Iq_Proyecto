package ec.edu.uce.comercial.prisma_iq.catalog.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.repository.ProductoRepository;

/**
 * Adaptador JPA que ejecuta las consultas de productos en PostgreSQL.
 */
@Repository
public class ProductoRepositoryImpl implements ProductoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Producto producto) {
        if (producto.getId() == null) {
            entityManager.persist(producto);
        } else {
            entityManager.merge(producto);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(Producto.class, id));
    }

    @Override
    public Optional<Producto> buscarPorSku(UUID businessId, String sku) {
        return entityManager.createQuery(
                "SELECT p FROM Producto p WHERE p.businessId = :businessId AND p.sku = :sku",
                Producto.class)
                .setParameter("businessId", businessId)
                .setParameter("sku", sku)
                .getResultStream()
                .findFirst();
    }

    // Lista todos los productos activos pertenecientes a un negocio específico
    @Override
    public List<Producto> listarPorNegocio(UUID businessId) {
        return entityManager.createQuery(
                "SELECT p FROM Producto p WHERE p.businessId = :businessId ORDER BY p.nombre ASC",
                Producto.class)
                .setParameter("businessId", businessId)
                .getResultList();
    }

}