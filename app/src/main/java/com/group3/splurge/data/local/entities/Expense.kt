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
    val description: String, // TODO: Change to nullable String?? Description is optional

    @ColumnInfo(name = "photo_url")
    val photoUrl: String, // TODO: Change to nullable String?? Photo is optional

    @ColumnInfo(name = "recurrence")
    val recurrence: Recurrence // TODO: Room cant store enums directly, add a TypeConverter or the field needs to be stored as a String
)
