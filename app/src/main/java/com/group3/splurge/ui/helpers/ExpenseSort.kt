package com.group3.splurge.ui.helpers

import com.group3.splurge.data.local.entities.Expense

val expenseDisplayComparator: Comparator<Expense> =
    compareByDescending<Expense> { it.date }
        .thenByDescending { it.createdAt }
        .thenByDescending { it.expenseId }

fun List<Expense>.sortedForDisplay(): List<Expense> = sortedWith(expenseDisplayComparator)
