package com.example.mhikeapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var searchView: SearchView
    private lateinit var btnAddHike: Button
    private lateinit var btnResetDb: Button
    private lateinit var rvHikes: RecyclerView

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: HikeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        searchView = findViewById(R.id.searchView)
        btnAddHike = findViewById(R.id.btnAddHike)
        btnResetDb = findViewById(R.id.btnResetDb)
        rvHikes = findViewById(R.id.rvHikes)

        btnAddHike.setOnClickListener {
            startActivity(Intent(this, AddHikeActivity::class.java))
        }

        btnResetDb.setOnClickListener {
            confirmResetDatabase()
        }

        setupRecyclerView()
        setupSearchView()
    }

    override fun onResume() {
        super.onResume()
        searchView.setQuery("", false)
        adapter.updateData(dbHelper.getAllHikes())
    }

    private fun setupRecyclerView() {
        rvHikes.layoutManager = LinearLayoutManager(this)
        adapter = HikeAdapter(
            hikeList = dbHelper.getAllHikes(),
            onItemClick = { hike ->
                val intent = Intent(this, ObservationActivity::class.java).apply {
                    putExtra("HIKE_ID", hike.id)
                    putExtra("HIKE_NAME", hike.name)
                }
                startActivity(intent)
            },
            onEditClick = { hike ->
                val intent = Intent(this, EditHikeActivity::class.java).apply {
                    putExtra("HIKE_ID", hike.id)
                    putExtra("HIKE_NAME", hike.name)
                    putExtra("HIKE_LOCATION", hike.location)
                    putExtra("HIKE_DATE", hike.date)
                    putExtra("HIKE_PARKING", hike.parking)
                    putExtra("HIKE_LENGTH", hike.length)
                    putExtra("HIKE_DIFFICULTY", hike.difficulty)
                    putExtra("HIKE_DESCRIPTION", hike.description)
                    putExtra("HIKE_WEATHER", hike.weather)
                    putExtra("HIKE_EST_TIME", hike.estimatedTime)
                }
                startActivity(intent)
            },
            onDeleteClick = { hike ->
                confirmDeleteHike(hike)
            }
        )
        rvHikes.adapter = adapter
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText.orEmpty()
                if (query.isEmpty()) {
                    adapter.updateData(dbHelper.getAllHikes())
                } else {
                    adapter.updateData(dbHelper.searchHikes(query))
                }
                return true
            }
        })
    }

    private fun confirmDeleteHike(hike: Hike) {
        AlertDialog.Builder(this)
            .setTitle("Delete Hike")
            .setMessage("Are you sure you want to delete '${hike.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                dbHelper.deleteHike(hike.id)
                adapter.updateData(dbHelper.getAllHikes())
                Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmResetDatabase() {
        AlertDialog.Builder(this)
            .setTitle("Reset All Data")
            .setMessage("This will wipe ALL hikes and observations. Are you sure?")
            .setPositiveButton("Reset All") { _, _ ->
                dbHelper.resetDatabase()
                adapter.updateData(dbHelper.getAllHikes())
                Toast.makeText(this, "Database reset complete", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}