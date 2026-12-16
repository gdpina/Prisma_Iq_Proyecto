package ec.edu.uce.comercial.prisma_iq.auth.application;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    // Permite el registro inicial del primer ADMIN; si el negocio ya tiene usuarios, exige token ADMIN
    @Transactional
    public AuthResponseDto registrar(RegistrarUsuarioDto dto, HttpServletRequest request) {
        boolean negocioYaTieneUsuarios = usuarioRepository.existePorNegocio(dto.businessId());
        if (negocioYaTieneUsuarios) {
            String authHeader = request != null ? request.getHeader("Authorization") : null;
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Este negocio ya tiene un administrador. Inicia sesión como ADMIN para registrar más usuarios.");
            }
            Map<String, String> claims = jwtService.validarYExtraerClaims(authHeader.substring(7));
            if (claims == null || !"ADMIN".equalsIgnoreCase(claims.get("rol"))
                    || !dto.businessId().toString().equals(claims.get("businessId"))) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Solo un ADMIN del mismo negocio puede crear cuentas adicionales.");
            }
        }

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