package ec.edu.uce.comercial.prisma_iq.auth.application;

import ec.edu.uce.comercial.prisma_iq.auth.application.dto.AuthResponseDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.LoginRequestDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.RegistroUsuarioDto;
import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;
import ec.edu.uce.comercial.prisma_iq.auth.domain.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servicio de aplicación que contiene la lógica de registro y autenticación de usuarios.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Valida que no exista el usuario, encripta su contraseña y lo guarda en PostgreSQL
    @Transactional
    public AuthResponseDto registrar(RegistroUsuarioDto dto) {
        if (usuarioRepository.buscarPorUsernameActivo(dto.username()).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(dto.username());
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        usuario.setRol(dto.rol());
        usuario.setBusinessId(dto.businessId());
        usuario.setBranchId(dto.branchId());
        usuario.setActivo(true);
        usuario.setFechaRegistro(OffsetDateTime.now(ZoneId.of("America/Guayaquil")));

        usuarioRepository.guardar(usuario);

        return new AuthResponseDto(
                "Usuario registrado correctamente",
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getBusinessId(),
                usuario.getBranchId());
    }

    // Verifica las credenciales comparando la contraseña enviada con el hash guardado
    public AuthResponseDto login(LoginRequestDto dto) {
        Usuario usuario = usuarioRepository.buscarPorUsernameActivo(dto.username())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        if (!passwordEncoder.matches(dto.password(), usuario.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }

        return new AuthResponseDto(
                "Inicio de sesión exitoso",
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getBusinessId(),
                usuario.getBranchId());
    }
}