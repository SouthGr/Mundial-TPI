using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace MundialApi.Migrations
{
    /// <inheritdoc />
    public partial class UsuarioDemo : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.InsertData(
                table: "Usuarios",
                columns: new[] { "Id", "Email", "Nombre", "PasswordHash", "Rol" },
                values: new object[] { 1, "demo@mundial.com", "Usuario Demo", "sin-hash-temporal", "Cliente" });
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DeleteData(
                table: "Usuarios",
                keyColumn: "Id",
                keyValue: 1);
        }
    }
}
