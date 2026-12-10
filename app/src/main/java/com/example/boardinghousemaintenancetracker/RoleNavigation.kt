package com.example.stayfix

import android.content.Context
import android.content.Intent

object RoleNavigation {

    fun openDashboard(context: Context, role: UserRole) {

        val destination = when (role) {

            UserRole.TENANT ->
                TenantDashboardActivity::class.java

            UserRole.PROPERTY_MANAGER ->
                ManagerDashboardActivity::class.java

            UserRole.MAINTENANCE_STAFF ->
                StaffDashboardActivity::class.java
        }

        val intent = Intent(context, destination)
        context.startActivity(intent)
    }
}
