package ec.edu.uce.comercial.prisma_iq.auth.domain.model;

//Define los niveles de acceso y permisos de los usuarios dentro del sistema.
 
public enum Rol {
    PROPIETARIO, // Acceso total: configuración, paneles de IA, chat y consulta remota
    VENDEDOR,    // Operación en caja principal: registro de ventas, inventario y chat interno
    CONSULTA     // Solo lectura: visualización remota desde celular o PC sin modificar datos
}