package com.example.boardinghousemaintenancetracker

import android.content.Context
import android.content.Intent

object RoleNavigation {

    fun openDashboard(context: Context, role: UserRole) {

        val destination = when (role) {
            UserRole.TENANT -> TenantDashboardActivity::class.java
            UserRole.PROPERTY_MANAGER -> ManagerDashboardActivity::class.java
            UserRole.MAINTENANCE_STAFF -> StaffDashboardActivity::class.java
        }

        val intent = Intent(context, destination).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        context.startActivity(intent)
    }
}