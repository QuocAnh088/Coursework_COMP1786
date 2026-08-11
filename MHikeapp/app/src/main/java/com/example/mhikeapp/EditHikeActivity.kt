package com.example.mhikeapp

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.net.URL
import java.util.Calendar
import kotlin.concurrent.thread

class EditHikeActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etLocation: EditText
    private lateinit var btnOpenMap: Button // Nút Map
    private lateinit var etDate: EditText
    private lateinit var rgParking: RadioGroup
    private lateinit var rbParkingYes: RadioButton
    private lateinit var rbParkingNo: RadioButton
    private lateinit var etLength: EditText
    private lateinit var spDifficulty: Spinner
    private lateinit var etDescription: EditText
    private lateinit var etWeather: EditText
    private lateinit var btnFetchWeather: Button // Nút Weather
    private lateinit var etEstTime: EditText
    private lateinit var btnUpdate: Button

    private lateinit var dbHelper: DatabaseHelper
    private var hikeId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_hike)

        dbHelper = DatabaseHelper(this)

        etName = findViewById(R.id.etEditName)
        etLocation = findViewById(R.id.etEditLocation)
        btnOpenMap = findViewById(R.id.btnEditOpenMap) // Ánh xạ nút Map
        etDate = findViewById(R.id.etEditDate)
        rgParking = findViewById(R.id.rgEditParking)
        rbParkingYes = findViewById(R.id.rbEditParkingYes)
        rbParkingNo = findViewById(R.id.rbEditParkingNo)
        etLength = findViewById(R.id.etEditLength)
        spDifficulty = findViewById(R.id.spEditDifficulty)
        etDescription = findViewById(R.id.etEditDescription)
        etWeather = findViewById(R.id.etEditWeather)
        btnFetchWeather = findViewById(R.id.btnEditFetchWeather) // Ánh xạ nút Weather
        etEstTime = findViewById(R.id.etEditEstTime)
        btnUpdate = findViewById(R.id.btnUpdate)

        val difficulties = arrayOf("Easy", "Medium", "High")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, difficulties)
        spDifficulty.adapter = adapter

        // Lấy dữ liệu truyền từ MainActivity sang
        hikeId = intent.getLongExtra("HIKE_ID", -1)
        etName.setText(intent.getStringExtra("HIKE_NAME"))
        etLocation.setText(intent.getStringExtra("HIKE_LOCATION"))
        etDate.setText(intent.getStringExtra("HIKE_DATE"))
        etLength.setText(intent.getDoubleExtra("HIKE_LENGTH", 0.0).toString())
        etDescription.setText(intent.getStringExtra("HIKE_DESCRIPTION"))
        etWeather.setText(intent.getStringExtra("HIKE_WEATHER"))
        etEstTime.setText(intent.getStringExtra("HIKE_EST_TIME"))

        val parking = intent.getStringExtra("HIKE_PARKING")
        if (parking == "Yes") rbParkingYes.isChecked = true else rbParkingNo.isChecked = true

        val difficulty = intent.getStringExtra("HIKE_DIFFICULTY")
        val diffPosition = difficulties.indexOf(difficulty)
        if (diffPosition >= 0) spDifficulty.setSelection(diffPosition)

        // 1. MỞ GOOGLE MAPS XEM VỊ TRÍ
        btnOpenMap.setOnClickListener {
            val location = etLocation.text.toString().trim()
            if (location.isEmpty()) {
                Toast.makeText(this, "Please enter Location first!", Toast.LENGTH_SHORT).show()
            } else {
                openGoogleMap(location)
            }
        }

        // 2. CHỌN NGÀY TỪ LỊCH
        etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                etDate.setText("$selectedDay/${selectedMonth + 1}/$selectedYear")
            }, year, month, day).show()
        }

        // 3. GỌI API LẤY THỜI TIẾT TỰ ĐỘNG
        btnFetchWeather.setOnClickListener {
            val location = etLocation.text.toString().trim()
            if (location.isEmpty()) {
                Toast.makeText(this, "Please enter Location first!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Fetching weather...", Toast.LENGTH_SHORT).show()
                thread {
                    try {
                        val formattedLocation = location.replace(" ", "+")
                        val result = URL("https://wttr.in/$formattedLocation?format=%C+%t").readText()
                        runOnUiThread {
                            etWeather.setText(result)
                            Toast.makeText(this, "Weather updated!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this, "Could not fetch weather for this location", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

        // 4. CẬP NHẬT CHUYẾN ĐI
        btnUpdate.setOnClickListener {
            updateHike()
        }
    }

    private fun openGoogleMap(location: String) {
        val gmmIntentUri = Uri.parse("geo:0,0?q=${Uri.encode(location)}")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(location)}")
            startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    private fun updateHike() {
        val name = etName.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val date = etDate.text.toString().trim()
        val parking = if (rbParkingYes.isChecked) "Yes" else "No"
        val lengthStr = etLength.text.toString().trim()
        val difficulty = spDifficulty.selectedItem.toString()
        val description = etDescription.text.toString().trim().ifEmpty { null }
        val weather = etWeather.text.toString().trim().ifEmpty { null }
        val estTime = etEstTime.text.toString().trim().ifEmpty { null }

        if (name.isEmpty() || location.isEmpty() || date.isEmpty() || lengthStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val length = lengthStr.toDoubleOrNull()
        if (length == null || length <= 0) {
            Toast.makeText(this, "Length must be a valid number", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedHike = Hike(
            id = hikeId,
            name = name,
            location = location,
            date = date,
            parking = parking,
            length = length,
            difficulty = difficulty,
            description = description,
            weather = weather,
            estimatedTime = estTime
        )

        val rows = dbHelper.updateHike(updatedHike)
        if (rows > 0) {
            Toast.makeText(this, "Hike updated successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to update hike.", Toast.LENGTH_SHORT).show()
        }
    }
}