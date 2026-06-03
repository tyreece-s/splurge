package com.group3.splurge.data.remote.model

import com.group3.splurge.data.local.entities.Expense
import com.group3.splurge.data.local.entities.Recurrence
import com.group3.splurge.data.remote.photoUrlForRemoteSync
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime

@Serializable
data class RemoteExpense(
    @SerialName("expense_id") val expenseId: Int,
    @SerialName("user_id") val userId: String,
    @SerialName("category_id") val categoryId: Int,
    val value: Double,
    @SerialName("created_at") val createdAt: String,
    val date: String,
    val description: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    val recurrence: String,
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null
)

fun Expense.toRemote(userId: String): RemoteExpense = RemoteExpense(
    expenseId = expenseId,
    userId = userId,
    categoryId = categoryId,
    value = value,
    createdAt = createdAt.toInstant().toString(),
    date = date.toInstant().toString(),
    description = description,
    photoUrl = photoUrl.photoUrlForRemoteSync(),
    recurrence = recurrence.name,
    startTime = startTime?.toInstant()?.toString(),
    endTime = endTime?.toInstant()?.toString()
)

fun RemoteExpense.toLocal(): Expense = Expense(
    expenseId = expenseId,
    categoryId = categoryId,
    value = value,
    createdAt = OffsetDateTime.parse(createdAt),
    description = description,
    photoUrl = photoUrl,
    recurrence = Recurrence.valueOf(recurrence),
    date = OffsetDateTime.parse(date),
    startTime = startTime?.let { OffsetDateTime.parse(it) },
    endTime = endTime?.let { OffsetDateTime.parse(it) }
)
