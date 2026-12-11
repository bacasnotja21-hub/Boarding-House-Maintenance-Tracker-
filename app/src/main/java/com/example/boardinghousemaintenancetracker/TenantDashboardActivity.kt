package com.example.boardinghousemaintenancetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class TenantDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_dashboard)

        val welcomeText = findViewById<TextView>(R.id.tenantWelcomeText)
        val createRequestButton = findViewById<Button>(R.id.createRequestButton)
        val myRequestsButton = findViewById<Button>(R.id.myRequestsButton)
        val historyButton = findViewById<Button>(R.id.tenantClosedHistoryButton)
        val logoutButton = findViewById<Button>(R.id.tenantLogoutButton)

        loadWelcomeName(welcomeText)

        createRequestButton.setOnClickListener {
            Toast.makeText(this, "New Request screen will be connected next.", Toast.LENGTH_SHORT).show()
        }

        myRequestsButton.setOnClickListener {
            Toast.makeText(this, "My Requests screen will be connected next.", Toast.LENGTH_SHORT).show()
        }

        historyButton.setOnClickListener {
            Toast.makeText(this, "Closed History screen will be connected next.", Toast.LENGTH_SHORT).show()
        }

        logoutButton.setOnClickListener {
            logout()
        }
    }

    private fun loadWelcomeName(welcomeText: TextView) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(userId)
            .child("name")
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.getValue(String::class.java)
                if (!name.isNullOrBlank()) {
                    welcomeText.text = "Welcome, $name!"
                }
            }
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }
}