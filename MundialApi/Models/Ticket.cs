namespace MundialApi.Models;

public class Ticket
{
    public int Id { get; set; }

    public int PartidoId { get; set; }
    public Partido? Partido { get; set; }

    public int UsuarioId { get; set; }
    public Usuario? Usuario { get; set; }

    public string Ubicacion { get; set; } = string.Empty;
    public DateTime FechaCompra { get; set; }
}
