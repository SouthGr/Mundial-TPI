using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MundialApi.Data;

namespace MundialApi.Controllers;

[ApiController]
[Route("api/estadios")]
public class EstadiosController : ControllerBase
{
    private readonly ApplicationDbContext _context;

    public EstadiosController(ApplicationDbContext context)
    {
        _context = context;
    }

    // GET /api/estadios
    [HttpGet]
    public async Task<IActionResult> GetEstadios()
    {
        var estadios = await _context.Estadios
            .OrderBy(e => e.Nombre)
            .Select(e => new { e.Id, e.Nombre, e.Ciudad, e.Capacidad })
            .ToListAsync();

        return Ok(estadios);
    }
}
