package com.example.boardinghousemaintenancetracker

enum class UserRole(val value: String) {
    TENANT("Tenant"),
    PROPERTY_MANAGER("Manager"),
    MAINTENANCE_STAFF("Staff");

    companion object {
        fun fromString(value: String): UserRole? {
            return values().find {
                it.value.equals(value, ignoreCase = true)
            }
        }
    }
}