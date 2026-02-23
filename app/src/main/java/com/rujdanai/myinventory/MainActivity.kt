package com.rujdanai.myinventory

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    lateinit var dbHelper: DBHelper
    lateinit var listView: ListView
    lateinit var adapter: ArrayAdapter<String>
    var productList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DBHelper(this)

        val etName = findViewById<EditText>(R.id.etName)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etQuantity = findViewById<EditText>(R.id.etQuantity)
        val btnSave = findViewById<Button>(R.id.btnSave)
        listView = findViewById(R.id.listView)

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
            val quantity = etQuantity.text.toString().toIntOrNull() ?: 0

            dbHelper.insertProduct(name, price, quantity)
            Toast.makeText(this, "บันทึกแล้ว", Toast.LENGTH_SHORT).show()

            etName.text.clear()
            etPrice.text.clear()
            etQuantity.text.clear()

            loadData()
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val selected = productList[position]
            val id = selected.split("|")[0].trim().toInt()

            showUpdateDeleteDialog(id)
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        productList = dbHelper.getAllProducts()
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, productList)
        listView.adapter = adapter
    }

    private fun showUpdateDeleteDialog(id: Int) {
        val options = arrayOf("แก้ไข", "ลบ")

        AlertDialog.Builder(this)
            .setTitle("เลือกการทำงาน")
            .setItems(options) { _, which ->
                if (which == 0) showUpdateDialog(id)
                else {
                    dbHelper.deleteProduct(id)
                    loadData()
                }
            }
            .show()
    }

    private fun showUpdateDialog(id: Int) {
        val dialogView = layoutInflater.inflate(R.layout.activity_main, null)

        val name = dialogView.findViewById<EditText>(R.id.etName)
        val price = dialogView.findViewById<EditText>(R.id.etPrice)
        val quantity = dialogView.findViewById<EditText>(R.id.etQuantity)

        AlertDialog.Builder(this)
            .setTitle("แก้ไขสินค้า")
            .setView(dialogView)
            .setPositiveButton("บันทึก") { _, _ ->
                dbHelper.updateProduct(
                    id,
                    name.text.toString(),
                    price.text.toString().toDouble(),
                    quantity.text.toString().toInt()
                )
                loadData()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }
}