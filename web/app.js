// La constante API_URL y el manejo de sesión vienen de auth.js

// Referencias al DOM
const listaPartidos = document.getElementById("lista-partidos");
const estado = document.getElementById("estado");
const modal = document.getElementById("modal-compra");
const modalPartido = document.getElementById("modal-partido");
const modalError = document.getElementById("modal-error");
const formCompra = document.getElementById("form-compra");
const selectUbicacion = document.getElementById("ubicacion");
const btnCancelar = document.getElementById("btn-cancelar");
const toast = document.getElementById("toast");

// Partido seleccionado para la compra en curso
let partidoSeleccionado = null;

// ------------------------------------------------------------------
// Carga y renderizado de partidos
// ------------------------------------------------------------------

async function cargarPartidos() {
  try {
    const respuesta = await fetch(`${API_URL}/matches`);
    if (!respuesta.ok) throw new Error(`Error HTTP ${respuesta.status}`);

    const partidos = await respuesta.json();
    estado.classList.add("hidden");
    renderizarPartidos(partidos);
  } catch (error) {
    estado.textContent =
      "No se pudieron cargar los partidos. Verificá que la API esté corriendo en " + API_URL;
    estado.classList.add("text-red-600");
    console.error(error);
  }
}

function renderizarPartidos(partidos) {
  listaPartidos.innerHTML = "";

  partidos.forEach((partido) => {
    const fecha = new Date(partido.fecha);
    const fechaTexto = fecha.toLocaleDateString("es-AR", {
      weekday: "long",
      day: "numeric",
      month: "long",
      hour: "2-digit",
      minute: "2-digit",
    });

    const tarjeta = document.createElement("div");
    tarjeta.className =
      "tarjeta-partido bg-white rounded-xl shadow hover:shadow-md transition p-5 flex flex-col gap-3";

    tarjeta.innerHTML = `
      <div class="flex items-center justify-between">
        <span class="text-xs font-semibold uppercase tracking-wide text-emerald-700 bg-emerald-50 px-2 py-1 rounded">
          Fase de grupos
        </span>
        <span class="text-xs text-slate-400">#${partido.id}</span>
      </div>
      <h3 class="text-lg font-bold text-slate-800">
        ${partido.rival1} <span class="text-slate-400 font-normal">vs</span> ${partido.rival2}
      </h3>
      <div class="text-sm text-slate-500 space-y-1">
        <p>📅 ${fechaTexto}</p>
        <p>🏟️ ${partido.estadio.nombre} — ${partido.estadio.ciudad}</p>
        <p>🎟️ Capacidad: ${partido.estadio.capacidad.toLocaleString("es-AR")} · Vendidas: ${partido.entradasVendidas}</p>
      </div>
      <button class="btn-comprar mt-auto bg-emerald-600 hover:bg-emerald-700 text-white font-semibold py-2 rounded-lg transition">
        Comprar entrada
      </button>
    `;

    tarjeta
      .querySelector(".btn-comprar")
      .addEventListener("click", () => abrirModal(partido));

    listaPartidos.appendChild(tarjeta);
  });
}

// ------------------------------------------------------------------
// Modal de compra
// ------------------------------------------------------------------

function abrirModal(partido) {
  // La compra requiere estar autenticado
  if (!estaLogueado()) {
    window.location.href = "login.html";
    return;
  }

  partidoSeleccionado = partido;
  modalPartido.textContent = `${partido.rival1} vs ${partido.rival2} — ${partido.estadio.nombre}`;
  modalError.classList.add("hidden");
  formCompra.reset();
  modal.classList.remove("hidden");
}

function cerrarModal() {
  modal.classList.add("hidden");
  partidoSeleccionado = null;
}

btnCancelar.addEventListener("click", cerrarModal);
modal.addEventListener("click", (e) => {
  if (e.target === modal) cerrarModal();
});

// ------------------------------------------------------------------
// Envío de la compra al backend
// ------------------------------------------------------------------

formCompra.addEventListener("submit", async (e) => {
  e.preventDefault();
  if (!partidoSeleccionado) return;

  const compra = {
    partidoId: partidoSeleccionado.id,
    ubicacion: selectUbicacion.value,
  };

  try {
    const respuesta = await fetch(`${API_URL}/tickets`, {
      method: "POST",
      headers: headersConToken(),
      body: JSON.stringify(compra),
    });

    // Token vencido o inválido: pedir login de nuevo
    if (respuesta.status === 401) {
      cerrarSesion();
      return;
    }

    const datos = await respuesta.json();

    if (!respuesta.ok) {
      modalError.textContent = datos.mensaje || "No se pudo registrar la compra.";
      modalError.classList.remove("hidden");
      return;
    }

    cerrarModal();
    mostrarToast(`✅ Entrada comprada: ${datos.partido} (${datos.ubicacion})`);
    cargarPartidos(); // refresca el contador de vendidas
  } catch (error) {
    modalError.textContent = "Error de conexión con el servidor.";
    modalError.classList.remove("hidden");
    console.error(error);
  }
});

// ------------------------------------------------------------------
// Notificación
// ------------------------------------------------------------------

function mostrarToast(mensaje) {
  toast.textContent = mensaje;
  toast.classList.remove("hidden");
  setTimeout(() => toast.classList.add("hidden"), 4000);
}

// Inicio
cargarPartidos();
