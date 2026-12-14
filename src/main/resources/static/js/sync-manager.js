function actualizarContadorCola(total) {
  const badge = document.getElementById('cola-badge');
  if (badge) {
    badge.textContent = `Cola offline: ${total}`;
  }
}

async function sincronizarColaOffline() {
  const pendientes = await obtenerVentasPendientes();
  actualizarContadorCola(pendientes.length);

  if (!navigator.onLine || pendientes.length === 0) return;

  const confirmadas = [];

  for (const venta of pendientes) {
    try {
      const resp = await fetch('/api/v1/ventas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          saleId: venta.saleId,
          businessId: venta.businessId,
          branchId: venta.branchId,
          origenOffline: Boolean(venta.origenOffline),
          items: venta.items
        })
      });

      const data = await resp.json().catch(() => ({}));

      if (resp.ok) {
        confirmadas.push(venta.saleId);
        const outCaja = document.getElementById('out-caja');
        if (outCaja) {
          outCaja.textContent = 'Venta confirmada en servidor:\n' + JSON.stringify(data, null, 2);
        }
      } else {
        console.error('Error al registrar venta:', resp.status, data);
        const outCaja = document.getElementById('out-caja');
        if (outCaja) {
          outCaja.textContent = `Error HTTP ${resp.status}:\n` + JSON.stringify(data, null, 2);
        }
        if (typeof mostrarNotificacion === 'function') {
          mostrarNotificacion(
            `Error en venta (${resp.status})`,
            data.error || data.message || 'Verifica stock disponible y UUID del producto.',
            'error'
          );
        }
      }
    } catch (err) {
      console.warn('Sin conexión estable para enviar venta:', err);
      break;
    }
  }

  if (confirmadas.length > 0) {
    await eliminarVentasConfirmadas(confirmadas);
    const restantes = await obtenerVentasPendientes();
    actualizarContadorCola(restantes.length);
    if (typeof cargarResumenKpi === 'function') cargarResumenKpi();
    if (typeof mostrarNotificacion === 'function') {
      mostrarNotificacion('Sincronización completa', `${confirmadas.length} venta(s) confirmada(s) en PostgreSQL.`, 'success');
    }
  }
}

window.addEventListener('online', sincronizarColaOffline);