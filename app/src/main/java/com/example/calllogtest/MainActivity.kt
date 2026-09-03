package com.example.calllogtest

import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.provider.CallLog
import android.content.ContentValues
import android.content.pm.PackageManager
import android.widget.*
import android.view.ViewGroup

class MainActivity : Activity() {
    private val req = 10
    private lateinit var number: EditText
    private lateinit var duration: EditText
    private lateinit var type: Spinner

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        number = EditText(this).apply {
            hint = "电话号码，例如 13800138000"
            inputType = 3
        }
        duration = EditText(this).apply {
            hint = "通话时长（秒）"
            inputType = 2
            setText("0")
        }
        type = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                arrayOf("来电", "未接来电", "去电"))
        }
        val add = Button(this).apply {
            text = "添加通话记录"
            setOnClickListener { addCall() }
        }
        box.addView(number, LinearLayout.LayoutParams(-1, -2))
        box.addView(type, LinearLayout.LayoutParams(-1, -2))
        box.addView(duration, LinearLayout.LayoutParams(-1, -2))
        box.addView(add, LinearLayout.LayoutParams(-1, -2))
        setContentView(box)
    }

    private fun addCall() {
        if (checkSelfPermission(Manifest.permission.WRITE_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_CALL_LOG), req)
            return
        }
        val n = number.text.toString().trim()
        if (n.isEmpty()) { Toast.makeText(this, "请输入电话号码", Toast.LENGTH_SHORT).show(); return }
        val d = duration.text.toString().toLongOrNull() ?: 0L
        val t = when (type.selectedItemPosition) {
            0 -> CallLog.Calls.INCOMING_TYPE
            1 -> CallLog.Calls.MISSED_TYPE
            else -> CallLog.Calls.OUTGOING_TYPE
        }
        val v = ContentValues().apply {
            put(CallLog.Calls.NUMBER, n)
            put(CallLog.Calls.DATE, System.currentTimeMillis())
            put(CallLog.Calls.DURATION, d)
            put(CallLog.Calls.TYPE, t)
            put(CallLog.Calls.NEW, if (t == CallLog.Calls.MISSED_TYPE) 1 else 0)
        }
        try {
            val uri = contentResolver.insert(CallLog.Calls.CONTENT_URI, v)
            Toast.makeText(this, if (uri != null) "添加成功" else "添加失败", Toast.LENGTH_LONG).show()
        } catch (e: SecurityException) {
            Toast.makeText(this, "系统拒绝写入通话记录：${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
