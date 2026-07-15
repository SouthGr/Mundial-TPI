using System.Security.Claims;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MundialApi.Data;
using MundialApi.Models;

namespace MundialApi.Controllers;

public record CompraTicketRequest(int PartidoId, string Ubicacion);

[ApiController]
[Route("api/tickets")]
public class TicketsController : ControllerBase
{
    private readonly ApplicationDbContext _context;

    public TicketsController(ApplicationDbContext context)
    {
        _context = context;
    }

    // Id del usuario autenticado, leído del token JWT
    private int UsuarioIdActual =>
        int.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);

    // POST /api/tickets (requiere estar autenticado)
    [Authorize]
    [HttpPost]
    public async Task<IActionResult> ComprarTicket(CompraTicketRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Ubicacion))
            return BadRequest(new { mensaje = "La ubicación es obligatoria." });

        var partido = await _context.Partidos
            .Include(p => p.Estadio)
            .FirstOrDefaultAsync(p => p.Id == request.PartidoId);

        if (partido is null)
            return BadRequest(new { mensaje = $"No existe el partido con id {request.PartidoId}." });

        // Control de capacidad: no vender más entradas que la capacidad del estadio
        var vendidas = await _context.Tickets.CountAsync(t => t.PartidoId == partido.Id);
        if (vendidas >= partido.Estadio!.Capacidad)
            return BadRequest(new { mensaje = "No quedan entradas disponibles para este partido." });

        var ticket = new Ticket
        {
            PartidoId = partido.Id,
            UsuarioId = UsuarioIdActual,
            Ubicacion = request.Ubicacion,
            FechaCompra = DateTime.UtcNow
        };

        _context.Tickets.Add(ticket);
        await _context.SaveChangesAsync();

        return CreatedAtAction(nameof(GetTicketsDeUsuario), new { usuarioId = ticket.UsuarioId }, new
        {
            ticket.Id,
            ticket.PartidoId,
            Partido = $"{partido.Rival1} vs {partido.Rival2}",
            Estadio = partido.Estadio.Nombre,
            ticket.UsuarioId,
            ticket.Ubicacion,
            ticket.FechaCompra
        });
    }

    // GET /api/tickets/user/{usuarioId} (requiere estar autenticado)
    [Authorize]
    [HttpGet("user/{usuarioId}")]
    public async Task<IActionResult> GetTicketsDeUsuario(int usuarioId)
    {
        // Un usuario solo puede ver sus propios tickets (el admin puede ver todos)
        if (usuarioId != UsuarioIdActual && !User.IsInRole("Admin"))
            return Forbid();

        var tickets = await _context.Tickets
            .Where(t => t.UsuarioId == usuarioId)
            .Include(t => t.Partido)!.ThenInclude(p => p!.Estadio)
            .OrderByDescending(t => t.FechaCompra)
            .Select(t => new
            {
                t.Id,
                t.PartidoId,
                Partido = $"{t.Partido!.Rival1} vs {t.Partido.Rival2}",
                FechaPartido = t.Partido.Fecha,
                Estadio = t.Partido.Estadio!.Nombre,
                Ciudad = t.Partido.Estadio.Ciudad,
                t.Ubicacion,
                t.FechaCompra
            })
            .ToListAsync();

        return Ok(tickets);
    }
}
