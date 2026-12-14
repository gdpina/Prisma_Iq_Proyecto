const DB_NAME = 'PrismaIqOfflineDB';
const DB_VERSION = 1;
const STORE_VENTAS = 'ventas_pendientes';

function abrirBaseLocal() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = (event) => {
      const db = event.target.result;
      if (!db.objectStoreNames.contains(STORE_VENTAS)) {
        db.createObjectStore(STORE_VENTAS, { keyPath: 'saleId' });
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

async function guardarVentaLocal(businessId, branchId, item) {
  const db = await abrirBaseLocal();
  const venta = {
    saleId: crypto.randomUUID(),
    businessId,
    branchId,
    fechaHora: new Date().toISOString(),
    origenOffline: true,
    items: [item]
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
    req.onsuccess = () => resolve(req.result);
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