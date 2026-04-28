package com.example.smartsecurityapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.database.*

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var alertList: ArrayList<AlertModel>
    private lateinit var adapter: AlertAdapter
    private lateinit var dbRef: DatabaseReference

    private var lastSmsTime = 0L   // ✅ prevent SMS spam

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        Log.d("TEST", "HistoryActivity Started")

        checkSMSPermission()

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        alertList = ArrayList()
        adapter = AlertAdapter(alertList)
        recyclerView.adapter = adapter

        dbRef = FirebaseDatabase.getInstance().getReference("alerts")

        dbRef.addChildEventListener(object : ChildEventListener {

            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {

                val alert = snapshot.getValue(AlertModel::class.java)

                if (alert != null) {

                    Log.d("FIREBASE_DEBUG", "New alert: ${alert.type}")

                    // ✅ Add to top
                    alertList.add(0, alert)
                    adapter.notifyItemInserted(0)
                    recyclerView.scrollToPosition(0)

                    // 🚨 Send SMS for BOTH THEFT + UNKNOWN
                    if (alert.type == "THEFT" || alert.type == "UNKNOWN" || alert.type == "WEAPON") {
                        sendSMSAlert(alert.type)
                    }
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {
                Log.e("FIREBASE_ERROR", error.message)
            }
        })
    }

    // ✅ Prevent SMS spam (1 min cooldown)
    private fun canSendSMS(): Boolean {
        val now = System.currentTimeMillis()
        return if (now - lastSmsTime > 60000) {
            lastSmsTime = now
            true
        } else {
            false
        }
    }

    // ✅ SMS Permission
    private fun checkSMSPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.SEND_SMS),
                1
            )
        }
    }

    // 🚨 SMS FUNCTION (UPDATED)
    private fun sendSMSAlert(type: String?) {

        val policeNumber = "9539196717"

        val message = when (type) {
            "UNKNOWN" -> "⚠ ALERT: Unknown person detected! Please check immediately."
            "THEFT" -> "🚨 ALERT: Theft detected! Please take action."
            else -> "⚠ ALERT: Security issue detected!"
        }

        try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(policeNumber, null, message, null, null)

            Toast.makeText(this, "SMS sent", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Log.e("SMS_ERROR", e.message.toString())
            Toast.makeText(this, "SMS failed", Toast.LENGTH_SHORT).show()
        }
    }
}