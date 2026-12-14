package ec.edu.uce.comercial.prisma_iq.ai.infraestructure.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.SolicitudFastApiPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.domain.port.AiForecastClientPort;

/**
 * Adaptador HTTP/JSON que consume el endpoint privado POST /ai/v1/predecir-demanda
 * desplegado por Fabricio en FastAPI + ASGI/Uvicorn.
 */
@Component
public class FastApiForecastClientImpl implements AiForecastClientPort {

    private final RestClient aiRestClient;

    public FastApiForecastClientImpl(RestClient aiRestClient) {
        this.aiRestClient = aiRestClient;
    }

    @Override
    public RespuestaPronosticoDto predecirDemanda(SolicitudFastApiPronosticoDto solicitud) {
        try {
            return aiRestClient.post()
                    .uri("/ai/v1/predecir-demanda")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(solicitud)
                    .retrieve()
                    .body(RespuestaPronosticoDto.class);
        } catch (Exception ex) {
            // Si el contenedor de IA aún no está levantado o hay timeout, devolvemos estado controlado
            return new RespuestaPronosticoDto(
                    "service_unavailable",
                    solicitud.productId(),
                    solicitud.horizonDays(),
                    null,
                    null,
                    "none",
                    "El servicio de IA no responde en este momento: " + ex.getMessage());
        }
    }
}