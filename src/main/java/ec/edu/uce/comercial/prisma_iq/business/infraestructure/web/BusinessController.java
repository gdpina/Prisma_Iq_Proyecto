package ec.edu.uce.comercial.prisma_iq.business.infraestructure.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.edu.uce.comercial.prisma_iq.business.application.BusinessService;
import ec.edu.uce.comercial.prisma_iq.business.application.dto.CrearNegocioDto;
import ec.edu.uce.comercial.prisma_iq.business.application.dto.NegocioCreadoDto;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Negocio;
import ec.edu.uce.comercial.prisma_iq.business.domain.model.Sucursal;

/**
 * Controlador REST para registrar y consultar negocios y sus sucursales.
 */
@RestController
@RequestMapping("/api/v1/negocios")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    // Crea un negocio y devuelve su businessId y branchId iniciales
    @PostMapping
    public ResponseEntity<NegocioCreadoDto> crear(@Valid @RequestBody CrearNegocioDto dto) {
        return ResponseEntity.ok(businessService.crearNegocioConMatriz(dto));
    }

    @GetMapping
    public ResponseEntity<List<Negocio>> listar() {
        return ResponseEntity.ok(businessService.listarNegocios());
    }

    @GetMapping("/{businessId}/sucursales")
    public ResponseEntity<List<Sucursal>> listarSucursales(@PathVariable UUID businessId) {
        return ResponseEntity.ok(businessService.listarSucursales(businessId));
    }
}