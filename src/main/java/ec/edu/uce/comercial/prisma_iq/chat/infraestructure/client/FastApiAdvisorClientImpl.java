package ec.edu.uce.comercial.prisma_iq.chat.infraestructure.client;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ec.edu.uce.comercial.prisma_iq.chat.application.dto.RespuestaFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.SolicitudFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.domain.port.AiAdvisorClientPort;

/**
 * Adaptador HTTP/JSON que consume el endpoint privado POST /ai/v1/asesor de Fabricio.
 */
@Component
public class FastApiAdvisorClientImpl implements AiAdvisorClientPort {

    private final RestClient aiRestClient;

    public FastApiAdvisorClientImpl(RestClient aiRestClient) {
        this.aiRestClient = aiRestClient;
    }

    @Override
    public RespuestaFastApiAsesorDto consultarAsesor(SolicitudFastApiAsesorDto solicitud) {
        try {
            return aiRestClient.post()
                    .uri("/ai/v1/asesor")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(solicitud)
                    .retrieve()
                    .body(RespuestaFastApiAsesorDto.class);
        } catch (Exception ex) {
            // Respuesta controlada si el servicio FastAPI de Fabricio aún no está activo
            return new RespuestaFastApiAsesorDto(
                    solicitud.conversationId(),
                    "service_unavailable",
                    "El asesor inteligente no está disponible en este momento.",
                    List.of(),
                    List.of(),
                    "unverified",
                    List.of(),
                    List.of(),
                    List.of("Error de conexión con servicio IA: " + ex.getMessage()));
        }
    }
}