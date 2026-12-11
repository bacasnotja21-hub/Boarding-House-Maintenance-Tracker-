package com.example.boardinghousemaintenancetracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private val database by lazy {
        FirebaseDatabase.getInstance(DATABASE_URL).reference
    }

    companion object {
        private const val DATABASE_URL =
            "https://boarding-maintenance-tracker-default-rtdb.asia-southeast1.firebasedatabase.app"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val nameInput = findViewById<EditText>(R.id.nameInput)
        val emailInput = findViewById<EditText>(R.id.emailInput)
        val roomNumberInput = findViewById<EditText>(R.id.roomNumberInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordInput =
            findViewById<EditText>(R.id.confirmPasswordInput)

        val createAccountButton =
            findViewById<Button>(R.id.createAccountButton)
        val backToLoginButton =
            findViewById<Button>(R.id.backToLoginButton)

        createAccountButton.setOnClickListener {

            val name = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val roomNumber = roomNumberInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            if (name.isEmpty() || email.isEmpty() ||
                roomNumber.isEmpty() || password.isEmpty() ||
                confirmPassword.isEmpty()
            ) {
                showMessage("Please complete all fields.")
                return@setOnClickListener
            }

            if (password.length < 6) {
                showMessage("Password must contain at least 6 characters.")
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                showMessage("Passwords do not match.")
                return@setOnClickListener
            }

            createAccountButton.isEnabled = false
            createAccountButton.text = "CREATING ACCOUNT..."

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (!task.isSuccessful) {
                        createAccountButton.isEnabled = true
                        createAccountButton.text = "CREATE ACCOUNT"

                        showMessage(
                            task.exception?.localizedMessage
                                ?: "Firebase Authentication failed."
                        )
                        return@addOnCompleteListener
                    }

                    val firebaseUser = auth.currentUser

                    if (firebaseUser == null) {
                        createAccountButton.isEnabled = true
                        createAccountButton.text = "CREATE ACCOUNT"
                        showMessage("Account created, but user ID is unavailable.")
                        return@addOnCompleteListener
                    }

                    val userId = firebaseUser.uid

                    val user = User(
                        userId = userId,
                        name = name,
                        email = email,
                        role = "Tenant",
                        roomNumber = roomNumber,
                        active = true
                    )

                    database.child("users")
                        .child(userId)
                        .setValue(user)
                        .addOnSuccessListener {

                            showMessage("Account and tenant profile saved!")

                            RoleNavigation.openDashboard(
                                this,
                                UserRole.TENANT
                            )

                            finish()
                        }
                        .addOnFailureListener { error ->

                            val databaseError =
                                error.localizedMessage
                                    ?: "Unknown Realtime Database error."

                            // Roll back the newly created Auth account
                            // if its database profile cannot be saved.
                            firebaseUser.delete()
                                .addOnCompleteListener { deleteTask ->

                                    auth.signOut()

                                    createAccountButton.isEnabled = true
                                    createAccountButton.text = "CREATE ACCOUNT"

                                    val message = if (deleteTask.isSuccessful) {
                                        "Profile could not be saved. " +
                                                "The incomplete account was removed. " +
                                                "Database error: $databaseError"
                                    } else {
                                        "Profile could not be saved, and the " +
                                                "Auth account could not be removed. " +
                                                "Database error: $databaseError"
                                    }

                                    showMessage(message)
                                }
                        }
                }
        }

        backToLoginButton.setOnClickListener {
            finish()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
