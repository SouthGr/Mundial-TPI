using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using MundialApi.Data;
using MundialApi.Models;
using MundialApi.Services;

namespace MundialApi.Controllers;

public record RegistroRequest(string Nombre, string Email, string Password);
public record LoginRequest(string Email, string Password);

[ApiController]
[Route("api/auth")]
public class AuthController : ControllerBase
{
    private readonly ApplicationDbContext _context;
    private readonly TokenService _tokenService;

    public AuthController(ApplicationDbContext context, TokenService tokenService)
    {
        _context = context;
        _tokenService = tokenService;
    }

    // POST /api/auth/register
    [HttpPost("register")]
    public async Task<IActionResult> Register(RegistroRequest request)
    {
        if (string.IsNullOrWhiteSpace(request.Nombre) ||
            string.IsNullOrWhiteSpace(request.Email) ||
            string.IsNullOrWhiteSpace(request.Password))
            return BadRequest(new { mensaje = "Nombre, email y contraseña son obligatorios." });

        if (request.Password.Length < 6)
            return BadRequest(new { mensaje = "La contraseña debe tener al menos 6 caracteres." });

        var email = request.Email.Trim().ToLowerInvariant();

        if (await _context.Usuarios.AnyAsync(u => u.Email == email))
            return BadRequest(new { mensaje = "Ya existe un usuario registrado con ese email." });

        var usuario = new Usuario
        {
            Nombre = request.Nombre.Trim(),
            Email = email,
            PasswordHash = PasswordHelper.Hash(request.Password),
            Rol = "Cliente"
        };

        _context.Usuarios.Add(usuario);
        await _context.SaveChangesAsync();

        var token = _tokenService.GenerarToken(usuario);
        return Ok(new { token, usuario = new { usuario.Id, usuario.Nombre, usuario.Email, usuario.Rol } });
    }

    // POST /api/auth/login
    [HttpPost("login")]
    public async Task<IActionResult> Login(LoginRequest request)
    {
        var email = (request.Email ?? "").Trim().ToLowerInvariant();
        var usuario = await _context.Usuarios.FirstOrDefaultAsync(u => u.Email == email);

        if (usuario is null || !PasswordHelper.Verify(request.Password ?? "", usuario.PasswordHash))
            return Unauthorized(new { mensaje = "Email o contraseña incorrectos." });

        var token = _tokenService.GenerarToken(usuario);
        return Ok(new { token, usuario = new { usuario.Id, usuario.Nombre, usuario.Email, usuario.Rol } });
    }
}
