using SQLite;
using MHikeMauiApp.Models;

namespace MHikeMauiApp.Services
{
    public class DatabaseService
    {
        private SQLiteAsyncConnection? _database;

        private async Task InitAsync()
        {
            if (_database != null) return;

            var dbPath = Path.Combine(FileSystem.AppDataDirectory, "MHikeDatabase.db3");
            _database = new SQLiteAsyncConnection(dbPath);

            await _database.CreateTableAsync<Hike>();
        }

        public async Task<List<Hike>> GetHikesAsync()
        {
            await InitAsync();
            return await _database!.Table<Hike>().ToListAsync();
        }

        public async Task<int> SaveHikeAsync(Hike hike)
        {
            await InitAsync();
            if (hike.Id != 0)
                return await _database!.UpdateAsync(hike);
            else
                return await _database!.InsertAsync(hike);
        }

        public async Task<int> DeleteHikeAsync(Hike hike)
        {
            await InitAsync();
            return await _database!.DeleteAsync(hike);
        }
    }
}