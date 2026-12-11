package com.example.boardinghousemaintenancetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class StaffDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_staff_dashboard)

        val welcomeText = findViewById<TextView>(R.id.staffWelcomeText)
        val assignedJobsButton = findViewById<Button>(R.id.viewAssignedJobsButton)
        val logoutButton = findViewById<Button>(R.id.staffLogoutButton)

        loadWelcomeName(welcomeText)

        assignedJobsButton.setOnClickListener {
            Toast.makeText(this, "Assigned Jobs screen will be connected next.", Toast.LENGTH_SHORT).show()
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