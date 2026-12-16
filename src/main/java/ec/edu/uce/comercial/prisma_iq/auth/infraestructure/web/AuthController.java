package ec.edu.uce.comercial.prisma_iq.auth.infraestructure.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.auth.application.AuthService;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.AuthResponseDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.LoginRequestDto;
import ec.edu.uce.comercial.prisma_iq.auth.application.dto.RegistrarUsuarioDto;

/**
 * Controlador REST que expone los endpoints públicos de registro e inicio de sesión
 * consumidos por la PWA.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Endpoint POST /api/v1/auth/registro
    @PostMapping("/registro")
    public ResponseEntity<AuthResponseDto> registrar(
            @Valid @RequestBody RegistrarUsuarioDto dto,
            HttpServletRequest request) {
        return ResponseEntity.ok(authService.registrar(dto, request));
    }


    // Endpoint POST /api/v1/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }
}