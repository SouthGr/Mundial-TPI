# ⚽ Sistema de Gestión de Entradas — Mundial FIFA 2026

Trabajo Práctico Integrador — TUP Inc.

Plataforma completa para consultar partidos del Mundial FIFA 2026 y comprar entradas,
accesible desde **navegador web** y desde una **app Android**, con un backend común
en .NET que centraliza los datos y la seguridad.

---

## 🏗️ Arquitectura

El sistema sigue una arquitectura **cliente-servidor**: dos clientes (web y mobile)
consumen la misma API REST, que es la única que habla con la base de datos.

```
┌─────────────┐        ┌──────────────┐
│  Web (HTML/ │        │ App Android  │
│  JS/Tailwind│        │ (Kotlin +    │
│  CSS)       │        │  Compose)    │
└──────┬──────┘        └──────┬───────┘
       │    HTTP + JSON       │
       │  (token JWT en las   │
       │  peticiones seguras) │
       ▼                      ▼
┌─────────────────────────────────────┐
│   API REST — ASP.NET Core (.NET 8)  │
│   Controllers + EF Core + JWT       │
└──────────────────┬──────────────────┘
                   ▼
        ┌─────────────────────┐
        │  SQLite (mundial.db)│
        └─────────────────────┘
```

## 🧰 Stack tecnológico

| Capa | Tecnología |
|---|---|
| Base de datos | SQLite manejada con Entity Framework Core (archivo `mundial.db`, sin servidor) |
| Backend | ASP.NET Core Web API (.NET 8) + Swagger |
| Autenticación | Tokens JWT + contraseñas hasheadas con PBKDF2 |
| Frontend web | HTML5 + JavaScript vanilla + Tailwind CSS (vía CDN, sin build) |
| App móvil | Kotlin + Jetpack Compose + Retrofit/Gson |

## 📁 Estructura del repositorio

```
Mundial TPI/
├── MundialApi/        → Backend (API REST + base de datos)
│   ├── Models/        → Entidades: Usuario, Estadio, Partido, Ticket
│   ├── Data/          → ApplicationDbContext (EF Core) + seed data
│   ├── Controllers/   → Auth, Matches, Tickets, Estadios
│   ├── Services/      → PasswordHelper (PBKDF2) y TokenService (JWT)
│   └── Migrations/    → Migraciones de EF Core
├── web/               → Frontend web
│   ├── index.html     → Listado de partidos + modal de compra
│   ├── login.html     → Inicio de sesión
│   ├── register.html  → Registro de usuarios
│   ├── admin.html     → Panel de administración (solo rol Admin)
│   └── *.js           → app.js, auth.js, admin.js
└── MundialApp/        → App Android (abrir esta carpeta en Android Studio)
    └── app/src/main/java/com/tupinc/mundialapp/
        ├── data/      → Retrofit, modelos y SesionManager (SharedPreferences)
        ├── ui/        → Pantallas: Login, Registro, Detalle, Mis Tickets
        └── MainActivity.kt → Listado de partidos + navegación
```

## 🗄️ Modelo de datos

- **Usuario**: Id, Nombre, Email (único), PasswordHash, Rol (`Cliente` o `Admin`)
- **Estadio**: Id, Nombre, Ciudad, Capacidad
- **Partido**: Id, Rival1, Rival2, Fecha, EstadioId → *pertenece a un Estadio*
- **Ticket**: Id, PartidoId, UsuarioId, Ubicacion, FechaCompra → *une Usuario y Partido*

La base se crea sola al iniciar la API (migraciones automáticas) y viene precargada
con 3 estadios, 5 partidos y los usuarios de prueba.

## 🔌 Endpoints de la API

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/matches` | — | Lista de partidos con estadio y entradas vendidas |
| GET | `/api/matches/{id}` | — | Detalle de un partido (incluye disponibles) |
| GET | `/api/estadios` | — | Lista de estadios |
| POST | `/api/auth/register` | — | Crea un usuario y devuelve token JWT |
| POST | `/api/auth/login` | — | Valida credenciales y devuelve token JWT |
| POST | `/api/tickets` | 🔒 Token | Compra una entrada (el usuario sale del token) |
| GET | `/api/tickets/user/{id}` | 🔒 Token | Tickets del usuario (solo propios; admin ve todos) |
| POST | `/api/matches` | 🔒 Admin | Crear partido |
| PUT | `/api/matches/{id}` | 🔒 Admin | Modificar partido |
| DELETE | `/api/matches/{id}` | 🔒 Admin | Eliminar partido |

Los endpoints protegidos requieren la cabecera `Authorization: Bearer <token>`.

## 🔐 Seguridad

- Las contraseñas **nunca se guardan en texto plano**: se hashean con PBKDF2
  (100.000 iteraciones + salt aleatorio por usuario).
- Al iniciar sesión la API firma un **token JWT** (validez: 8 horas) que incluye
  el id, nombre y rol del usuario.
- La compra de tickets toma el usuario **del token**, no del JSON: nadie puede
  comprar a nombre de otro.
- El CRUD de partidos exige el rol `Admin` (devuelve `403` a un cliente común).
- La web guarda el token en `localStorage`; la app Android en `SharedPreferences`
  (con un interceptor de Retrofit que lo adjunta automáticamente).

## 🚀 Cómo correr el sistema

### Requisitos

- [.NET SDK 8.0](https://dotnet.microsoft.com/download/dotnet/8.0)
- Un navegador web
- [Android Studio](https://developer.android.com/studio) (solo para la app móvil)
- [ngrok](https://ngrok.com/download) (solo para probar la app en un celular físico)

### 1. Backend

```bash
cd MundialApi
dotnet run
```

La API queda en **http://localhost:5046** y crea/actualiza la base sola.
Swagger para probar los endpoints: **http://localhost:5046/swagger**
(usá el botón *Authorize* pegando el token que devuelve el login).

### 2. Frontend web

Con la API corriendo, abrí **`web/index.html`** directamente en el navegador
(doble clic, no necesita servidor). Desde ahí podés registrarte, iniciar sesión,
comprar entradas y — si entrás como admin — acceder al panel de administración.

### 3. App Android

1. Abrí la carpeta **`MundialApp`** en Android Studio y esperá la sincronización.
2. Con la API corriendo, ejecutá la app en un **emulador** (Run ▶).
   Ya está configurada para llegar a tu PC: usa `http://10.0.2.2:5046/`,
   que es la IP con la que el emulador ve al `localhost` de tu máquina.

**¿Celular físico?** El teléfono no puede ver tu `localhost`, ahí entra ngrok:

```bash
ngrok http 5046
```

Copiá la URL HTTPS que genera (ej: `https://xxxx.ngrok-free.app/`) y reemplazá
`BASE_URL` en `MundialApp/.../data/ApiService.kt`, recompilá y listo.

## 👤 Usuarios de prueba

| Email | Contraseña | Rol |
|---|---|---|
| `admin@mundial.com` | `Admin123!` | Admin (puede gestionar partidos) |
| `demo@mundial.com` | `Demo123!` | Cliente |

También podés registrar usuarios nuevos desde la web o la app (quedan como Cliente).

## ✅ Correspondencia con las partes del TP

| Parte | Consigna | Implementación |
|---|---|---|
| 1 | Frontend web: visualización de partidos | `web/index.html` + `app.js` (fetch + DOM) |
| 2 | Compra de tickets (front + back) | Modal de compra + `POST /api/tickets` |
| 3 | Autenticación | `AuthController`, JWT, endpoints protegidos |
| 4 | BD y administración | EF Core + SQLite, `admin.html`, CRUD de partidos |
| 5 | Mobile: listado de partidos | `MainActivity.kt` (LazyColumn + Retrofit) |
| 6 | Mobile: autenticación | `PantallasAuth.kt` + `SesionManager` |
| 7 | Mobile: compra de tickets | `PantallaDetalle.kt` + `PantallaMisTickets.kt` |

## 🔄 Flujo completo de una compra (ejemplo)

1. El usuario abre la web o la app → `GET /api/matches` → ve los partidos.
2. Se registra o inicia sesión → `POST /api/auth/login` → recibe el token JWT,
   que queda guardado (localStorage / SharedPreferences).
3. Elige partido y ubicación → `POST /api/tickets` con `Authorization: Bearer <token>`.
4. La API valida el token, controla la capacidad del estadio y registra el ticket.
5. El usuario consulta sus compras → `GET /api/tickets/user/{id}`.
