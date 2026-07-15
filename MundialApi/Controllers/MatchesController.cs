using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MundialApi.Data;
using MundialApi.Models;

namespace MundialApi.Controllers;

public record PartidoRequest(string Rival1, string Rival2, DateTime Fecha, int EstadioId);

[ApiController]
[Route("api/matches")]
public class MatchesController : ControllerBase
{
    private readonly ApplicationDbContext _context;

    public MatchesController(ApplicationDbContext context)
    {
        _context = context;
    }

    // GET /api/matches
    [HttpGet]
    public async Task<IActionResult> GetMatches()
    {
        var partidos = await _context.Partidos
            .Include(p => p.Estadio)
            .OrderBy(p => p.Fecha)
            .Select(p => new
            {
                p.Id,
                p.Rival1,
                p.Rival2,
                p.Fecha,
                Estadio = new
                {
                    p.Estadio!.Id,
                    p.Estadio.Nombre,
                    p.Estadio.Ciudad,
                    p.Estadio.Capacidad
                },
                EntradasVendidas = p.Tickets.Count
            })
            .ToListAsync();

        return Ok(partidos);
    }

    // GET /api/matches/{id}
    [HttpGet("{id}")]
    public async Task<IActionResult> GetMatch(int id)
    {
        var partido = await _context.Partidos
            .Include(p => p.Estadio)
            .Where(p => p.Id == id)
            .Select(p => new
            {
                p.Id,
                p.Rival1,
                p.Rival2,
                p.Fecha,
                Estadio = new
                {
                    p.Estadio!.Id,
                    p.Estadio.Nombre,
                    p.Estadio.Ciudad,
                    p.Estadio.Capacidad
                },
                EntradasVendidas = p.Tickets.Count,
                EntradasDisponibles = p.Estadio.Capacidad - p.Tickets.Count
            })
            .FirstOrDefaultAsync();

        if (partido is null)
            return NotFound(new { mensaje = $"No existe el partido con id {id}." });

        return Ok(partido);
    }

    // ------------------------------------------------------------------
    // Endpoints de administración (solo rol Admin)
    // ------------------------------------------------------------------

    // POST /api/matches
    [Authorize(Roles = "Admin")]
    [HttpPost]
    public async Task<IActionResult> CrearPartido(PartidoRequest request)
    {
        var error = await ValidarPartido(request);
        if (error is not null) return error;

        var partido = new Partido
        {
            Rival1 = request.Rival1.Trim(),
            Rival2 = request.Rival2.Trim(),
            Fecha = request.Fecha,
            EstadioId = request.EstadioId
        };

        _context.Partidos.Add(partido);
        await _context.SaveChangesAsync();

        return CreatedAtAction(nameof(GetMatch), new { id = partido.Id }, partido);
    }

    // PUT /api/matches/{id}
    [Authorize(Roles = "Admin")]
    [HttpPut("{id}")]
    public async Task<IActionResult> ModificarPartido(int id, PartidoRequest request)
    {
        var partido = await _context.Partidos.FindAsync(id);
        if (partido is null)
            return NotFound(new { mensaje = $"No existe el partido con id {id}." });

        var error = await ValidarPartido(request);
        if (error is not null) return error;

        partido.Rival1 = request.Rival1.Trim();
        partido.Rival2 = request.Rival2.Trim();
        partido.Fecha = request.Fecha;
        partido.EstadioId = request.EstadioId;

        await _context.SaveChangesAsync();
        return Ok(partido);
    }

    // DELETE /api/matches/{id}
    [Authorize(Roles = "Admin")]
    [HttpDelete("{id}")]
    public async Task<IActionResult> EliminarPartido(int id)
    {
        var partido = await _context.Partidos.FindAsync(id);
        if (partido is null)
            return NotFound(new { mensaje = $"No existe el partido con id {id}." });

        _context.Partidos.Remove(partido);
        await _context.SaveChangesAsync();
        return NoContent();
    }

    private async Task<IActionResult?> ValidarPartido(PartidoRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Rival1) || string.IsNullOrWhiteSpace(request.Rival2))
            return BadRequest(new { mensaje = "Los dos rivales son obligatorios." });

        if (!await _context.Estadios.AnyAsync(e => e.Id == request.EstadioId))
            return BadRequest(new { mensaje = $"No existe el estadio con id {request.EstadioId}." });

        return null;
    }
}
