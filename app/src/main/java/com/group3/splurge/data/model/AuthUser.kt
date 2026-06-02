package com.group3.splurge.data.model

/**
 * App-level signed-in user (backed by Supabase Auth).
 * [id] is stored as [com.group3.splurge.data.local.entities.User.userId] in Room.
 */
data class AuthUser(
    val id: String,
    val email: String?,
    val displayName: String?
)
