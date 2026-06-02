package com.group3.splurge.data.remote.model

import com.group3.splurge.data.local.entities.Budget
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteBudget(
    @SerialName("budget_id") val budgetId: Int,
    @SerialName("user_id") val userId: String,
    @SerialName("category_id") val categoryId: Int,
    @SerialName("min_value") val minValue: Double,
    @SerialName("max_value") val maxValue: Double,
    val year: Int,
    val month: Int
)

fun Budget.toRemote(userId: String): RemoteBudget = RemoteBudget(
    budgetId = budgetId,
    userId = userId,
    categoryId = categoryId,
    minValue = minValue,
    maxValue = maxValue,
    year = year,
    month = month
)

fun RemoteBudget.toLocal(): Budget = Budget(
    budgetId = budgetId,
    categoryId = categoryId,
    minValue = minValue,
    maxValue = maxValue,
    year = year,
    month = month
)
