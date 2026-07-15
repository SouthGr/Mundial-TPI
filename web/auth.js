// Manejo de sesión compartido entre páginas (token JWT en localStorage)
const API_URL = "http://localhost:5046/api";

function guardarSesion(token, usuario) {
  localStorage.setItem("token", token);
  localStorage.setItem("usuario", JSON.stringify(usuario));
}

function obtenerToken() {
  return localStorage.getItem("token");
}

function obtenerUsuario() {
  const datos = localStorage.getItem("usuario");
  return datos ? JSON.parse(datos) : null;
}

function cerrarSesion() {
  localStorage.removeItem("token");
  localStorage.removeItem("usuario");
  window.location.href = "index.html";
}

function estaLogueado() {
  return obtenerToken() !== null;
}

function esAdmin() {
  const usuario = obtenerUsuario();
  return usuario !== null && usuario.rol === "Admin";
}

// Headers con el token para peticiones autenticadas
function headersConToken() {
  return {
    "Content-Type": "application/json",
    "Authorization": `Bearer ${obtenerToken()}`,
  };
}

// Dibuja los botones de sesión en el encabezado de cada página
function renderizarBarraSesion() {
  const contenedor = document.getElementById("barra-sesion");
  if (!contenedor) return;

  if (estaLogueado()) {
    const usuario = obtenerUsuario();
    contenedor.innerHTML = `
      <span class="text-sm text-emerald-100">👤 ${usuario.nombre}</span>
      ${esAdmin() ? '<a href="admin.html" class="text-sm bg-white/20 hover:bg-white/30 px-3 py-1.5 rounded-lg">Panel admin</a>' : ""}
      <button onclick="cerrarSesion()" class="text-sm bg-white/20 hover:bg-white/30 px-3 py-1.5 rounded-lg">Cerrar sesión</button>
    `;
  } else {
    contenedor.innerHTML = `
      <a href="login.html" class="text-sm bg-white/20 hover:bg-white/30 px-3 py-1.5 rounded-lg">Iniciar sesión</a>
      <a href="register.html" class="text-sm bg-white text-emerald-700 font-semibold px-3 py-1.5 rounded-lg hover:bg-emerald-50">Registrarse</a>
    `;
  }
}

document.addEventListener("DOMContentLoaded", renderizarBarraSesion);
