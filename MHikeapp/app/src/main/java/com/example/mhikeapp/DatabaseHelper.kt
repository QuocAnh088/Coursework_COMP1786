package com.example.mhikeapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "MHike.db"
        private const val DATABASE_VERSION = 1

        // HIKES Table
        const val TABLE_HIKES = "hikes"
        const val COLUMN_HIKE_ID = "id"
        const val COLUMN_HIKE_NAME = "name"
        const val COLUMN_HIKE_LOCATION = "location"
        const val COLUMN_HIKE_DATE = "date"
        const val COLUMN_HIKE_PARKING = "parking"
        const val COLUMN_HIKE_LENGTH = "length"
        const val COLUMN_HIKE_DIFFICULTY = "difficulty"
        const val COLUMN_HIKE_DESCRIPTION = "description"
        const val COLUMN_HIKE_WEATHER = "weather"
        const val COLUMN_HIKE_EST_TIME = "estimated_time"

        // OBSERVATIONS Table
        const val TABLE_OBSERVATIONS = "observations"
        const val COLUMN_OBS_ID = "id"
        const val COLUMN_OBS_HIKE_ID = "hike_id"
        const val COLUMN_OBS_NAME = "observation"
        const val COLUMN_OBS_TIME = "time"
        const val COLUMN_OBS_COMMENTS = "comments"
    }

    override fun onConfigure(db: SQLiteDatabase?) {
        super.onConfigure(db)
        db?.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createHikesTable = ("CREATE TABLE $TABLE_HIKES ("
                + "$COLUMN_HIKE_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_HIKE_NAME TEXT NOT NULL, "
                + "$COLUMN_HIKE_LOCATION TEXT NOT NULL, "
                + "$COLUMN_HIKE_DATE TEXT NOT NULL, "
                + "$COLUMN_HIKE_PARKING TEXT NOT NULL, "
                + "$COLUMN_HIKE_LENGTH REAL NOT NULL, "
                + "$COLUMN_HIKE_DIFFICULTY TEXT NOT NULL, "
                + "$COLUMN_HIKE_DESCRIPTION TEXT, "
                + "$COLUMN_HIKE_WEATHER TEXT, "
                + "$COLUMN_HIKE_EST_TIME TEXT)")

        val createObsTable = ("CREATE TABLE $TABLE_OBSERVATIONS ("
                + "$COLUMN_OBS_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_OBS_HIKE_ID INTEGER NOT NULL, "
                + "$COLUMN_OBS_NAME TEXT NOT NULL, "
                + "$COLUMN_OBS_TIME TEXT NOT NULL, "
                + "$COLUMN_OBS_COMMENTS TEXT, "
                + "FOREIGN KEY($COLUMN_OBS_HIKE_ID) REFERENCES $TABLE_HIKES($COLUMN_HIKE_ID) ON DELETE CASCADE)")

        db?.execSQL(createHikesTable)
        db?.execSQL(createObsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_OBSERVATIONS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_HIKES")
        onCreate(db)
    }

    // --- HIKE CRUD ---
    fun insertHike(hike: Hike): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_HIKE_NAME, hike.name)
            put(COLUMN_HIKE_LOCATION, hike.location)
            put(COLUMN_HIKE_DATE, hike.date)
            put(COLUMN_HIKE_PARKING, hike.parking)
            put(COLUMN_HIKE_LENGTH, hike.length)
            put(COLUMN_HIKE_DIFFICULTY, hike.difficulty)
            put(COLUMN_HIKE_DESCRIPTION, hike.description)
            put(COLUMN_HIKE_WEATHER, hike.weather)
            put(COLUMN_HIKE_EST_TIME, hike.estimatedTime)
        }
        val id = db.insert(TABLE_HIKES, null, values)
        db.close()
        return id
    }

    fun getAllHikes(): ArrayList<Hike> {
        val hikeList = ArrayList<Hike>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HIKES ORDER BY $COLUMN_HIKE_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val hike = Hike(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HIKE_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_NAME)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LOCATION)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DATE)),
                    parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_PARKING)),
                    length = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LENGTH)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DIFFICULTY)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DESCRIPTION)),
                    weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_WEATHER)),
                    estimatedTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_EST_TIME))
                )
                hikeList.add(hike)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return hikeList
    }

    fun searchHikes(query: String): ArrayList<Hike> {
        val hikeList = ArrayList<Hike>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_HIKES WHERE $COLUMN_HIKE_NAME LIKE ? ORDER BY $COLUMN_HIKE_ID DESC",
            arrayOf("%$query%")
        )

        if (cursor.moveToFirst()) {
            do {
                val hike = Hike(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HIKE_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_NAME)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LOCATION)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DATE)),
                    parking = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_PARKING)),
                    length = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HIKE_LENGTH)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DIFFICULTY)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_DESCRIPTION)),
                    weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_WEATHER)),
                    estimatedTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HIKE_EST_TIME))
                )
                hikeList.add(hike)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return hikeList
    }

    fun updateHike(hike: Hike): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_HIKE_NAME, hike.name)
            put(COLUMN_HIKE_LOCATION, hike.location)
            put(COLUMN_HIKE_DATE, hike.date)
            put(COLUMN_HIKE_PARKING, hike.parking)
            put(COLUMN_HIKE_LENGTH, hike.length)
            put(COLUMN_HIKE_DIFFICULTY, hike.difficulty)
            put(COLUMN_HIKE_DESCRIPTION, hike.description)
            put(COLUMN_HIKE_WEATHER, hike.weather)
            put(COLUMN_HIKE_EST_TIME, hike.estimatedTime)
        }
        val rows = db.update(TABLE_HIKES, values, "$COLUMN_HIKE_ID = ?", arrayOf(hike.id.toString()))
        db.close()
        return rows
    }

    fun deleteHike(id: Long): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_HIKES, "$COLUMN_HIKE_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }

    fun resetDatabase() {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_OBSERVATIONS")
        db.execSQL("DELETE FROM $TABLE_HIKES")
        db.close()
    }

    // --- OBSERVATION CRUD ---
    fun insertObservation(observation: Observation): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_OBS_HIKE_ID, observation.hikeId)
            put(COLUMN_OBS_NAME, observation.observation)
            put(COLUMN_OBS_TIME, observation.time)
            put(COLUMN_OBS_COMMENTS, observation.comments)
        }
        val id = db.insert(TABLE_OBSERVATIONS, null, values)
        db.close()
        return id
    }

    fun getObservationsByHikeId(hikeId: Long): ArrayList<Observation> {
        val obsList = ArrayList<Observation>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_OBSERVATIONS WHERE $COLUMN_OBS_HIKE_ID = ? ORDER BY $COLUMN_OBS_ID DESC",
            arrayOf(hikeId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                val obs = Observation(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)),
                    hikeId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID)),
                    observation = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_NAME)),
                    time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME)),
                    comments = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS))
                )
                obsList.add(obs)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return obsList
    }

    fun deleteObservation(id: Long): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_OBSERVATIONS, "$COLUMN_OBS_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }
}