package com.example.expensetrackerapplicaiton.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetrackerapplicaiton.data.Expense
import com.example.expensetrackerapplicaiton.data.ExpenseDatabase
import com.example.expensetrackerapplicaiton.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository

    val allExpenses: StateFlow<List<Expense>>
    val totalIncome: StateFlow<Double>
    val totalExpense: StateFlow<Double>
    val balance: StateFlow<Double>

    private val _filter = MutableStateFlow("All")
    val filter: StateFlow<String> = _filter.asStateFlow()

    val filteredExpenses: StateFlow<List<Expense>>

    init {
        val dao    = ExpenseDatabase.getDatabase(application).expenseDao()
        repository = ExpenseRepository(dao)

        allExpenses = repository.allExpenses.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
        totalIncome = repository.totalIncome.map { it ?: 0.0 }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )
        totalExpense = repository.totalExpense.map { it ?: 0.0 }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )
        balance = combine(totalIncome, totalExpense) { inc, exp ->
            inc - exp
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )
        filteredExpenses = combine(allExpenses, _filter) { list, f ->
            when (f) {
                "Income"  -> list.filter { it.type == "Income" }
                "Expense" -> list.filter { it.type == "Expense" }
                else      -> list
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    fun setFilter(filter: String) {
        _filter.value = filter
    }

    fun insertExpense(expense: Expense) = viewModelScope.launch {
        repository.insertExpense(expense)
    }

    fun updateExpense(expense: Expense) = viewModelScope.launch {
        repository.updateExpense(expense)
    }

    fun deleteExpense(expense: Expense) = viewModelScope.launch {
        repository.deleteExpense(expense)
    }

    fun deleteAllExpenses() = viewModelScope.launch {
        repository.deleteAllExpenses()
    }

    fun getCategoryBreakdown(expenses: List<Expense>): Map<String, Double> {
        return expenses
            .filter { it.type == "Expense" }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }
    }
}
