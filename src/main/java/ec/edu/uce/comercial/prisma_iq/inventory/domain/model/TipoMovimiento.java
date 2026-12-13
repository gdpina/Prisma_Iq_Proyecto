package ec.edu.uce.comercial.prisma_iq.inventory.domain.model;

/**
 * Clasifica los tipos de operación que alteran el stock de un producto en una sucursal.
 */
public enum TipoMovimiento {
    ENTRADA,     // Compra a proveedor o conteo de inventario inicial
    VENTA,       // Salida por venta confirmada
    DEVOLUCION,  // Reingreso de mercadería devuelta por cliente
    AJUSTE       // Corrección manual por merma, daño o auditoría física
}