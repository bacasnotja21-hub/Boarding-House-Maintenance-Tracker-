package com.example.boardinghousemaintenancetracker

object StayFixPermissions {

    fun canCreateRequest(role: UserRole): Boolean {
        return role == UserRole.TENANT
    }

    fun canViewAllRequests(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER
    }

    fun canViewOwnRequests(role: UserRole): Boolean {
        return role == UserRole.TENANT
    }

    fun canViewAssignedJobs(role: UserRole): Boolean {
        return role == UserRole.MAINTENANCE_STAFF
    }

    fun canSetPriority(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER
    }

    fun canAssignStaff(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER
    }

    fun canUpdateProgress(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER ||
                role == UserRole.MAINTENANCE_STAFF
    }

    fun canMarkCompleted(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER ||
                role == UserRole.MAINTENANCE_STAFF
    }

    fun canCloseRequest(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER
    }

    fun canViewClosedHistory(role: UserRole): Boolean {
        return role == UserRole.PROPERTY_MANAGER ||
                role == UserRole.TENANT
    }
}