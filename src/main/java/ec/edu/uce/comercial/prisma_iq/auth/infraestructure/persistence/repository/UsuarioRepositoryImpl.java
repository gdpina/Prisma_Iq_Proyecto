package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.persistence.repository;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;
import ec.edu.uce.comercial.prisma_iq.auth.domain.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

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
        entityManager.persist(usuario);
    }

    // Busca un usuario por su llave primaria UUID
    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return Optional.ofNullable(entityManager.find(Usuario.class, id));
    }

    // Consulta JPQL que verifica si existe un usuario activo con ese nombre
    @Override
    public Optional<Usuario> buscarPorUsernameActivo(String username) {
        TypedQuery<Usuario> query = entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE u.username = :username AND u.activo = true",
                Usuario.class);
        query.setParameter("username", username);
        List<Usuario> resultados = query.getResultList();
        return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
    }
}