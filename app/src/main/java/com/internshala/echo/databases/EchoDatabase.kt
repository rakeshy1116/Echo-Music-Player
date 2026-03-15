package com.internshala.echo.databases

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.internshala.echo.Songs
import com.internshala.echo.databases.Echodatabase.Staticated.COLUMN_ID
import com.internshala.echo.databases.Echodatabase.Staticated.COLUMN_SONG_ARTIST
import com.internshala.echo.databases.Echodatabase.Staticated.COLUMN_SONG_PATH
import com.internshala.echo.databases.Echodatabase.Staticated.COLUMN_SONG_TITLE
import com.internshala.echo.databases.Echodatabase.Staticated.TABLE_NAME

class Echodatabase : SQLiteOpenHelper {

    var _songsList = ArrayList<Songs>()


    object Staticated {
        var DB_VERSION = 1
        val DB_NAME = "Favourite DataBase"
        val TABLE_NAME = "Favourite Table"
        val COLUMN_ID = "SongID"
        val COLUMN_SONG_ARTIST = "SongArtist"
        val COLUMN_SONG_TITLE = "SongTitle"
        val COLUMN_SONG_PATH = "SongPath"
    }


    override fun onCreate(sqliteDatabase: SQLiteDatabase?) {
        sqliteDatabase?.execSQL("CREATE TABLE " + TABLE_NAME + "( " + COLUMN_ID + " INTEGER," + COLUMN_SONG_ARTIST + " STRING," + COLUMN_SONG_TITLE +
                " STRING," + COLUMN_SONG_PATH + " STRING);")
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
    }

    constructor(context: Context?, name: String?, factory: SQLiteDatabase.CursorFactory?, version: Int)
            : super(context, name, factory, version)

    constructor(context: Context?) : super(context, Staticated.DB_NAME, null, Staticated.DB_VERSION)


    fun storeAsFavourite(id: Int?, artist: String?, songTitle: String?, path: String?) {
        val db = this.writableDatabase

        var contentValues = ContentValues()

        contentValues.put(COLUMN_ID, id)
        contentValues.put(COLUMN_SONG_ARTIST, artist)
        contentValues.put(COLUMN_SONG_TITLE, songTitle)
        contentValues.put(COLUMN_SONG_PATH, path)

        db.insert(TABLE_NAME, null, contentValues)
        db.close()

    }

    fun queryDBList(): ArrayList<Songs>? {
        val db = this.readableDatabase
        val cSor = db.query(TABLE_NAME, null, null, null, null, null, null)
        try {
            if (cSor.moveToFirst()) {
                do {
                    val _id = cSor.getInt(cSor.getColumnIndexOrThrow(Staticated.COLUMN_ID))
                    val _artist = cSor.getString(cSor.getColumnIndexOrThrow(Staticated.COLUMN_SONG_ARTIST))
                    val _title = cSor.getString(cSor.getColumnIndexOrThrow(Staticated.COLUMN_SONG_TITLE))
                    val _songPath = cSor.getString(cSor.getColumnIndexOrThrow(Staticated.COLUMN_SONG_PATH))
                    _songsList.add(Songs(_id.toLong(), _title, _artist, _songPath, 0))
                } while (cSor.moveToNext())
            } else {
                return null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            cSor.close()
        }
        return _songsList
    }

    fun checkifIdExists(_id: Int): Boolean {
        val db = this.readableDatabase
        // Use parameterized query to prevent SQL injection
        val cSor = db.query(TABLE_NAME, arrayOf(COLUMN_ID), "$COLUMN_ID = ?", arrayOf(_id.toString()), null, null, null)
        try {
            return cSor.moveToFirst()
        } finally {
            cSor.close()
        }
    }

    fun deleteFavourite(_id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(_id.toString()))
        db.close()
    }

    fun checkSize(): Int {
        val db = this.readableDatabase
        val cSor = db.query(TABLE_NAME, arrayOf(COLUMN_ID), null, null, null, null, null)
        try {
            return cSor.count
        } finally {
            cSor.close()
        }
    }
}
