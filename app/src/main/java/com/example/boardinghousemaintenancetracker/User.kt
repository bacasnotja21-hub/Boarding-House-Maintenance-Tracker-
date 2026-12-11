package com.example.boardinghousemaintenancetracker

data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "Tenant",
    val roomNumber: String = "",
    val active: Boolean = true
) {
    fun getUserRole(): UserRole? {
        return UserRole.fromString(role)
    }
}