using MHikeMauiApp.Models;
using MHikeMauiApp.Services;

namespace MHikeMauiApp
{
    public partial class MainPage : ContentPage
    {
        private readonly DatabaseService _dbService;

        public MainPage()
        {
            InitializeComponent();
            _dbService = new DatabaseService();
        }

        protected override async void OnAppearing()
        {
            base.OnAppearing();
            await RefreshHikeListAsync();
        }

        private async Task RefreshHikeListAsync()
        {
            var hikes = await _dbService.GetHikesAsync();
            collectionViewHikes.ItemsSource = hikes;
        }

        private async void OnSaveHikeClicked(object? sender, EventArgs e)
        {
            if (string.IsNullOrWhiteSpace(entryName.Text) || string.IsNullOrWhiteSpace(entryLocation.Text))
            {
                await DisplayAlertAsync("Validation Error", "Please fill in all required fields!", "OK");
                return;
            }

            double.TryParse(entryLength.Text, out double length);

            var hike = new Hike
            {
                Name = entryName.Text.Trim(),
                Location = entryLocation.Text.Trim(),
                Date = datePickerHike.Date ?? DateTime.Now,
                ParkingAvailable = switchParking.IsToggled,
                Length = length,
                Difficulty = pickerDifficulty.SelectedItem?.ToString() ?? "Easy",
                Description = editorDescription.Text?.Trim()
            };

            await _dbService.SaveHikeAsync(hike);
            await DisplayAlertAsync("Success", "Hike saved to SQLite database successfully!", "OK");

            ClearInputForm();
            await RefreshHikeListAsync();
        }

        private async void OnDeleteHikeClicked(object? sender, EventArgs e)
        {
            var button = sender as Button;
            var hike = button?.CommandParameter as Hike;

            if (hike != null)
            {
                bool confirm = await DisplayAlertAsync("Confirm Delete", $"Delete '{hike.Name}'?", "Yes", "No");
                if (confirm)
                {
                    await _dbService.DeleteHikeAsync(hike);
                    await RefreshHikeListAsync();
                }
            }
        }

        private void ClearInputForm()
        {
            entryName.Text = string.Empty;
            entryLocation.Text = string.Empty;
            entryLength.Text = string.Empty;
            editorDescription.Text = string.Empty;
            switchParking.IsToggled = false;
            pickerDifficulty.SelectedIndex = -1;
        }
    }
}