package com.group3.splurge.di

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room seed data — disabled for POE; re-enable [DatabaseModule]'s seed callback when test data is needed.
 */
internal object DatabaseSeed {

    fun run(@Suppress("UNUSED_PARAMETER") db: SupportSQLiteDatabase) {
        // Seed disabled — uncomment implementation below and wire callback in DatabaseModule.
    }
}

/*
 * --- Previous seed (user1/user2 Supabase test accounts) — restore when needed ---
 *
 * See git history for full DatabaseSeed.kt, or uncomment and merge:
 * - DatabaseModule seedCallback (onCreate + onDestructiveMigration)
 * - DatabaseSeed.run() body + helpers (users, categories, expenses, budgets)
 *
 * user1 — user1@gmail.com — 843df96c-aaff-4eec-b77f-92c6e354444b
 * user2 — user2@gmail.com — d3cc2e04-37f9-4f3a-a336-d694d6db1ad8
 */
