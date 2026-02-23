package com.rachanon.myinventory

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class EditActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var productId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. เปิดโหมด Edge-to-Edge เพื่อให้แอปทำงานกับหน้าจอไร้ขอบได้สมบูรณ์
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit)

        // 2. จัดการระยะห่าง (Padding) เพื่อไม่ให้ Toolbar ถูก Status Bar (เวลา/แบตเตอรี่) บัง
        val rootLayout = findViewById<androidx.coordinatorlayout.widget.CoordinatorLayout>(R.id.edit_root_layout)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)

        val editName = findViewById<TextInputEditText>(R.id.edit_name_new)
        val editPrice = findViewById<TextInputEditText>(R.id.edit_price_new)
        val editQuantity = findViewById<TextInputEditText>(R.id.edit_quantity_new)
        val btnSave = findViewById<Button>(R.id.btn_save_edit)
        val toolbar = findViewById<Toolbar>(R.id.toolbar_edit)

        // ตั้งค่า Toolbar และปุ่มย้อนกลับ (Navigation Icon)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            // เมื่อกดไอคอนย้อนกลับ ให้ปิดหน้าปัจจุบัน
            finish()
        }

        // รับค่าข้อมูลเดิมที่ส่งมาจากหน้าหลัก (MainActivity)
        productId = intent.getStringExtra("ID")
        editName.setText(intent.getStringExtra("NAME"))
        editPrice.setText(intent.getStringExtra("PRICE"))
        editQuantity.setText(intent.getStringExtra("QTY"))

        // ฟังก์ชันบันทึกข้อมูลใหม่
        btnSave.setOnClickListener {
            val name = editName.text.toString().trim()
            val priceStr = editPrice.text.toString()
            val qtyStr = editQuantity.text.toString()

            // ตรวจสอบข้อมูลเบื้องต้น
            if (name.isNotEmpty() && priceStr.isNotEmpty() && qtyStr.isNotEmpty() && productId != null) {
                val price = priceStr.toDoubleOrNull() ?: 0.0
                val qty = qtyStr.toIntOrNull() ?: 0

                val success = dbHelper.updateData(productId!!, name, price, qty)
                if (success) {
                    Toast.makeText(this, "อัปเดตข้อมูลสำเร็จ", Toast.LENGTH_SHORT).show()
                    finish() // บันทึกเสร็จแล้วปิดหน้านี้เพื่อกลับไปหน้าหลัก
                } else {
                    Toast.makeText(this, "เกิดข้อผิดพลาดในการบันทึก", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            }
        }
    }
}