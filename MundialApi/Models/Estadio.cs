namespace MundialApi.Models;

public class Estadio
{
    public int Id { get; set; }
    public string Nombre { get; set; } = string.Empty;
    public string Ciudad { get; set; } = string.Empty;
    public int Capacidad { get; set; }

    public List<Partido> Partidos { get; set; } = new();
}
