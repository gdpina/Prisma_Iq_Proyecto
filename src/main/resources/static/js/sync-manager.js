let sincronizandoCola = false;

function actualizarContadorCola(total) {
  const badge = document.getElementById('cola-badge');
  if (badge) {
    badge.textContent = `Cola offline: ${total}`;
  }
}

async function sincronizarColaOffline() {
  if (sincronizandoCola) return;

  const pendientes = await obtenerVentasPendientes();
  actualizarContadorCola(pendientes.length);

  const token = localStorage.getItem('prisma_jwt_token');
  if (!navigator.onLine || pendientes.length === 0 || !token) return;

  // Limpiar registros corruptos antiguos (por ejemplo items doblemente anidados)
  const validas = [];
  const invalidasIds = [];

  for (const v of pendientes) {
    const primerItem = Array.isArray(v.items) ? v.items[0] : null;
    const formatoValido = v.saleId && v.businessId && v.branchId &&
      primerItem && !Array.isArray(primerItem) && primerItem.productId;

    if (formatoValido) {
      validas.push(v);
    } else if (v.saleId) {
      invalidasIds.push(v.saleId);
    }
  }

  if (invalidasIds.length > 0) {
    await eliminarVentasConfirmadas(invalidasIds);
  }
  if (validas.length === 0) {
    actualizarContadorCola(0);
    return;
  }

  sincronizandoCola = true;
  try {
    // Agrupar ventas pendientes por negocio y sucursal para enviarlas en lote
    const grupos = new Map();
    for (const venta of validas) {
      const clave = `${venta.businessId}::${venta.branchId}`;
      if (!grupos.has(clave)) {
        grupos.set(clave, {
          businessId: venta.businessId,
          branchId: venta.branchId,
          ventasPendientes: []
        });
      }
      grupos.get(clave).ventasPendientes.push({
        saleId: venta.saleId,
        businessId: venta.businessId,
        branchId: venta.branchId,
        fechaHora: venta.fechaHora,
        origenOffline: true,
        items: venta.items
      });
    }

    let totalConfirmadas = 0;

    for (const lote of grupos.values()) {
      try {
        const resp = await fetch('/api/v1/sync/ventas', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(lote)
        });

        const data = await resp.json().catch(() => ({}));

        if (resp.ok && Array.isArray(data.saleIdsConfirmados)) {
          await eliminarVentasConfirmadas(data.saleIdsConfirmados);
          totalConfirmadas += data.saleIdsConfirmados.length;
        } else {
          console.error('Error sincronizando lote offline:', resp.status, data);
          if (typeof mostrarNotificacion === 'function') {
            mostrarNotificacion(
              `Error al sincronizar (${resp.status})`,
              data.error || data.message || 'Verifica stock disponible y permisos de caja.',
              'error'
            );
          }
        }
      } catch (err) {
        console.warn('Sin conexión estable para sincronizar lote:', err);
        break;
      }
    }

    const restantes = await obtenerVentasPendientes();
    actualizarContadorCola(restantes.length);

    if (totalConfirmadas > 0) {
      if (typeof cargarResumenKpi === 'function') cargarResumenKpi();
      if (typeof cargarInventario === 'function') cargarInventario();
      if (typeof mostrarNotificacion === 'function') {
        mostrarNotificacion(
          'Sincronización completa',
          `${totalConfirmadas} venta(s) offline confirmada(s) en PostgreSQL sin duplicados.`,
          'success'
        );
      }
    }
  } finally {
    sincronizandoCola = false;
  }
}

window.addEventListener('online', sincronizarColaOffline);
setInterval(sincronizarColaOffline, 30000);