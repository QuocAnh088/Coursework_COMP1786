package com.example.mhikeapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ObservationActivity : AppCompatActivity() {

    private lateinit var tvHikeTitle: TextView
    private lateinit var etObsName: EditText
    private lateinit var etObsComments: EditText
    private lateinit var btnAddObs: Button
    private lateinit var rvObservations: RecyclerView

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ObservationAdapter
    private var hikeId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_observation)

        dbHelper = DatabaseHelper(this)

        tvHikeTitle = findViewById(R.id.tvHikeTitle)
        etObsName = findViewById(R.id.etObsName)
        etObsComments = findViewById(R.id.etObsComments)
        btnAddObs = findViewById(R.id.btnAddObs)
        rvObservations = findViewById(R.id.rvObservations)

        hikeId = intent.getLongExtra("HIKE_ID", -1)
        val hikeName = intent.getStringExtra("HIKE_NAME") ?: "Hike"
        tvHikeTitle.text = "Observations: $hikeName"

        setupRecyclerView()

        btnAddObs.setOnClickListener {
            saveObservation()
        }
    }

    private fun setupRecyclerView() {
        rvObservations.layoutManager = LinearLayoutManager(this)
        adapter = ObservationAdapter(
            obsList = dbHelper.getObservationsByHikeId(hikeId),
            onDeleteClick = { obs ->
                confirmDeleteObs(obs)
            }
        )
        rvObservations.adapter = adapter
    }

    private fun saveObservation() {
        val name = etObsName.text.toString().trim()
        val comments = etObsComments.text.toString().trim().ifEmpty { null }

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter an observation title", Toast.LENGTH_SHORT).show()
            return
        }

        val currentTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        val obs = Observation(
            hikeId = hikeId,
            observation = name,
            time = currentTime,
            comments = comments
        )

        val id = dbHelper.insertObservation(obs)
        if (id > 0) {
            Toast.makeText(this, "Observation added!", Toast.LENGTH_SHORT).show()
            etObsName.text.clear()
            etObsComments.text.clear()
            adapter.updateData(dbHelper.getObservationsByHikeId(hikeId))
        } else {
            Toast.makeText(this, "Failed to add observation", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmDeleteObs(obs: Observation) {
        AlertDialog.Builder(this)
            .setTitle("Delete Observation")
            .setMessage("Are you sure you want to delete this observation?")
            .setPositiveButton("Delete") { _, _ ->
                dbHelper.deleteObservation(obs.id)
                adapter.updateData(dbHelper.getObservationsByHikeId(hikeId))
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}