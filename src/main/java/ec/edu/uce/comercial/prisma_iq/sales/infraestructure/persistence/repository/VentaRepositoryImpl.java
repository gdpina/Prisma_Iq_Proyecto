package ec.edu.uce.comercial.prisma_iq.sales.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.sales.domain.model.DetalleVenta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.model.Venta;
import ec.edu.uce.comercial.prisma_iq.sales.domain.repository.VentaRepository;

/**
 * Adaptador JPA que gestiona ventas y detalles en PostgreSQL.
 */
@Repository
public class VentaRepositoryImpl implements VentaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardarVenta(Venta venta) {
        entityManager.persist(venta);
    }

    @Override
    public void actualizarVenta(Venta venta) {
        entityManager.merge(venta);
    }

    @Override
    public void guardarDetalle(DetalleVenta detalle) {
        entityManager.persist(detalle);
    }

    // Clave para la idempotencia: verifica si un UUID offline ya fue procesado
    @Override
    public boolean existePorId(UUID saleId) {
        return entityManager.find(Venta.class, saleId) != null;
    }

    @Override
    public Optional<Venta> buscarPorId(UUID saleId) {
        return Optional.ofNullable(entityManager.find(Venta.class, saleId));
    }

    @Override
    public List<DetalleVenta> listarDetallesPorVenta(UUID saleId) {
        return entityManager.createQuery(
                "SELECT d FROM DetalleVenta d WHERE d.saleId = :saleId", DetalleVenta.class)
                .setParameter("saleId", saleId)
                .getResultList();
    }

    @Override
    public List<Venta> listarPorSucursal(UUID branchId) {
        return entityManager.createQuery(
                "SELECT v FROM Venta v WHERE v.branchId = :branchId ORDER BY v.fechaHora DESC",
                Venta.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }
}