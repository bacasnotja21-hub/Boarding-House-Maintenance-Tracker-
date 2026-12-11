package com.example.boardinghousemaintenancetracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val database by lazy {
        FirebaseDatabase.getInstance().reference
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        auth = FirebaseAuth.getInstance()

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerButton = findViewById<Button>(R.id.registerButton)

        registerButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        loginButton.setOnClickListener {

            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please enter your email and password.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            loginButton.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {

                        val userId = auth.currentUser?.uid

                        if (userId == null) {
                            loginButton.isEnabled = true
                            auth.signOut()
                            Toast.makeText(
                                this,
                                "Unable to identify your account.",
                                Toast.LENGTH_LONG
                            ).show()
                            return@addOnCompleteListener
                        }

                        database.child("users")
                            .child(userId)
                            .get()
                            .addOnSuccessListener { snapshot ->

                                val roleString = snapshot.child("role")
                                    .getValue(String::class.java)

                                val active = snapshot.child("active")
                                    .getValue(Boolean::class.java) ?: false

                                val role = roleString?.let {
                                    UserRole.fromString(it)
                                }

                                if (!snapshot.exists() || role == null || !active) {
                                    auth.signOut()
                                    loginButton.isEnabled = true

                                    Toast.makeText(
                                        this,
                                        "Account profile is missing, invalid, or inactive.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    return@addOnSuccessListener
                                }

                                RoleNavigation.openDashboard(this, role)
                            }
                            .addOnFailureListener { error ->
                                auth.signOut()
                                loginButton.isEnabled = true

                                Toast.makeText(
                                    this,
                                    "Could not load account: ${error.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                    } else {
                        loginButton.isEnabled = true

                        Toast.makeText(
                            this,
                            task.exception?.message ?: "Login failed.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}