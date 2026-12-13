package ec.edu.uce.comercial.prisma_iq.catalog.infraestructure.persistence.repository;

import ec.edu.uce.comercial.prisma_iq.catalog.domain.model.Producto;
import ec.edu.uce.comercial.prisma_iq.catalog.domain.repository.ProductoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Adaptador JPA que ejecuta las consultas de productos en PostgreSQL.
 */
@Repository
public class ProductoRepositoryImpl implements ProductoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Producto producto) {
        entityManager.persist(producto);
    }

    @Override
    public Optional<Producto> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(Producto.class, id));
    }

    // Lista todos los productos activos pertenecientes a un negocio específico
    @Override
    public List<Producto> listarPorNegocio(UUID businessId) {
        return entityManager.createQuery(
                "SELECT p FROM Producto p WHERE p.businessId = :businessId AND p.activo = true ORDER BY p.nombre",
                Producto.class)
                .setParameter("businessId", businessId)
                .getResultList();
    }

    // Búsqueda por nombre, SKU o categoría (útil para la caja y para el Asesor IA)
    @Override
    public List<Producto> buscarPorTexto(UUID businessId, String termino) {
        String patron = "%" + termino.toLowerCase() + "%";
        return entityManager.createQuery(
                "SELECT p FROM Producto p WHERE p.businessId = :businessId AND p.activo = true " +
                "AND (LOWER(p.nombre) LIKE :patron OR LOWER(p.sku) LIKE :patron OR LOWER(p.categoria) LIKE :patron)",
                Producto.class)
                .setParameter("businessId", businessId)
                .setParameter("patron", patron)
                .getResultList();
    }
}