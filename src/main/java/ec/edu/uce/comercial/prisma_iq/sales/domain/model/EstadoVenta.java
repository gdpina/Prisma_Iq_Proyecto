package ec.edu.uce.comercial.prisma_iq.sales.domain.model;

/**
 * Estados posibles de una venta.
 * Las ventas ANULADA se conservan en base de datos para auditoría,
 * pero el motor de IA las excluye del cálculo de demanda real.
 */
public enum EstadoVenta {
    COMPLETADA,
    ANULADA
}