package com.example.expensetrackerapplicaiton

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetrackerapplicaiton.ui.navigation.AppNavigation
import com.example.expensetrackerapplicaiton.ui.theme.ExpenseTrackerApplicaitonTheme
import com.example.expensetrackerapplicaiton.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerApplicaitonTheme {
                val viewModel: ExpenseViewModel = viewModel()
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
