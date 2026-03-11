package com.example.expensetrackerapplicaiton.repository

import com.example.expensetrackerapplicaiton.data.Expense
import com.example.expensetrackerapplicaiton.data.ExpenseDao
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {

    val allExpenses: Flow<List<Expense>>  = dao.getAllExpenses()
    val totalIncome: Flow<Double?>        = dao.getTotalIncome()
    val totalExpense: Flow<Double?>       = dao.getTotalExpense()

    suspend fun insertExpense(expense: Expense) = dao.insertExpense(expense)

    suspend fun updateExpense(expense: Expense) = dao.updateExpense(expense)

    suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense)

    suspend fun deleteAllExpenses() = dao.deleteAllExpenses()
}
