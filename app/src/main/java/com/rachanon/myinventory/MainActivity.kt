package com.rachanon.myinventory

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var editName: TextInputEditText
    private lateinit var editPrice: TextInputEditText
    private lateinit var editQuantity: TextInputEditText
    private lateinit var btnAdd: Button
    private lateinit var listView: ListView

    private var productDataList = ArrayList<Map<String, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        editName = findViewById(R.id.edit_name)
        editPrice = findViewById(R.id.edit_price)
        editQuantity = findViewById(R.id.edit_quantity)
        btnAdd = findViewById(R.id.btn_add)
        listView = findViewById(R.id.list_view)

        // ปุ่มเพิ่มข้อมูลปกติ
        btnAdd.setOnClickListener {
            val name = editName.text.toString()
            val price = editPrice.text.toString().toDoubleOrNull() ?: 0.0
            val qty = editQuantity.text.toString().toIntOrNull() ?: 0

            if (name.isNotEmpty()) {
                if (dbHelper.insertData(name, price, qty)) {
                    Toast.makeText(this, "เพิ่มสินค้าสำเร็จ", Toast.LENGTH_SHORT).show()
                    clearInputs()
                    displayProducts()
                }
            } else {
                Toast.makeText(this, "กรุณากรอกชื่อสินค้า", Toast.LENGTH_SHORT).show()
            }
        }

        displayProducts()
    }

    // ฟังก์ชัน Resume จะทำงานทุกครั้งที่หน้าจอนี้กลับมาแสดงผล (เช่น กลับมาจากหน้าแก้ไข)
    override fun onResume() {
        super.onResume()
        displayProducts()
    }

    private fun displayProducts() {
        productDataList.clear()
        val cursor: Cursor = dbHelper.getAllData()
        if (cursor.count > 0) {
            while (cursor.moveToNext()) {
                val map = HashMap<String, String>()
                map["id"] = cursor.getString(0)
                map["name"] = cursor.getString(1)
                map["price"] = cursor.getString(2)
                map["qty"] = cursor.getString(3)
                productDataList.add(map)
            }
        }

        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = productDataList.size
            override fun getItem(position: Int) = productDataList[position]
            override fun getItemId(position: Int) = position.toLong()

            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val view = convertView ?: LayoutInflater.from(this@MainActivity)
                    .inflate(R.layout.list_item_product, parent, false)

                val txtName = view.findViewById<TextView>(R.id.txt_product_name)
                val txtDetails = view.findViewById<TextView>(R.id.txt_product_details)
                val btnEdit = view.findViewById<ImageButton>(R.id.btn_item_edit)
                val btnDelete = view.findViewById<ImageButton>(R.id.btn_item_delete)

                val data = productDataList[position]
                txtName.text = data["name"]
                txtDetails.text = "ราคา: ฿${data["price"]} | จำนวน: ${data["qty"]}"

                // แก้ไขตรงนี้: เปลี่ยนจากการเปิด Dialog เป็นการส่ง Intent ไปหน้า EditActivity
                btnEdit.setOnClickListener {
                    val intent = Intent(this@MainActivity, EditActivity::class.java)
                    intent.putExtra("ID", data["id"])
                    intent.putExtra("NAME", data["name"])
                    intent.putExtra("PRICE", data["price"])
                    intent.putExtra("QTY", data["qty"])
                    startActivity(intent)
                }

                // ปุ่มลบข้อมูล
                btnDelete.setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("ยืนยันการลบ")
                        .setMessage("คุณต้องการลบ ${data["name"]} ใช่หรือไม่?")
                        .setPositiveButton("ลบ") { _, _ ->
                            dbHelper.deleteData(data["id"]!!)
                            displayProducts()
                        }
                        .setNegativeButton("ยกเลิก", null)
                        .show()
                }

                return view
            }
        }
        listView.adapter = adapter
    }

    private fun clearInputs() {
        editName.text?.clear()
        editPrice.text?.clear()
        editQuantity.text?.clear()
    }
}