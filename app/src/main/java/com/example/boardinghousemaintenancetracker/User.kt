package com.example.stayfix

data class User(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val role: UserRole = UserRole.TENANT,
    val roomNumber: String = "",
    val active: Boolean = true
)
