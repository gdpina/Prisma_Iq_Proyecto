package ec.edu.uce.comercial.prisma_iq.business.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.repository.NegocioRepository;

/**
 * Adaptador JPA que ejecuta las operaciones de Negocio sobre PostgreSQL.
 */
@Repository
public class NegocioRepositoryImpl implements NegocioRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void guardar(Negocio negocio) {
        entityManager.persist(negocio);
    }

    @Override
    public Optional<Negocio> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(Negocio.class, id));
    }

    @Override
    public List<Negocio> listarActivos() {
        return entityManager.createQuery(
                "SELECT n FROM Negocio n WHERE n.activo = true", Negocio.class)
                .getResultList();
    }
}