// Sistema global de notificaciones flotantes (Toasts)
function mostrarNotificacion(titulo, mensaje, tipo = 'success') {
  let container = document.getElementById('prisma-toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'prisma-toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  const iconos = { error: '🔒', success: '✅', warn: '⚠️' };
  const toast = document.createElement('div');
  toast.className = `toast-card toast-${tipo}`;
  toast.innerHTML = `
    <div class="toast-icon">${iconos[tipo] || '✨'}</div>
    <div class="toast-body">
      <div class="toast-title">${titulo}</div>
      <div class="toast-msg">${mensaje}</div>
    </div>
    <button type="button" class="toast-close" aria-label="Cerrar">✕</button>
    <div class="toast-progress"></div>
  `;

  toast.querySelector('.toast-close').addEventListener('click', () => toast.remove());
  container.appendChild(toast);

  setTimeout(() => {
    if (toast.parentElement) toast.remove();
  }, 4600);
}

// Evita mostrar múltiples avisos simultáneos si varias peticiones fallan por sesión expirada
let avisoSesionMostrado = false;

// Estado del carrito multi-ítem en Caja
let carritoCaja = [];

function renderizarCarritoCaja() {
  const panel = document.getElementById('carrito-caja-panel');
  const tbody = document.getElementById('tabla-carrito-caja');
  const totalEl = document.getElementById('carrito-total-usd');
  if (!panel || !tbody || !totalEl) return;

  if (carritoCaja.length === 0) {
    panel.style.display = 'none';
    tbody.innerHTML = '';
    totalEl.textContent = '$ 0.00';
    return;
  }

  panel.style.display = 'block';
  let total = 0;

  tbody.innerHTML = carritoCaja.map((item, idx) => {
    const subtotal = item.cantidad * item.precioUnitario;
    total += subtotal;
    return `
      <tr>
        <td><strong>${item.etiqueta}</strong></td>
        <td>${item.cantidad}</td>
        <td>$ ${item.precioUnitario.toFixed(2)}</td>
        <td><strong>$ ${subtotal.toFixed(2)}</strong></td>
        <td>
          <button type="button" class="btn" data-remove-idx="${idx}" style="padding:0.2rem 0.55rem;font-size:0.75rem;background:#dc2626;color:#fff;border-color:transparent;">Quitar</button>
        </td>
      </tr>
    `;
  }).join('');

  totalEl.textContent = `$ ${total.toFixed(2)}`;
}

// Rellena el selector de productos de Caja con el catálogo online o cacheado en IndexedDB
function poblarSelectorProductosCaja(lista) {
  const select = document.getElementById('venta-product-select');
  if (!select) return;

  const activos = (lista || []).filter((p) => p.activo !== false);
  select.innerHTML = '<option value="">-- Elige un producto del catálogo --</option>' +
    activos.map((p) => `
      <option value="${p.productId}" data-precio="${p.precioVenta}" data-label="${p.sku || 'S/N'} · ${p.nombre}">
        ${p.sku || 'S/N'} · ${p.nombre} ($${Number(p.precioVenta).toFixed(2)})
      </option>
    `).join('');

  select.onchange = () => {
    const opt = select.options[select.selectedIndex];
    if (opt && opt.value) {
      document.getElementById('venta-product-id').value = opt.value;
      document.getElementById('venta-precio').value = Number(opt.getAttribute('data-precio') || 0).toFixed(2);
    }
  };
}

// Interceptor global: adjunta automáticamente el token JWT en cada petición /api/
const _originalFetch = window.fetch;
window.fetch = async function (resource, config = {}) {
  const url = typeof resource === 'string' ? resource : resource.url;
  const token = localStorage.getItem('prisma_jwt_token');

  if (url && url.includes('/api/') && token) {
    config.headers = {
      ...(config.headers || {}),
      'Authorization': `Bearer ${token}`
    };
  }

  const response = await _originalFetch(resource, config);

  if ((response.status === 401 || response.status === 403) && url && !url.includes('/api/v1/auth/')) {
    const rolActual = localStorage.getItem('prisma_rol');
    const metodo = (config.method || 'GET').toUpperCase();

    if (rolActual === 'CONSULTA' && metodo !== 'GET') {
      mostrarNotificacion(
        'Modo solo lectura (403)',
        'Tu cuenta con rol CONSULTA no tiene permisos para modificar datos.',
        'error'
      );
    } else if (token) {
      localStorage.removeItem('prisma_jwt_token');
      localStorage.removeItem('prisma_username');
      localStorage.removeItem('prisma_rol');

      const nameEl = document.getElementById('user-display-name');
      const roleEl = document.getElementById('user-display-role');
      const avatarEl = document.getElementById('user-avatar');
      const btnAction = document.getElementById('btn-auth-action');
      const modal = document.getElementById('auth-modal');

      if (nameEl) nameEl.textContent = 'Invitado';
      if (roleEl) roleEl.textContent = 'Sin sesión';
      if (avatarEl) avatarEl.textContent = '??';
      if (btnAction) btnAction.textContent = 'Iniciar Sesión';
      if (modal) modal.classList.remove('hidden');

      if (!avisoSesionMostrado) {
        avisoSesionMostrado = true;
        mostrarNotificacion(
          'Sesión expirada o sin permisos',
          'Vuelve a iniciar sesión para renovar tu token de acceso.',
          'warn'
        );
      }
    }
  }

  return response;
};

document.addEventListener('DOMContentLoaded', () => {
  // 1. Registrar Service Worker para funcionamiento offline
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('/sw.js')
        .then(() => console.log('PRISMAIQ Service Worker activo'))
        .catch((err) => console.warn('Service Worker:', err));
    });
  }

  // 2. Referencias de sesión y contexto
  const authModal = document.getElementById('auth-modal');
  const inputBusiness = document.getElementById('ctx-business-id');
  const inputBranch = document.getElementById('ctx-branch-id');
  const regBusiness = document.getElementById('reg-business-id');
  const regBranch = document.getElementById('reg-branch-id');

  function sincronizarInputsContexto() {
    const bId = localStorage.getItem('prisma_business_id') || '';
    const brId = localStorage.getItem('prisma_branch_id') || '';
    inputBusiness.value = bId;
    inputBranch.value = brId;
    regBusiness.value = bId;
    regBranch.value = brId;
  }

  function actualizarBarraUsuario() {
    const token = localStorage.getItem('prisma_jwt_token');
    const username = localStorage.getItem('prisma_username');
    const rol = localStorage.getItem('prisma_rol');
    const btnAction = document.getElementById('btn-auth-action');

    if (token && username) {
      document.getElementById('user-display-name').textContent = username;
      document.getElementById('user-display-role').textContent = `Rol: ${rol}`;
      document.getElementById('user-avatar').textContent = username.slice(0, 2).toUpperCase();
      btnAction.textContent = 'Cerrar Sesión';
      authModal.classList.add('hidden');
    } else {
      document.getElementById('user-display-name').textContent = 'Invitado';
      document.getElementById('user-display-role').textContent = 'Sin sesión';
      document.getElementById('user-avatar').textContent = '??';
      btnAction.textContent = 'Iniciar Sesión';
      authModal.classList.remove('hidden');
    }
  }

  sincronizarInputsContexto();
  actualizarBarraUsuario();

  // Pestañas del modal Login / Registro
  document.getElementById('tab-login').addEventListener('click', () => {
    document.getElementById('tab-login').classList.add('active');
    document.getElementById('tab-registro').classList.remove('active');
    document.getElementById('panel-login').style.display = 'block';
    document.getElementById('panel-registro').style.display = 'none';
  });

  document.getElementById('tab-registro').addEventListener('click', () => {
    document.getElementById('tab-registro').classList.add('active');
    document.getElementById('tab-login').classList.remove('active');
    document.getElementById('panel-registro').style.display = 'block';
    document.getElementById('panel-login').style.display = 'none';
  });

  document.getElementById('btn-ir-crear-negocio').addEventListener('click', () => {
    authModal.classList.add('hidden');
    document.querySelector('[data-view="view-config"]').click();
  });

  document.getElementById('btn-auth-action').addEventListener('click', () => {
    const token = localStorage.getItem('prisma_jwt_token');
    if (token) {
      localStorage.removeItem('prisma_jwt_token');
      localStorage.removeItem('prisma_username');
      localStorage.removeItem('prisma_rol');
      avisoSesionMostrado = false;
      actualizarBarraUsuario();
      mostrarNotificacion('Sesión cerrada', 'Has salido de tu cuenta de forma segura.', 'warn');
    } else {
      authModal.classList.remove('hidden');
    }
  });

  function guardarSesionJwt(data) {
    avisoSesionMostrado = false;
    localStorage.setItem('prisma_jwt_token', data.token);
    localStorage.setItem('prisma_username', data.username);
    localStorage.setItem('prisma_rol', data.rol);
    if (data.businessId) localStorage.setItem('prisma_business_id', data.businessId);
    if (data.branchId) localStorage.setItem('prisma_branch_id', data.branchId);
    sincronizarInputsContexto();
    actualizarBarraUsuario();
    mostrarNotificacion(`Bienvenido, ${data.username}`, `Sesión iniciada con rol ${data.rol}.`, 'success');
    cargarResumenKpi();
    cargarProductos();
    if (typeof sincronizarColaOffline === 'function') sincronizarColaOffline();
  }

  function formatearErrorAuth(data, fallback) {
    if (!data || !data.error) return fallback;
    return data.error
      .replace(/^(username|password|businessId|branchId|rol):\s*/gi, '')
      .replace(/\|\s*(username|password|businessId|branchId|rol):\s*/gi, ' • ');
  }

  // POST /api/v1/auth/login
  document.getElementById('btn-login').addEventListener('click', async () => {
    const body = {
      username: document.getElementById('login-username').value.trim(),
      password: document.getElementById('login-password').value
    };
    const resp = await fetch('/api/v1/auth/login', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
    });
    const data = await resp.json().catch(() => ({ error: 'Usuario o contraseña incorrectos.' }));
    if (resp.ok && data.token) {
      guardarSesionJwt(data);
    } else {
      mostrarNotificacion(
        'No se pudo iniciar sesión',
        formatearErrorAuth(data, 'Verifica tu usuario y contraseña.'),
        'error'
      );
    }
  });

  // POST /api/v1/auth/registro
  document.getElementById('btn-registrar-usuario').addEventListener('click', async () => {
    const body = {
      businessId: regBusiness.value.trim(),
      branchId: regBranch.value.trim() || null,
      username: document.getElementById('reg-username').value.trim(),
      password: document.getElementById('reg-password').value,
      rol: document.getElementById('reg-rol').value
    };
    const resp = await fetch('/api/v1/auth/registro', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
    });
    const data = await resp.json().catch(() => ({ error: 'Error al registrar usuario.' }));
    if (resp.ok && data.token) {
      guardarSesionJwt(data);
    } else {
      mostrarNotificacion(
        'Revisa los datos del registro',
        formatearErrorAuth(data, 'Verifica los campos y los UUIDs ingresados.'),
        'error'
      );
    }
  });

  // 3. Navegación lateral entre vistas
  const navButtons = document.querySelectorAll('.nav-item');
  const viewSections = document.querySelectorAll('.view-section');

  navButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      navButtons.forEach((b) => b.classList.remove('active'));
      viewSections.forEach((v) => v.classList.remove('active'));
      btn.classList.add('active');

      const targetId = btn.getAttribute('data-view');
      const targetSection = document.getElementById(targetId);
      if (targetSection) targetSection.classList.add('active');

      if (targetId === 'view-inicio') cargarResumenKpi();
      if (targetId === 'view-productos' || targetId === 'view-ventas') cargarProductos();
      if (targetId === 'view-inventario') cargarInventario();
    });
  });

  // 4. Atajo Ctrl + K para enfocar el buscador
  document.addEventListener('keydown', (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
      e.preventDefault();
      document.getElementById('global-search').focus();
    }
  });

  // 5. Indicadores de conexión, cola offline y catálogo local
  function actualizarEstadoRed() {
    const badge = document.getElementById('red-badge');
    if (navigator.onLine) {
      badge.textContent = 'En línea';
      badge.className = 'pill pill-online';
    } else {
      badge.textContent = 'Sin conexión (Offline)';
      badge.className = 'pill pill-offline';
    }
  }
  window.addEventListener('online', actualizarEstadoRed);
  window.addEventListener('offline', actualizarEstadoRed);
  actualizarEstadoRed();

  if (typeof obtenerVentasPendientes === 'function') {
    obtenerVentasPendientes().then((lista) => {
      document.getElementById('cola-badge').textContent = `Cola offline: ${lista.length}`;
    }).catch((err) => console.warn('Cola offline:', err));
  }

  if (typeof obtenerCatalogoLocal === 'function') {
    obtenerCatalogoLocal().then((locales) => {
      if (locales.length > 0) poblarSelectorProductosCaja(locales);
    }).catch((err) => console.warn('Catálogo local:', err));
  }

  // 6. Configuración: Crear Negocio y guardar IDs
  document.getElementById('btn-crear-negocio').addEventListener('click', async () => {
    const outConfig = document.getElementById('out-config');
    const body = {
      nombre: document.getElementById('cfg-neg-nombre').value.trim(),
      actividad: document.getElementById('cfg-neg-actividad').value.trim(),
      descripcion: 'Negocio registrado desde PRISMAIQ PWA',
      ubicacion: document.getElementById('cfg-neg-ubicacion').value.trim(),
      nombreSucursalMatriz: document.getElementById('cfg-suc-nombre').value.trim()
    };

    try {
      const resp = await fetch('/api/v1/negocios', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
      });
      const data = await resp.json().catch(() => ({}));

      if (resp.ok && data.businessId) {
        localStorage.setItem('prisma_business_id', data.businessId);
        localStorage.setItem('prisma_branch_id', data.branchId);
        sincronizarInputsContexto();

        outConfig.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
            <span class="tag-pill tag-green">🏢 NEGOCIO REGISTRADO</span>
            <span style="font-size:0.8rem;color:#94a3b8;">${body.nombre || 'Empresa Activa'}</span>
          </div>
          <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
            <div><strong>Business ID:</strong> <code style="color:#38bdf8;">${data.businessId}</code></div>
            <div><strong>Branch ID (Sucursal):</strong> <code style="color:#a78bfa;">${data.branchId}</code></div>
            <div><strong>Estado:</strong> Identificadores asignados automáticamente en este dispositivo</div>
          </div>
        `;
        mostrarNotificacion('Negocio registrado', 'Se asignaron los UUIDs del negocio y sucursal.', 'success');
        if (!localStorage.getItem('prisma_jwt_token')) {
          document.getElementById('tab-registro').click();
          authModal.classList.remove('hidden');
        }
      } else {
        outConfig.innerHTML = `<span class="tag-pill tag-amber">⚠️ No se pudo crear el negocio</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'Verifica los campos ingresados.'}</span>`;
      }
    } catch (err) {
      outConfig.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de conexión</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
    }
  });

  document.getElementById('btn-guardar-ctx').addEventListener('click', () => {
    const bId = inputBusiness.value.trim();
    const brId = inputBranch.value.trim();
    localStorage.setItem('prisma_business_id', bId);
    localStorage.setItem('prisma_branch_id', brId);
    sincronizarInputsContexto();

    const outConfig = document.getElementById('out-config');
    outConfig.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
        <span class="tag-pill tag-green">✓ CONTEXTO ACTIVO GUARDADO</span>
        <span style="font-size:0.8rem;color:#34d399;">Sincronizado localmente</span>
      </div>
      <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
        <div><strong>Business ID:</strong> <code style="color:#38bdf8;">${bId || 'No definido'}</code></div>
        <div><strong>Branch ID:</strong> <code style="color:#a78bfa;">${brId || 'No definido'}</code></div>
      </div>
    `;
    mostrarNotificacion('Contexto actualizado', 'Business ID y Branch ID guardados localmente.', 'success');
    cargarResumenKpi();
    cargarProductos();
  });

  // 7. Dashboard Inicio & Consulta Remota
  window.cargarResumenKpi = async function () {
    const branchId = inputBranch.value.trim();
    const businessId = inputBusiness.value.trim();
    const token = localStorage.getItem('prisma_jwt_token');
    if (!branchId || !navigator.onLine || !token) return;

    try {
      const [respSync, respProd] = await Promise.all([
        fetch(`/api/v1/sync/consulta-remota/${branchId}`),
        businessId ? fetch(`/api/v1/productos/negocio/${businessId}`) : Promise.resolve(null)
      ]);

      if (respSync.ok) {
        const data = await respSync.json();
        document.getElementById('kpi-ventas-count').textContent = data.totalVentasConfirmadas;
        document.getElementById('kpi-ingresos').textContent = `$ ${Number(data.montoTotalVentas).toFixed(2)}`;
        document.getElementById('kpi-stock-bajo').textContent = data.productosBajoStockMinimo;
        document.getElementById('kpi-sync-time').textContent = new Date(data.ultimaActualizacion).toLocaleString();

        const tbody = document.getElementById('tabla-ultimas-ventas');
        tbody.innerHTML = data.ultimasVentas.map((v) => `
          <tr>
            <td style="font-family:monospace;font-size:0.78rem;">${v.id}</td>
            <td>${new Date(v.fechaHora).toLocaleString()}</td>
            <td><span class="tag-pill tag-violet">${v.origenOffline ? 'Offline Sync' : 'Caja Online'}</span></td>
            <td><span class="tag-pill ${v.estado === 'ANULADA' ? 'tag-amber' : 'tag-green'}">${v.estado}</span></td>
            <td><strong>$ ${Number(v.total).toFixed(2)}</strong></td>
          </tr>
        `).join('') || '<tr><td colspan="5" style="color:var(--text-muted);">Aún no hay ventas registradas.</td></tr>';
      }

      if (respProd && respProd.ok) {
        const prods = await respProd.json();
        document.getElementById('kpi-productos-count').textContent = prods.length;
        if (typeof guardarCatalogoLocal === 'function') await guardarCatalogoLocal(prods);
        poblarSelectorProductosCaja(prods);
      }
    } catch (e) {
      console.warn('Error cargando resumen:', e);
    }
  };

  document.getElementById('btn-refresh-kpi').addEventListener('click', cargarResumenKpi);

  // 8. Productos + Sincronización con IndexedDB para Caja Offline
  async function cargarProductos() {
    const businessId = inputBusiness.value.trim();
    const token = localStorage.getItem('prisma_jwt_token');
    if (!businessId) return;

    let lista = [];
    if (navigator.onLine && token) {
      try {
        const resp = await fetch(`/api/v1/productos/negocio/${businessId}`);
        if (resp.ok) {
          lista = await resp.json();
          if (typeof guardarCatalogoLocal === 'function') await guardarCatalogoLocal(lista);
        }
      } catch (e) {
        console.warn('Cargando catálogo desde IndexedDB:', e);
      }
    }

    if (lista.length === 0 && typeof obtenerCatalogoLocal === 'function') {
      lista = await obtenerCatalogoLocal();
    }

    poblarSelectorProductosCaja(lista);

    const tbody = document.getElementById('tabla-productos');
    if (!tbody) return;
    tbody.innerHTML = lista.map((p) => `
      <tr>
        <td><strong>${p.sku || '-'}</strong></td>
        <td>${p.nombre}</td>
        <td><span class="tag-pill tag-violet">${p.categoria || '-'}</span></td>
        <td style="max-width:240px;font-size:0.8rem;color:#cbd5e1;">${p.descripcion || '-'}</td>
        <td>${p.marca || '-'}</td>
        <td>${p.modeloVariante || '-'}</td>
        <td>${p.unidadMedida}</td>
        <td>$ ${Number(p.costoUnitario || 0).toFixed(2)}</td>
        <td><strong>$ ${Number(p.precioVenta).toFixed(2)}</strong></td>
        <td><span class="tag-pill ${p.activo ? 'tag-green' : 'tag-amber'}">${p.activo ? 'Activo' : 'Inactivo'}</span></td>
        <td style="font-family:monospace;font-size:0.74rem;color:#38bdf8;">${p.productId}</td>
      </tr>
    `).join('') || '<tr><td colspan="11">No hay productos registrados todavía.</td></tr>';
  }

  document.getElementById('btn-crear-producto').addEventListener('click', async () => {
    const descripcion = document.getElementById('prod-desc').value.trim();
    const body = {
      businessId: inputBusiness.value.trim(),
      branchId: inputBranch.value.trim() || null,
      sku: document.getElementById('prod-sku').value.trim(),
      nombre: document.getElementById('prod-nombre').value.trim(),
      categoria: document.getElementById('prod-categoria').value.trim(),
      descripcion,
      caracteristicas: descripcion,
      marca: document.getElementById('prod-marca').value.trim(),
      modeloVariante: document.getElementById('prod-modelo').value.trim(),
      unidadMedida: document.getElementById('prod-unidad').value.trim(),
      costoUnitario: parseFloat(document.getElementById('prod-costo').value) || 0,
      precioVenta: parseFloat(document.getElementById('prod-precio').value),
      activo: document.getElementById('prod-estado').value === 'true',
      stockInicial: parseInt(document.getElementById('prod-stock-ini').value, 10) || 0,
      stockMinimo: parseInt(document.getElementById('prod-stock-min').value, 10) || 5
    };
    const resp = await fetch('/api/v1/productos', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
    });
    if (resp.ok) {
      mostrarNotificacion('Producto creado', 'Artículo e inventario inicial guardados en catálogo.', 'success');
      cargarProductos();
    } else {
      const errData = await resp.json().catch(() => ({}));
      mostrarNotificacion('Error al crear producto', errData.error || 'Verifica el SKU, nombre y precio.', 'error');
    }
  });

  const fileInputCsv = document.getElementById('csv-productos-file');
  document.getElementById('btn-importar-csv').addEventListener('click', () => fileInputCsv.click());

  fileInputCsv.addEventListener('change', async (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const businessId = inputBusiness.value.trim();
    const branchId = inputBranch.value.trim();
    if (!businessId) {
      mostrarNotificacion('Falta contexto', 'Configura primero tu Business ID en Configuración.', 'warn');
      return;
    }

    const texto = await file.text();
    const lineas = texto.split(/\r?\n/).filter((l) => l.trim().length > 0);
    if (lineas.length < 2) return;

    const separador = lineas[0].includes(';') ? ';' : ',';
    const lote = [];

    for (let i = 1; i < lineas.length; i++) {
      const cols = lineas[i].split(separador).map((c) => c.replace(/^"|"$/g, '').trim());
      if (cols.length < 2 || !cols[0]) continue;

      const descCsv = cols[3] || '';
      lote.push({
        businessId,
        branchId: branchId || null,
        sku: cols[0],
        nombre: cols[1],
        categoria: cols[2] || 'General',
        descripcion: descCsv,
        caracteristicas: descCsv,
        marca: cols[4] || '',
        modeloVariante: cols[5] || '',
        unidadMedida: cols[6] || 'UNIDAD',
        stockInicial: parseInt(cols[7], 10) || 0,
        stockMinimo: parseInt(cols[8], 10) || 5,
        costoUnitario: parseFloat((cols[9] || '0').replace(',', '.')) || 0,
        precioVenta: parseFloat((cols[10] || '0').replace(',', '.')) || 0,
        activo: (cols[11] || 'activo').toLowerCase().startsWith('act')
      });
    }

    if (lote.length === 0) return;

    const resp = await fetch('/api/v1/productos/lote', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(lote)
    });
    const data = await resp.json().catch(() => ({}));

    if (resp.ok) {
      mostrarNotificacion('Importación CSV completa', `Se cargaron ${data.length} productos en una sola transacción.`, 'success');
      cargarProductos();
    } else {
      mostrarNotificacion('Error en importación masiva', data.error || 'Verifica SKUs duplicados o formatos numéricos.', 'error');
    }
    fileInputCsv.value = '';
  });

  document.getElementById('btn-listar-productos').addEventListener('click', cargarProductos);

  // 8b. Botones del Carrito Multi-Ítem en Caja
  document.getElementById('btn-agregar-item-carrito')?.addEventListener('click', () => {
    const select = document.getElementById('venta-product-select');
    const productId = document.getElementById('venta-product-id').value.trim();
    const cantidad = parseInt(document.getElementById('venta-cantidad').value || '1', 10);
    const precioUnitario = parseFloat((document.getElementById('venta-precio').value || '0').replace(',', '.'));

    if (!productId || cantidad < 1 || precioUnitario < 0) {
      mostrarNotificacion('Ítem inválido', 'Selecciona un producto válido, cantidad y precio.', 'warn');
      return;
    }

    const opt = select && select.selectedIndex > 0 ? select.options[select.selectedIndex] : null;
    const etiqueta = opt ? opt.getAttribute('data-label') : productId.slice(0, 8);

    const existente = carritoCaja.find((i) => i.productId === productId && i.precioUnitario === precioUnitario);
    if (existente) {
      existente.cantidad += cantidad;
    } else {
      carritoCaja.push({ productId, cantidad, precioUnitario, etiqueta });
    }

    renderizarCarritoCaja();
    mostrarNotificacion('Agregado al carrito', `${cantidad}x ${etiqueta}`, 'success');
  });

  document.getElementById('btn-limpiar-carrito')?.addEventListener('click', () => {
    carritoCaja = [];
    renderizarCarritoCaja();
  });

  document.getElementById('tabla-carrito-caja')?.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-remove-idx]');
    if (!btn) return;
    const idx = parseInt(btn.getAttribute('data-remove-idx'), 10);
    carritoCaja.splice(idx, 1);
    renderizarCarritoCaja();
  });

  // 9. Inventario
  window.cargarInventario = async function () {
    const branchId = inputBranch.value.trim();
    const token = localStorage.getItem('prisma_jwt_token');
    if (!branchId || !token) return;
    const resp = await fetch(`/api/v1/inventario/sucursal/${branchId}`);
    if (!resp.ok) return;
    const lista = await resp.json();
    document.getElementById('inv-kpi-total').textContent = lista.length;
    document.getElementById('inv-kpi-bajo').textContent = lista.filter((i) => i.stockActual <= i.stockMinimo).length;

    document.getElementById('tabla-inventario').innerHTML = lista.map((i) => {
      const bajo = i.stockActual <= i.stockMinimo;
      return `
        <tr>
          <td style="font-family:monospace;font-size:0.78rem;">${i.productId}</td>
          <td><strong>${i.stockActual}</strong></td>
          <td>${i.stockMinimo}</td>
          <td><span class="tag-pill ${bajo ? 'tag-amber' : 'tag-green'}">${bajo ? 'Stock Bajo' : 'Óptimo'}</span></td>
          <td>${new Date(i.updatedAt).toLocaleString()}</td>
        </tr>
      `;
    }).join('') || '<tr><td colspan="5">Sin registros de inventario en esta sucursal.</td></tr>';
  };

  document.getElementById('btn-cargar-inventario').addEventListener('click', cargarInventario);

  document.getElementById('btn-registrar-movimiento').addEventListener('click', async () => {
    const outInventario = document.getElementById('out-inventario');
    const tipoMovimiento = document.getElementById('inv-tipo').value;
    const cantidadMovimiento = parseInt(document.getElementById('inv-cantidad').value, 10);
    const body = {
      businessId: inputBusiness.value.trim(),
      branchId: inputBranch.value.trim(),
      productId: document.getElementById('inv-product-id').value.trim(),
      tipo: tipoMovimiento,
      cantidad: cantidadMovimiento,
      stockMinimo: parseInt(document.getElementById('inv-minimo').value, 10),
      observacion: 'Movimiento desde PWA'
    };

    if (!body.businessId || !body.branchId || !body.productId) {
      mostrarNotificacion('Datos incompletos', 'Ingresa Business ID, Branch ID y Product ID.', 'warn');
      return;
    }

    try {
      const resp = await fetch('/api/v1/inventario/movimientos', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
      });
      const data = await resp.json().catch(() => ({}));
      if (resp.ok) {
        const bajo = data.stockActual <= data.stockMinimo;
        outInventario.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
            <span class="tag-pill ${bajo ? 'tag-amber' : 'tag-green'}">📦 MOVIMIENTO ${tipoMovimiento} (${cantidadMovimiento})</span>
            <strong style="font-size:1.1rem;color:#34d399;">Stock Actual: ${data.stockActual} uds</strong>
          </div>
          <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
            <div><strong>Product ID:</strong> <code style="color:#38bdf8;">${data.productId}</code></div>
            <div><strong>Stock Mínimo Alerta:</strong> ${data.stockMinimo} uds (${bajo ? 'Requiere reposición' : 'Nivel óptimo'})</div>
            <div><strong>Actualizado:</strong> ${new Date(data.updatedAt).toLocaleString()}</div>
          </div>
        `;
        mostrarNotificacion('Inventario actualizado', 'Movimiento registrado en el kardex.', 'success');
        cargarInventario();
      } else {
        outInventario.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error HTTP ${resp.status}</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'No se pudo registrar el movimiento.'}</span>`;
        mostrarNotificacion('Error en inventario', data.error || 'No se pudo registrar el movimiento.', 'error');
      }
    } catch (err) {
      outInventario.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de red</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
      mostrarNotificacion('Sin conexión', 'No se pudo conectar con el servidor.', 'error');
    }
  });

  // 10. Sincronización manual de cola offline, Evidencias y Anulaciones
  document.getElementById('btn-forzar-sync').addEventListener('click', () => {
    if (typeof sincronizarColaOffline === 'function') sincronizarColaOffline();
  });

  document.getElementById('btn-guardar-evidencia')?.addEventListener('click', async () => {
    const businessId = inputBusiness.value.trim();
    const referenciaId = document.getElementById('evidencia-sale-id').value.trim();
    const tipo = document.getElementById('evidencia-tipo').value;
    const descripcion = document.getElementById('evidencia-descripcion').value.trim();
    const archivoUrl = document.getElementById('evidencia-url').value.trim();
    const feedback = document.getElementById('evidencia-feedback');

    if (!businessId || !referenciaId || !descripcion) {
      mostrarNotificacion('Datos incompletos', 'Verifica el Business ID activo, el Sale ID y la descripción.', 'warn');
      return;
    }

    const body = { businessId, referenciaId, tipo, descripcion, archivoUrl: archivoUrl || null };

    try {
      const resp = await fetch('/api/v1/ventas/evidencias', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
      });
      const data = await resp.json().catch(() => ({}));
      if (resp.ok) {
        feedback.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
            <span class="tag-pill tag-violet">📎 EVIDENCIA REGISTRADA</span>
            <span style="font-size:0.8rem;color:#94a3b8;">${data.tipo}</span>
          </div>
          <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
            <div><strong>ID Evidencia:</strong> <code style="color:#38bdf8;">${data.id}</code></div>
            <div><strong>Venta vinculada:</strong> <code style="color:#a78bfa;">${data.referenciaId}</code></div>
            <div><strong>Descripción:</strong> ${data.descripcion}</div>
            ${data.archivoUrl ? `<div><strong>Archivo:</strong> ${data.archivoUrl}</div>` : ''}
            <div><strong>Fecha:</strong> ${new Date(data.fechaRegistro).toLocaleString()}</div>
          </div>
        `;
        mostrarNotificacion('Evidencia guardada', `Respaldo vinculado a la venta ${referenciaId.slice(0, 8)}...`, 'success');
        document.getElementById('evidencia-descripcion').value = '';
        document.getElementById('evidencia-url').value = '';
      } else {
        feedback.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error HTTP ${resp.status}</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'Verifica que el Sale ID exista.'}</span>`;
        mostrarNotificacion('Error al guardar evidencia', 'Verifica que el Sale ID exista y los datos sean válidos.', 'error');
      }
    } catch (err) {
      feedback.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de red</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
      mostrarNotificacion('Sin conexión', 'El registro de evidencias requiere conexión con el servidor.', 'error');
    }
  });

  document.getElementById('btn-anular-venta')?.addEventListener('click', async () => {
    const saleId = document.getElementById('anular-sale-id').value.trim();
    const motivo = document.getElementById('anular-motivo').value.trim() || 'Anulación solicitada en caja';
    const feedback = document.getElementById('anular-feedback');

    if (!saleId) {
      mostrarNotificacion('Falta Sale ID', 'Ingresa el UUID de la venta que deseas anular.', 'warn');
      return;
    }

    try {
      const url = `/api/v1/ventas/${encodeURIComponent(saleId)}/anular?motivo=${encodeURIComponent(motivo)}`;
      const resp = await fetch(url, { method: 'PATCH' });
      const data = await resp.json().catch(() => ({}));

      if (resp.ok) {
        feedback.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
            <span class="tag-pill tag-amber">↩️ VENTA ${data.estado}</span>
            <strong style="font-size:1.05rem;color:#fbbf24;">Monto revertido: $ ${Number(data.total).toFixed(2)}</strong>
          </div>
          <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
            <div><strong>Sale ID:</strong> <code style="color:#38bdf8;">${data.id}</code></div>
            <div><strong>Motivo:</strong> ${motivo}</div>
            <div><strong>Stock:</strong> Unidades reintegradas automáticamente al Kardex</div>
          </div>
        `;
        mostrarNotificacion('Venta anulada', 'Estado actualizado a ANULADA y stock reintegrado al Kardex.', 'success');
        document.getElementById('anular-sale-id').value = '';
        document.getElementById('anular-motivo').value = '';
        cargarInventario();
        cargarResumenKpi();
      } else {
        feedback.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error HTTP ${resp.status}</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'No se pudo anular la venta.'}</span>`;
        mostrarNotificacion('No se pudo anular', 'Verifica que el UUID de la venta sea correcto.', 'error');
      }
    } catch (err) {
      feedback.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de red</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
      mostrarNotificacion('Sin conexión', 'La anulación de ventas requiere conexión con el servidor.', 'error');
    }
  });

  // 11. Predicciones IA
  document.getElementById('btn-pedir-pronostico').addEventListener('click', async () => {
    const outIa = document.getElementById('out-ia');
    const dias = parseInt(document.getElementById('ia-dias').value, 10);
    const body = {
      businessId: inputBusiness.value.trim(),
      branchId: inputBranch.value.trim(),
      productId: document.getElementById('ia-product-id').value.trim(),
      horizonDays: dias
    };

    if (!body.businessId || !body.branchId || !body.productId) {
      mostrarNotificacion('Datos incompletos', 'Ingresa el Product ID a proyectar y verifica tu contexto activo.', 'warn');
      return;
    }

    outIa.innerHTML = `<span style="color:#94a3b8;">Calculando proyección de demanda con IA...</span>`;

    try {
      const resp = await fetch('/api/v1/ia/pronosticos', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
      });
      const data = await resp.json().catch(() => ({}));
      if (!resp.ok) {
        outIa.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error HTTP ${resp.status}</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'No se pudo obtener el pronóstico.'}</span>`;
        return;
      }

      const esOk = (data.status || '').toLowerCase() === 'ok';
      outIa.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
          <span class="tag-pill ${esOk ? 'tag-green' : 'tag-amber'}">✨ PRONÓSTICO ${String(data.status || 'LISTO').toUpperCase()}</span>
          <span style="font-size:0.78rem;color:#a78bfa;">Modelo: ${data.modelVersion || 'demand-v1'}</span>
        </div>
        <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
          <div><strong>Demanda proyectada (${data.horizonDays ?? dias} días):</strong> <span style="color:#38bdf8;font-weight:700;">${data.forecastUnits ?? 'N/D'} unidades</span></div>
          <div><strong>Compra sugerida de reposición:</strong> <span style="color:#34d399;font-weight:700;">${data.suggestedPurchaseUnits ?? 'N/D'} unidades</span></div>
          <div><strong>Análisis:</strong> ${data.explanation || 'Proyección generada según historial de ventas y stock mínimo.'}</div>
        </div>
      `;

      document.getElementById('ia-kpi-dias').textContent = `${dias} días`;
      document.getElementById('ia-kpi-unidades').textContent = data.forecastUnits ?? 'N/D';
      document.getElementById('ia-kpi-compra').textContent = data.suggestedPurchaseUnits ?? 'N/D';
      document.getElementById('ia-kpi-estado').textContent = data.status || 'Error';
      document.getElementById('ia-kpi-version').textContent = data.modelVersion || 'FastAPI';
      document.getElementById('ia-explicacion-box').innerHTML = `
        <div class="insight-badge" style="background:rgba(168,85,247,0.2);color:#c084fc;">✨</div>
        <div>
          <strong>Resultado: ${data.status}</strong>
          <div style="font-size:0.8rem;color:var(--text-muted);margin-top:0.25rem;">${data.explanation || 'Sin detalles'}</div>
        </div>
      `;
      mostrarNotificacion('Predicción generada', 'Pronóstico de demanda actualizado en el panel.', 'success');
    } catch (err) {
      outIa.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de red</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
    }
  });

  // 12. Chat Asesor IA
  document.getElementById('btn-enviar-chat').addEventListener('click', async () => {
    const outChat = document.getElementById('out-chat');
    const canal = document.getElementById('chat-canal').value;
    const question = document.getElementById('chat-pregunta').value.trim();

    if (!question) {
      mostrarNotificacion('Consulta vacía', 'Escribe una pregunta para el Asistente Comercial.', 'warn');
      return;
    }

    const body = {
      businessId: inputBusiness.value.trim(),
      branchId: inputBranch.value.trim(),
      channel: canal,
      question
    };

    outChat.innerHTML = `<span style="color:#94a3b8;">Consultando catálogo y existencias verificables...</span>`;

    try {
      const resp = await fetch('/api/v1/chat/asesor', {
        method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
      });
      const data = await resp.json().catch(() => ({}));

      if (resp.ok) {
        const respuestaTexto = data.message || data.answer || data.respuesta || data.response || 'Respuesta recibida del asesor comercial.';
        const recomendados = Array.isArray(data.recommendedProducts) ? data.recommendedProducts : [];
        const fuentes = Array.isArray(data.sources || data.fuentes) ? (data.sources || data.fuentes) : [];
        const preguntas = Array.isArray(data.followUpQuestions) ? data.followUpQuestions : [];
        const advertencias = Array.isArray(data.warnings) ? data.warnings : [];

        const recHtml = recomendados.length > 0
          ? `<div style="margin-top:0.65rem;font-size:0.8rem;color:#34d399;">
               <strong>Productos recomendados:</strong> ${recomendados.map((p) => typeof p === 'string' ? p : (p.nombre || p.sku || p.productId)).join(' • ')}
             </div>`
          : '';

        const compatHtml = data.compatibilityStatus
          ? `<div style="margin-top:0.35rem;font-size:0.78rem;color:#c084fc;">
               <strong>Compatibilidad:</strong> ${data.compatibilityStatus}
             </div>`
          : '';

        const preguntasHtml = preguntas.length > 0
          ? `<div style="margin-top:0.55rem;font-size:0.78rem;color:#38bdf8;">
               <strong>Para precisar mejor:</strong> ${preguntas.join(' / ')}
             </div>`
          : '';

        const warnHtml = advertencias.length > 0
          ? `<div style="margin-top:0.45rem;font-size:0.78rem;color:#fbbf24;">
               <strong>Advertencias:</strong> ${advertencias.join(' • ')}
             </div>`
          : '';

        const fuentesHtml = fuentes.length > 0
          ? `<div style="margin-top:0.65rem;padding-top:0.55rem;border-top:1px solid rgba(148,163,184,0.18);font-size:0.78rem;color:#94a3b8;">
               <strong>Fuentes verificadas:</strong> ${fuentes.map((f) => typeof f === 'string' ? f : (f.nombre || f.sku || f.productId || JSON.stringify(f))).join(' • ')}
             </div>`
          : '';

        outChat.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.55rem;">
            <span class="tag-pill tag-violet">🤖 RESPUESTA DEL ASESOR IA</span>
            <span style="font-size:0.78rem;color:#38bdf8;">Canal: ${canal === 'staff' ? 'Staff Interno' : 'Cliente Público'}</span>
          </div>
          <div style="font-size:0.86rem;color:#f1f5f9;line-height:1.65;white-space:normal;">
            ${respuestaTexto}
          </div>
          ${recHtml}
          ${compatHtml}
          ${preguntasHtml}
          ${warnHtml}
          ${fuentesHtml}
        `;
      } else {
        outChat.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error HTTP ${resp.status}</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'No se pudo procesar la consulta.'}</span>`;
      }
    } catch (err) {
      outChat.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de red</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
    }
  });

  // 13. Exportar y Restaurar Respaldo JSON (Protegido para ADMIN)
  document.getElementById('btn-exportar-respaldo').addEventListener('click', async () => {
    const outConfig = document.getElementById('out-config');
    const businessId = inputBusiness.value.trim();
    if (!businessId) {
      mostrarNotificacion('Falta Business ID', 'Configura el UUID del negocio antes de exportar.', 'warn');
      return;
    }

    try {
      const resp = await fetch(`/api/v1/respaldos/negocio/${businessId}/exportar`);
      const data = await resp.json().catch(() => ({}));
      if (resp.ok) {
        const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = url;
        enlace.download = `respaldo-prismaiq-${businessId.slice(0, 8)}-${new Date().toISOString().slice(0, 10)}.json`;
        document.body.appendChild(enlace);
        enlace.click();
        enlace.remove();
        URL.revokeObjectURL(url);

        const totalProds = Array.isArray(data.productos) ? data.productos.length : 0;
        const totalVentas = Array.isArray(data.ventas) ? data.ventas.length : 0;
        const totalDetalles = Array.isArray(data.detallesVenta) ? data.detallesVenta.length : 0;
        const totalMovs = Array.isArray(data.movimientos) ? data.movimientos.length : 0;

        outConfig.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
            <span class="tag-pill tag-green">💾 RESPALDO DESCARGADO (.JSON)</span>
            <span style="font-size:0.8rem;color:#34d399;">Formato JSON Íntegro v2.0</span>
          </div>
          <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
            <div><strong>Negocio respaldado:</strong> <code style="color:#38bdf8;">${businessId}</code></div>
            <div><strong>Contenido:</strong> ${totalProds} productos • ${totalVentas} ventas • ${totalDetalles} detalles • ${totalMovs} movimientos</div>
            <div><strong>Fecha de exportación:</strong> ${new Date().toLocaleString()}</div>
          </div>
        `;
        mostrarNotificacion('Respaldo descargado', 'Archivo JSON completo guardado en tu carpeta de Descargas.', 'success');
      } else {
        outConfig.innerHTML = `<span class="tag-pill tag-amber">🔒 Acceso denegado (${resp.status})</span> <span style="font-size:0.82rem;color:#cbd5e1;">Solo usuarios con rol ADMIN pueden exportar respaldos.</span>`;
      }
    } catch (err) {
      outConfig.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error de red</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
    }
  });

  const fileInputRespaldo = document.getElementById('json-respaldo-file');
  document.getElementById('btn-importar-respaldo')?.addEventListener('click', () => fileInputRespaldo.click());

  fileInputRespaldo?.addEventListener('change', async (e) => {
    const file = e.target.files[0];
    if (!file) return;
    const outConfig = document.getElementById('out-config');

    try {
      const contenido = await file.text();
      const respaldoJson = JSON.parse(contenido);

      const resp = await fetch('/api/v1/respaldos/restaurar', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(respaldoJson)
      });
      const data = await resp.json().catch(() => ({}));

      if (resp.ok) {
        outConfig.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
            <span class="tag-pill tag-green">♻️ RESPALDO RESTAURADO</span>
            <span style="font-size:0.8rem;color:#34d399;">Idempotente sin duplicados</span>
          </div>
          <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
            <div><strong>Archivo:</strong> ${file.name}</div>
            <div><strong>Nuevos registros:</strong> ${data.productosRestaurados ?? 0} productos • ${data.ventasRestauradas ?? 0} ventas • ${data.movimientosRestaurados ?? 0} movimientos</div>
          </div>
        `;
        mostrarNotificacion('Restauración exitosa', 'El respaldo comercial fue restaurado sin duplicados.', 'success');
        cargarResumenKpi();
      } else {
        outConfig.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error HTTP ${resp.status}</span> <span style="font-size:0.82rem;color:#cbd5e1;">${data.error || 'No se pudo restaurar el respaldo.'}</span>`;
        mostrarNotificacion('Error al restaurar', data.error || 'Verifica el formato del archivo JSON.', 'error');
      }
    } catch (err) {
      outConfig.innerHTML = `<span class="tag-pill tag-amber">⚠️ Archivo inválido</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
    } finally {
      fileInputRespaldo.value = '';
    }
  });

  // Inicialización al abrir la aplicación
  cargarResumenKpi();
  cargarProductos();
  if (typeof sincronizarColaOffline === 'function') {
    sincronizarColaOffline();
  }
});

// Delegación global para Confirmar Venta (soporta 1 ítem rápido o múltiples ítems en carrito, Online y Offline)
document.addEventListener('click', async (e) => {
  const btn = e.target.closest('#btn-registrar-venta');
  if (!btn) return;

  const businessId = document.getElementById('ctx-business-id')?.value.trim();
  const branchId = document.getElementById('ctx-branch-id')?.value.trim();
  const outCaja = document.getElementById('out-caja');

  // Construimos la lista de ítems desde el carrito o desde el formulario rápido
  let itemsAEnviar = [];
  if (carritoCaja.length > 0) {
    itemsAEnviar = carritoCaja.map(({ productId, cantidad, precioUnitario }) => ({
      productId,
      cantidad,
      precioUnitario
    }));
  } else {
    const productId = document.getElementById('venta-product-id')?.value.trim();
    const cantidad = parseInt(document.getElementById('venta-cantidad')?.value || '1', 10);
    const precioUnitario = parseFloat((document.getElementById('venta-precio')?.value || '0').replace(',', '.'));
    if (productId) {
      itemsAEnviar = [{ productId, cantidad, precioUnitario }];
    }
  }

  if (!businessId || !branchId || itemsAEnviar.length === 0) {
    mostrarNotificacion('Datos incompletos', 'Selecciona un producto del catálogo (o ingresa su UUID) antes de confirmar.', 'warn');
    return;
  }

  const totalEstimado = itemsAEnviar
    .reduce((acc, it) => acc + (it.cantidad * it.precioUnitario), 0)
    .toFixed(2);

  async function encolarVentaOffline() {
    const ventaLocal = await guardarVentaLocal(businessId, branchId, itemsAEnviar);
    const pendientes = await obtenerVentasPendientes();
    if (typeof actualizarContadorCola === 'function') actualizarContadorCola(pendientes.length);

    carritoCaja = [];
    renderizarCarritoCaja();

    outCaja.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
        <span class="tag-pill tag-amber">📴 GUARDADA EN COLA OFFLINE (${itemsAEnviar.length} ítem(s))</span>
        <strong style="font-size:1.1rem;color:#fbbf24;">Total: $ ${totalEstimado}</strong>
      </div>
      <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
        <div><strong>Sale ID (UUID):</strong> <code style="color:#38bdf8;">${ventaLocal.saleId}</code></div>
        <div><strong>Estado:</strong> Pendiente en IndexedDB (se sincronizará automáticamente al volver internet)</div>
      </div>
    `;
    mostrarNotificacion('Venta guardada offline', 'Respaldada en IndexedDB. Se enviará al recuperar conexión.', 'warn');
  }

  btn.disabled = true;
  outCaja.innerHTML = `<span style="color:#94a3b8;">Procesando venta en caja...</span>`;

  try {
    if (!navigator.onLine) {
      await encolarVentaOffline();
      return;
    }

    const resp = await fetch('/api/v1/ventas', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        saleId: crypto.randomUUID(),
        businessId,
        branchId,
        origenOffline: false,
        items: itemsAEnviar
      })
    });
    const data = await resp.json().catch(() => ({}));
    if (!resp.ok) throw new Error(data.error || data.message || `Error HTTP ${resp.status}`);

    carritoCaja = [];
    renderizarCarritoCaja();

    outCaja.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem;">
        <span class="tag-pill tag-green">✓ VENTA ${data.estado} (${itemsAEnviar.length} ítem(s))</span>
        <strong style="font-size:1.15rem;color:#34d399;">Total: $ ${Number(data.total).toFixed(2)}</strong>
      </div>
      <div style="font-size:0.82rem;color:#cbd5e1;line-height:1.6;">
        <div><strong>Sale ID:</strong> <code style="color:#38bdf8;">${data.id}</code></div>
        <div><strong>Fecha:</strong> ${new Date(data.fechaHora).toLocaleString()}</div>
      </div>
    `;
    mostrarNotificacion('Venta confirmada', `Venta #${data.id.slice(0, 8)} registrada por $${data.total}.`, 'success');
    if (typeof cargarResumenKpi === 'function') cargarResumenKpi();
  } catch (err) {
    if (err instanceof TypeError) {
      await encolarVentaOffline();
    } else {
      outCaja.innerHTML = `<span class="tag-pill tag-amber">⚠️ Error en caja</span> <span style="font-size:0.82rem;color:#cbd5e1;">${err.message}</span>`;
      mostrarNotificacion('Error en caja', err.message, 'error');
    }
  } finally {
    btn.disabled = false;
  }
});