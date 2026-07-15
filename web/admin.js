// Panel de administración: gestión de partidos (solo rol Admin)

// Control de acceso: si no es admin, se lo redirige
if (!estaLogueado() || !esAdmin()) {
  window.location.href = "login.html";
}

const tabla = document.getElementById("tabla-partidos");
const form = document.getElementById("form-partido");
const tituloForm = document.getElementById("titulo-form");
const formError = document.getElementById("form-error");
const selectEstadio = document.getElementById("estadio");
const toast = document.getElementById("toast");

// ------------------------------------------------------------------
// Carga de datos
// ------------------------------------------------------------------

async function cargarEstadios() {
  const respuesta = await fetch(`${API_URL}/estadios`);
  const estadios = await respuesta.json();

  selectEstadio.innerHTML = estadios
    .map((e) => `<option value="${e.id}">${e.nombre} — ${e.ciudad}</option>`)
    .join("");
}

async function cargarPartidos() {
  const respuesta = await fetch(`${API_URL}/matches`);
  const partidos = await respuesta.json();

  tabla.innerHTML = partidos
    .map((p) => {
      const fecha = new Date(p.fecha).toLocaleString("es-AR", {
        day: "2-digit", month: "2-digit", year: "numeric",
        hour: "2-digit", minute: "2-digit",
      });
      return `
        <tr class="border-t border-slate-100">
          <td class="px-4 py-3 font-medium text-slate-800">${p.rival1} vs ${p.rival2}</td>
          <td class="px-4 py-3 text-slate-500">${fecha}</td>
          <td class="px-4 py-3 text-slate-500">${p.estadio.nombre}</td>
          <td class="px-4 py-3 text-right space-x-2">
            <button onclick="editarPartido(${p.id})" class="text-blue-600 hover:underline">Editar</button>
            <button onclick="eliminarPartido(${p.id})" class="text-red-600 hover:underline">Eliminar</button>
          </td>
        </tr>`;
    })
    .join("");

  // Guardamos los partidos para poder precargar el formulario al editar
  window._partidos = partidos;
}

// ------------------------------------------------------------------
// Alta y edición
// ------------------------------------------------------------------

function limpiarFormulario() {
  form.reset();
  document.getElementById("partido-id").value = "";
  tituloForm.textContent = "Nuevo partido";
  formError.classList.add("hidden");
}

function editarPartido(id) {
  const partido = window._partidos.find((p) => p.id === id);
  if (!partido) return;

  document.getElementById("partido-id").value = partido.id;
  document.getElementById("rival1").value = partido.rival1;
  document.getElementById("rival2").value = partido.rival2;
  document.getElementById("fecha").value = partido.fecha.slice(0, 16);
  selectEstadio.value = partido.estadio.id;
  tituloForm.textContent = `Editar partido #${partido.id}`;
}

form.addEventListener("submit", async (e) => {
  e.preventDefault();
  formError.classList.add("hidden");

  const id = document.getElementById("partido-id").value;
  const datos = {
    rival1: document.getElementById("rival1").value,
    rival2: document.getElementById("rival2").value,
    fecha: document.getElementById("fecha").value,
    estadioId: parseInt(selectEstadio.value),
  };

  const url = id ? `${API_URL}/matches/${id}` : `${API_URL}/matches`;
  const metodo = id ? "PUT" : "POST";

  try {
    const respuesta = await fetch(url, {
      method: metodo,
      headers: headersConToken(),
      body: JSON.stringify(datos),
    });

    if (respuesta.status === 401 || respuesta.status === 403) {
      cerrarSesion();
      return;
    }

    if (!respuesta.ok) {
      const error = await respuesta.json();
      formError.textContent = error.mensaje || "No se pudo guardar el partido.";
      formError.classList.remove("hidden");
      return;
    }

    mostrarToast(id ? "✅ Partido actualizado" : "✅ Partido creado");
    limpiarFormulario();
    cargarPartidos();
  } catch {
    formError.textContent = "Error de conexión con el servidor.";
    formError.classList.remove("hidden");
  }
});

// ------------------------------------------------------------------
// Eliminación
// ------------------------------------------------------------------

async function eliminarPartido(id) {
  const partido = window._partidos.find((p) => p.id === id);
  if (!confirm(`¿Eliminar el partido ${partido.rival1} vs ${partido.rival2}?`)) return;

  const respuesta = await fetch(`${API_URL}/matches/${id}`, {
    method: "DELETE",
    headers: headersConToken(),
  });

  if (respuesta.status === 401 || respuesta.status === 403) {
    cerrarSesion();
    return;
  }

  mostrarToast("🗑️ Partido eliminado");
  cargarPartidos();
}

function mostrarToast(mensaje) {
  toast.textContent = mensaje;
  toast.classList.remove("hidden");
  setTimeout(() => toast.classList.add("hidden"), 3000);
}

document.getElementById("btn-limpiar").addEventListener("click", limpiarFormulario);

// Inicio
cargarEstadios();
cargarPartidos();
