package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;
import ec.edu.uce.comercial.prisma_iq.auth.domain.repository.UsuarioRepository;

/**
 * Adaptador de persistencia que implementa UsuarioRepository usando EntityManager de JPA
 * para ejecutar consultas sobre PostgreSQL.
 */
@Repository
public class UsuarioRepositoryImpl implements UsuarioRepository {

    @PersistenceContext
    private EntityManager entityManager;

    // Inserta un nuevo registro de usuario en la base de datos
   @Override
    public void guardar(Usuario usuario) {
        if (usuario.getId() == null) {
            entityManager.persist(usuario);
        } else {
            entityManager.merge(usuario);
        }
    }

    // Busca un usuario por su llave primaria UUID
    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(Usuario.class, id));
    }


    // Consulta JPQL que verifica si existe un usuario activo con ese nombre
   @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE u.username = :username", Usuario.class)
                .setParameter("username", username)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public boolean existePorUsername(String username) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public boolean existePorNegocio(UUID businessId) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.businessId = :businessId", Long.class)
                .setParameter("businessId", businessId)
                .getSingleResult();
        return count != null && count > 0;
    }
}