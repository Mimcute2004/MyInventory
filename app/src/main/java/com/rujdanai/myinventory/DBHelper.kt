package com.rujdanai.myinventory
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "Inventory.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT," +
                    "price REAL," +
                    "quantity INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS products")
        onCreate(db)
    }

    fun insertProduct(name: String, price: Double, quantity: Int) {
        val db = writableDatabase
        val values = ContentValues()
        values.put("name", name)
        values.put("price", price)
        values.put("quantity", quantity)
        db.insert("products", null, values)
    }

    fun getAllProducts(): MutableList<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM products", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val name = cursor.getString(1)
                val price = cursor.getDouble(2)
                val quantity = cursor.getInt(3)

                list.add("$id | $name | ราคา $price | จำนวน $quantity")
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    fun deleteProduct(id: Int) {
        val db = writableDatabase
        db.delete("products", "id=?", arrayOf(id.toString()))
    }

    fun updateProduct(id: Int, name: String, price: Double, quantity: Int) {
        val db = writableDatabase
        val values = ContentValues()
        values.put("name", name)
        values.put("price", price)
        values.put("quantity", quantity)

        db.update("products", values, "id=?", arrayOf(id.toString()))
    }
}