package ec.edu.uce.comercial.prisma_iq.chat.domain.port;

import ec.edu.uce.comercial.prisma_iq.chat.application.dto.RespuestaFastApiAsesorDto;
import ec.edu.uce.comercial.prisma_iq.chat.application.dto.SolicitudFastApiAsesorDto;

/**
 * Puerto del dominio que abstrae la llamada al endpoint /ai/v1/asesor de Fabricio.
 */
public interface AiAdvisorClientPort {
    RespuestaFastApiAsesorDto consultarAsesor(SolicitudFastApiAsesorDto solicitud);
}