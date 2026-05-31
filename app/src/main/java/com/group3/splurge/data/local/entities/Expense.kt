package com.group3.splurge.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.OffsetDateTime

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = arrayOf("category_id"),
            childColumns = arrayOf("category_id"),
            onUpdate = ForeignKey.CASCADE,
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Expense(
    @ColumnInfo(name = "expense_id")
    @PrimaryKey(autoGenerate = true)
    val expenseId: Int,

    @ColumnInfo(name = "category_id")
    val categoryId: Int,

    @ColumnInfo(name = "value")
    val value: Double,

    @ColumnInfo(name = "created_at")
    val createdAt: OffsetDateTime,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "photo_url")
    val photoUrl: String?,

    @ColumnInfo(name = "recurrence")
    val recurrence: Recurrence,

    // The date the user assigns to the expense (when it actually happened).
    // All period/category filtering uses this, not createdAt (the record's creation timestamp).
    // Defaults to createdAt so existing call sites that only set createdAt keep working.
    @ColumnInfo(name = "date")
    val date: OffsetDateTime = createdAt,

    // Optional appointment window for time-bound expenses (e.g. a hair appointment).
    @ColumnInfo(name = "start_time")
    val startTime: OffsetDateTime? = null,

    @ColumnInfo(name = "end_time")
    val endTime: OffsetDateTime? = null
)
