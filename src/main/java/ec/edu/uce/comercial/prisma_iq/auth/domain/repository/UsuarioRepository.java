package ec.edu.uce.comercial.prisma_iq.auth.domain.repository;

import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto (interfaz) del dominio que define las operaciones de persistencia para Usuario.
 * Desacopla la lógica de negocio de la tecnología de base de datos.
 */
public interface UsuarioRepository {
    void guardar(Usuario usuario);
    Optional<Usuario> buscarPorUsername(String username);
    Optional<Usuario> buscarPorId(UUID id);
    boolean existePorUsername(String username);
}