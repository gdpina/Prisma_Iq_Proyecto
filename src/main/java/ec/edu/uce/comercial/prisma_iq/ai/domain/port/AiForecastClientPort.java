package ec.edu.uce.comercial.prisma_iq.ai.domain.port;

import ec.edu.uce.comercial.prisma_iq.ai.application.dto.RespuestaPronosticoDto;
import ec.edu.uce.comercial.prisma_iq.ai.application.dto.SolicitudFastApiPronosticoDto;

/**
 * Puerto del dominio que abstrae la comunicación con el motor de predicción de demanda.
 */
public interface AiForecastClientPort {
    RespuestaPronosticoDto predecirDemanda(SolicitudFastApiPronosticoDto solicitud);
}