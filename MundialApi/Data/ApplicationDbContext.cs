using Microsoft.EntityFrameworkCore;
using MundialApi.Models;

namespace MundialApi.Data;

public class ApplicationDbContext : DbContext
{
    public ApplicationDbContext(DbContextOptions<ApplicationDbContext> options)
        : base(options)
    {
    }

    public DbSet<Usuario> Usuarios => Set<Usuario>();
    public DbSet<Estadio> Estadios => Set<Estadio>();
    public DbSet<Partido> Partidos => Set<Partido>();
    public DbSet<Ticket> Tickets => Set<Ticket>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        base.OnModelCreating(modelBuilder);

        modelBuilder.Entity<Usuario>()
            .HasIndex(u => u.Email)
            .IsUnique();

        // Usuario de prueba para testear compras antes de implementar el registro (Día 4)
        modelBuilder.Entity<Usuario>().HasData(
            new Usuario { Id = 1, Nombre = "Usuario Demo", Email = "demo@mundial.com", PasswordHash = "sin-hash-temporal", Rol = "Cliente" }
        );

        // Seed data: 3 estadios y 5 partidos de ejemplo
        modelBuilder.Entity<Estadio>().HasData(
            new Estadio { Id = 1, Nombre = "Estadio Azteca", Ciudad = "Ciudad de México", Capacidad = 87000 },
            new Estadio { Id = 2, Nombre = "MetLife Stadium", Ciudad = "Nueva York", Capacidad = 82500 },
            new Estadio { Id = 3, Nombre = "SoFi Stadium", Ciudad = "Los Ángeles", Capacidad = 70240 }
        );

        modelBuilder.Entity<Partido>().HasData(
            new Partido { Id = 1, Rival1 = "México", Rival2 = "Sudáfrica", Fecha = new DateTime(2026, 6, 11, 20, 0, 0), EstadioId = 1 },
            new Partido { Id = 2, Rival1 = "Argentina", Rival2 = "Japón", Fecha = new DateTime(2026, 6, 12, 18, 0, 0), EstadioId = 2 },
            new Partido { Id = 3, Rival1 = "Brasil", Rival2 = "Marruecos", Fecha = new DateTime(2026, 6, 13, 17, 0, 0), EstadioId = 3 },
            new Partido { Id = 4, Rival1 = "Francia", Rival2 = "Estados Unidos", Fecha = new DateTime(2026, 6, 14, 21, 0, 0), EstadioId = 2 },
            new Partido { Id = 5, Rival1 = "España", Rival2 = "Uruguay", Fecha = new DateTime(2026, 6, 15, 19, 0, 0), EstadioId = 1 }
        );
    }
}
