const DB_NAME = 'PrismaIqOfflineDB';
const DB_VERSION = 2;
const STORE_VENTAS = 'ventas_pendientes';
const STORE_CATALOGO = 'catalogo_local';

function abrirBaseLocal() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = (event) => {
      const db = event.target.result;
      if (!db.objectStoreNames.contains(STORE_VENTAS)) {
        db.createObjectStore(STORE_VENTAS, { keyPath: 'saleId' });
      }
      if (!db.objectStoreNames.contains(STORE_CATALOGO)) {
        db.createObjectStore(STORE_CATALOGO, { keyPath: 'productId' });
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

async function guardarVentaLocal(businessId, branchId, items) {
  const db = await abrirBaseLocal();
  const listaItems = Array.isArray(items) ? items : [items];

  const venta = {
    saleId: crypto.randomUUID(),
    businessId,
    branchId,
    fechaHora: new Date().toISOString(),
    origenOffline: true,
    items: listaItems.map((it) => ({
      productId: it.productId,
      cantidad: Number(it.cantidad),
      precioUnitario: Number(it.precioUnitario)
    }))
  };

  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_VENTAS, 'readwrite');
    tx.objectStore(STORE_VENTAS).put(venta);
    tx.oncomplete = () => resolve(venta);
    tx.onerror = () => reject(tx.error);
  });
}

async function obtenerVentasPendientes() {
  const db = await abrirBaseLocal();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_VENTAS, 'readonly');
    const req = tx.objectStore(STORE_VENTAS).getAll();
    req.onsuccess = () => resolve(req.result || []);
    req.onerror = () => reject(req.error);
  });
}

async function eliminarVentasConfirmadas(saleIds) {
  const db = await abrirBaseLocal();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_VENTAS, 'readwrite');
    const store = tx.objectStore(STORE_VENTAS);
    saleIds.forEach((id) => store.delete(id));
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

async function guardarCatalogoLocal(productos) {
  const db = await abrirBaseLocal();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_CATALOGO, 'readwrite');
    const store = tx.objectStore(STORE_CATALOGO);
    store.clear();
    (productos || []).forEach((p) => {
      if (p && p.productId) store.put(p);
    });
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

async function obtenerCatalogoLocal() {
  const db = await abrirBaseLocal();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE_CATALOGO, 'readonly');
    const req = tx.objectStore(STORE_CATALOGO).getAll();
    req.onsuccess = () => resolve(req.result || []);
    req.onerror = () => reject(req.error);
  });
}