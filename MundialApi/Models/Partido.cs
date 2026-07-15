namespace MundialApi.Models;

public class Partido
{
    public int Id { get; set; }
    public string Rival1 { get; set; } = string.Empty;
    public string Rival2 { get; set; } = string.Empty;
    public DateTime Fecha { get; set; }

    public int EstadioId { get; set; }
    public Estadio? Estadio { get; set; }

    public List<Ticket> Tickets { get; set; } = new();
}
