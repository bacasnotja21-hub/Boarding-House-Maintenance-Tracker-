package com.example.stayfix

enum class UserRole(val value: String) {
    TENANT("Tenant"),
    PROPERTY_MANAGER("Manager"),
    MAINTENANCE_STAFF("Staff");

    companion object {
        fun fromString(value: String): UserRole? {
            return entries.find { it.value.equals(value, ignoreCase = true) }
        }
    }
}
