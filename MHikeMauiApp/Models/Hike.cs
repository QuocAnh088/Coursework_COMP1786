using SQLite;

namespace MHikeMauiApp.Models
{
    [Table("Hikes")]
    public class Hike
    {
        [PrimaryKey, AutoIncrement]
        public int Id { get; set; }

        [NotNull]
        public string Name { get; set; } = string.Empty;

        [NotNull]
        public string Location { get; set; } = string.Empty;

        public DateTime Date { get; set; }

        public bool ParkingAvailable { get; set; }

        public double Length { get; set; }

        public string Difficulty { get; set; } = string.Empty;

        public string? Description { get; set; }
    }
}