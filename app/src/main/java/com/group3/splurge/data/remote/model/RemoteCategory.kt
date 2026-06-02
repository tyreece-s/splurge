package com.group3.splurge.data.remote.model

import com.group3.splurge.data.local.entities.Category
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCategory(
    @SerialName("category_id") val categoryId: Int,
    @SerialName("user_id") val userId: String,
    val name: String,
    val icon: String,
    val color: String
)

fun Category.toRemote(): RemoteCategory = RemoteCategory(
    categoryId = categoryId,
    userId = userId,
    name = name,
    icon = icon,
    color = color
)

fun RemoteCategory.toLocal(): Category = Category(
    categoryId = categoryId,
    userId = userId,
    name = name,
    icon = icon,
    color = color
)
