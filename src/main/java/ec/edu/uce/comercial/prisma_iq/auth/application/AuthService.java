package ec.edu.uce.comercial.prisma_iq.auth.application;

import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ec.edu.uce.comercial.prisma_iq.auth.application.dto.AuthResponseDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.LoginRequestDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.RegistrarUsuarioDto;
import ec.edu.uce.comercial.prisma_iq.auth.domain.model.Usuario;
import ec.edu.uce.comercial.prisma_iq.auth.domain.repository.UsuarioRepository;
import ec.edu.uce.comercial.prisma_iq.auth.infraestructure.security.JwtService;

/**
 * Servicio de aplicación que contiene la lógica de registro y autenticación de usuarios.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Valida que no exista el usuario, encripta su contraseña y lo guarda en PostgreSQL
    @Transactional
    public AuthResponseDto registrar(RegistrarUsuarioDto dto) {
        String userClean = dto.username().trim();
        if (usuarioRepository.existePorUsername(userClean)) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }

        Usuario usuario = new Usuario();
        usuario.setBusinessId(dto.businessId());
        usuario.setBranchId(dto.branchId());
        usuario.setUsername(userClean);
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        usuario.setRol(dto.rol());
        usuario.setActivo(true);
        usuario.setFechaRegistro(OffsetDateTime.now(ZoneId.of("America/Guayaquil")));

        usuarioRepository.guardar(usuario);

        String token = jwtService.generarToken(usuario);
        return new AuthResponseDto(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getBusinessId(),
                usuario.getBranchId(),
                usuario.getUsername(),
                usuario.getRol());
    }

    // Verifica las credenciales comparando la contraseña enviada con el hash guardado
    public AuthResponseDto login(LoginRequestDto dto) {
        Usuario usuario = usuarioRepository.buscarPorUsername(dto.username().trim())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        if (!Boolean.TRUE.equals(usuario.getActivo())
                || !passwordEncoder.matches(dto.password(), usuario.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales inválidas o usuario inactivo");
        }

        String token = jwtService.generarToken(usuario);
        return new AuthResponseDto(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getBusinessId(),
                usuario.getBranchId(),
                usuario.getUsername(),
                usuario.getRol());
    }
}