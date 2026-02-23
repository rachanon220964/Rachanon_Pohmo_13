package com.rachanon.myinventory

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Inventory.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "products"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_PRICE = "price"
        const val COL_QUANTITY = "quantity"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE $TABLE_NAME (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_NAME TEXT, " +
                "$COL_PRICE REAL, " +
                "$COL_QUANTITY INTEGER)")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // --- ฟังก์ชันการทำงาน (CRUD) ---

    // 1. เพิ่มข้อมูล (Create)
    fun insertData(name: String, price: Double, quantity: Int): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_PRICE, price)
            put(COL_QUANTITY, quantity)
        }
        val result = db.insert(TABLE_NAME, null, contentValues)
        return result != -1L
    }

    // 2. ดึงข้อมูลทั้งหมด (Read)
    fun getAllData(): Cursor {
        val db = this.writableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NAME", null)
    }

    // 3. แก้ไขข้อมูล (Update)
    fun updateData(id: String, name: String, price: Double, quantity: Int): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_PRICE, price)
            put(COL_QUANTITY, quantity)
        }
        db.update(TABLE_NAME, contentValues, "$COL_ID = ?", arrayOf(id))
        return true
    }

    // 4. ลบข้อมูล (Delete)
    fun deleteData(id: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id))
    }
}