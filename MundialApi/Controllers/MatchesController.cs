using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MundialApi.Data;

namespace MundialApi.Controllers;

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
}
